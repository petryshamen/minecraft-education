package org.humanjourney.core.wrap.completion;
import java.nio.file.*;import java.nio.file.attribute.BasicFileAttributes;import java.nio.channels.FileChannel;import java.nio.ByteBuffer;import java.security.MessageDigest;import java.util.*;import java.util.concurrent.*;import java.util.function.Supplier;import java.util.regex.*;
import net.minecraft.server.level.ServerLevel;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.storage.LevelResource;
/** Per-world evidence. Revalidates file revision and observes native queued writes. No source writes. */
public final class CompletionProofs{
 private static final RecordProofCache CACHE=new RecordProofCache(2048,10_000_000_000L);
 private static volatile ServerLevel owner;private static final java.util.concurrent.atomic.AtomicLong outsideAdvanced=new java.util.concurrent.atomic.AtomicLong(),outsideLoading=new java.util.concurrent.atomic.AtomicLong();
 private static final LinkedHashMap<Long,Blocked> blocked=new LinkedHashMap<>();private static final Semaphore HASHES=new Semaphore(2);
 private static final Pattern POSITION=Pattern.compile("\\[(-?\\d+),\\s*(-?\\d+)\\]");
 private static final class Blocked{final String error;final ChunkPos target,bad;String revision;long epoch;CompletableFuture<String> hash,refresh;Blocked(String e,ChunkPos t,ChunkPos b,String r,long version,CompletableFuture<String> h){error=e;target=t;bad=b;revision=r;epoch=version;hash=h;}}
 private static Path region(ServerLevel l){return l.getServer().getWorldPath(LevelResource.ROOT).resolve("region");}
 private static Path file(ServerLevel l,ChunkPos p){return region(l).resolve("r."+Math.floorDiv(p.x,32)+"."+Math.floorDiv(p.z,32)+".mca");}
 private static String stamp(ServerLevel l,ChunkPos p){try{var a=Files.readAttributes(file(l,p),BasicFileAttributes.class);var external=region(l).resolve("c."+p.x+"."+p.z+".mcc");String extra=Files.exists(external)?":"+Files.size(external)+":"+Files.getLastModifiedTime(external):"";return a.size()+":"+a.lastModifiedTime()+":"+a.fileKey()+extra;}catch(NoSuchFileException e){return "MISSING";}catch(Exception e){return "UNREADABLE:"+e.getClass().getSimpleName();}}
 private static String revision(ServerLevel l,ChunkPos target,ChunkPos bad){
  if(bad!=null)return stamp(l,bad);
  try{var regions=new HashSet<ChunkPos>();for(var p:CompletionPlan.footprint(target))regions.add(new ChunkPos(Math.floorDiv(p.x,32)*32,Math.floorDiv(p.z,32)*32));var files=new TreeSet<String>();for(var p:regions)files.add(p.x+","+p.z+":"+stamp(l,p));return files.toString();}catch(Exception e){return "UNSUPPORTED";}
 }
 public static CompletableFuture<RecordProofCache.Value> read(ServerLevel l,ChunkPos p,Supplier<CompletableFuture<RecordProofCache.Value>> loader){
  if(!CompletionServer.currentWorld(l))return CompletableFuture.completedFuture(new RecordProofCache.Value(false,0,0,"CANCELLED_BEFORE_NATIVE: world changed"));
  owner=l;long version=CACHE.epoch(),now=System.nanoTime();String before=stamp(l,p);boolean stable=!before.startsWith("MISSING")&&!before.startsWith("UNREADABLE");var hit=stable?CACHE.get(p.toLong(),before,now):null;if(hit!=null)return CompletableFuture.completedFuture(hit);
  return loader.get().thenApply(v->{String after=stamp(l,p);if(stable&&before.equals(after))CACHE.put(p.toLong(),after,System.nanoTime(),version,v);return v;});
 }
 /** Hook runs before IOWorker.store, so a buffered write invalidates evidence before disk mtime changes. */
 public static void invalidate(ChunkPos p){if(owner!=null)CACHE.invalidate(p.toLong());}
 public static synchronized void remember(ServerLevel l,ChunkPos target,String error){
  if(!CompletionServer.currentWorld(l))return;
  if(error.isEmpty()||org.humanjourney.core.wrap.preview.PreviewPreparation.temporary(error)||error.contains("UNSAFE")||error.contains("NATIVE_WRITE_REFUSED"))return;
  owner=l;Matcher m=POSITION.matcher(error);ChunkPos bad=m.find()?new ChunkPos(Integer.parseInt(m.group(1)),Integer.parseInt(m.group(2))):null;
  if(error.startsWith("COMPLETION_INPUT_BUDGET")||error.startsWith("COMPLETION_MEMORY_ESTIMATE_BUDGET"))bad=null;
  String r=revision(l,target,bad);var h=fingerprint(l,target,bad,r);blocked.put(target.toLong(),new Blocked(error,target,bad,r,CACHE.epoch(),h));while(blocked.size()>256)blocked.remove(blocked.keySet().iterator().next());
 }
 private static CompletableFuture<String> fingerprint(ServerLevel l,ChunkPos target,ChunkPos bad,String fallback){
  if(bad==null)return CompletableFuture.completedFuture(fallback);
  return CompletableFuture.supplyAsync(()->{
   try{HASHES.acquire();try{return content(l,bad);}finally{HASHES.release();}}catch(InterruptedException e){Thread.currentThread().interrupt();return "HASH_INTERRUPTED";}
  });
 }
 /** Small existing compressed record digest, never an NBT decode or region scan. */
 private static String content(ServerLevel l,ChunkPos p){
  try(var c=FileChannel.open(file(l,p),StandardOpenOption.READ)){
   if(c.size()<8192)return "SHORT_REGION:"+c.size();var b=ByteBuffer.allocate(4);if(c.read(b,(Math.floorMod(p.x,32)+32*Math.floorMod(p.z,32))*4L)!=4)return "SHORT_SLOT";b.flip();int loc=b.getInt();if(loc==0)return "MISSING_SLOT";
   long offset=(Integer.toUnsignedLong(loc)>>>8)*4096L;var pre=ByteBuffer.allocate(5);if(c.read(pre,offset)!=5)return "SHORT_RECORD";pre.flip();int length=pre.getInt(),mode=Byte.toUnsignedInt(pre.get());
   if(length<1||length>4*1048576)return "LENGTH:"+length+":"+stamp(l,p);
   if((mode&128)!=0){var external=region(l).resolve("c."+p.x+"."+p.z+".mcc");return "EXTERNAL:"+loc+":"+Files.size(external)+":"+Files.getLastModifiedTime(external);}
   var digest=MessageDigest.getInstance("SHA-256");digest.update(ByteBuffer.allocate(12).putInt(loc).putInt(length).putInt(mode).array());long left=length-1,at=offset+5;var buf=ByteBuffer.allocate(65536);
   while(left>0){buf.clear();buf.limit((int)Math.min(left,buf.capacity()));int n=c.read(buf,at);if(n<=0)return "TRUNCATED:"+at;digest.update(buf.array(),0,n);left-=n;at+=n;}return HexFormat.of().formatHex(digest.digest());
  }catch(NoSuchFileException e){return "MISSING_FILE";}catch(Exception e){return "READ:"+e.getClass().getSimpleName();}
 }
 public static synchronized String failure(ServerLevel l,ChunkPos p){
  if(!CompletionServer.currentWorld(l))return "";
  var b=blocked.get(p.toLong());if(b==null)return "";if(owner!=l){clear();return "";}
  String now=revision(l,b.target,b.bad);long epoch=CACHE.epoch();
  if(now.equals(b.revision)&&epoch==b.epoch)return b.error;
  if(!b.hash.isDone())return b.error;
  if(b.refresh==null)b.refresh=fingerprint(l,b.target,b.bad,now);
  if(!b.refresh.isDone())return b.error;
  if(!b.hash.join().equals(b.refresh.join())){blocked.remove(p.toLong());return "";}
  b.hash=b.refresh;b.refresh=null;b.revision=now;b.epoch=epoch;return b.error;
 }
 public static void outsideStep(net.minecraft.world.level.chunk.status.ChunkStep step){if(step.targetStatus()==net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY)return;if(step==net.minecraft.world.level.chunk.status.ChunkPyramid.LOADING_PYRAMID.getStepTo(step.targetStatus()))outsideLoading.incrementAndGet();else outsideAdvanced.incrementAndGet();}
 public static synchronized void clear(){outsideAdvanced.set(0);outsideLoading.set(0);owner=null;CACHE.clear();blocked.clear();}
 public static synchronized String diagnostics(){return "proof_cache="+CACHE.size()+"/2048 hits="+CACHE.hits()+" misses="+CACHE.misses()+" blocked_memos="+blocked.size()+"/256 outside_generation_steps="+outsideAdvanced.get()+" outside_loading_steps="+outsideLoading.get();}
 private CompletionProofs(){}
}
