package org.humanjourney.core.wrap.safety;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.chunk.status.*;
import org.humanjourney.core.wrap.*;

/** Native in-bounds lifecycle; volatile read-only padding outside. FULL proofs only for wrap jobs. */
public final class EarthProtection {
 private static volatile MinecraftServer server;
 private static volatile boolean active,ready;
 private static final Object LOCK=new Object();
 private static final Set<CompletableFuture<Probe>> PENDING=new HashSet<>();
 private static volatile int inFlight;private static long epoch;
 private static final ArrayDeque<Runnable> WAITING=new ArrayDeque<>();
 public record Probe(boolean valid,String reason,String stored,String required){}
 public static final AtomicLong denied=new AtomicLong();
 public static boolean active(ServerLevel level){return active&&level.dimension()==Level.OVERWORLD&&level.getServer()==server;}
 public static boolean ready(){return active&&ready;}
 public static void start(MinecraftServer current){
  clear();server=current;active=WrapConfig.PROTECTION.get();
  if(!active){if(WrapConfig.ENABLED.get())throw new IllegalStateException("Physical wrapping requested without Earth protection: refusing startup. Disable wrapping or explicitly enable tested protection.");return;}
  if(!trackingReady()||!org.humanjourney.core.wrap.WrapChunkSender.class.isAssignableFrom(net.minecraft.server.network.PlayerChunkSender.class)||!WrapMixinPlugin.supported()||!EarthAccess.class.isAssignableFrom(ChunkMap.class)||!WrapConnection.class.isAssignableFrom(net.minecraft.server.network.ServerGamePacketListenerImpl.class)||!BoundaryHooks.LevelReads.class.isAssignableFrom(Level.class)||!BoundaryHooks.Movement.class.isAssignableFrom(net.minecraft.world.entity.Entity.class)||!BoundaryHooks.Packets.class.isAssignableFrom(net.minecraft.server.network.ServerGamePacketListenerImpl.class))throw new IllegalStateException("Earth protection requested but exact safety hooks are unavailable; refusing server startup");
  // Activation precedes level loading. A blank world is an invalid existing-only Earth.
  var region=current.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("region");
  try(var files=java.nio.file.Files.list(region)){if(files.noneMatch(p->p.getFileName().toString().endsWith(".mca")))throw new IllegalStateException("Earth protection requires an existing imported world; no region files found");}
  catch(java.io.IOException e){throw new IllegalStateException("Cannot verify existing Earth world",e);}
  ready=true;
 }
 private static boolean trackingReady(){try{return BoundaryHooks.Tracker.class.isAssignableFrom(Class.forName("net.minecraft.server.level.ChunkMap$TrackedEntity"));}catch(ClassNotFoundException e){return false;}}
 public static void clear(){synchronized(LOCK){active=false;ready=false;server=null;epoch++;for(var f:PENDING)f.complete(new Probe(false,"STOPPED","unknown","unknown"));PENDING.clear();WAITING.clear();inFlight=0;denied.set(0);ExtentDiagnostics.clear();}}
 public static CompletableFuture<Boolean> existing(EarthAccess map,ChunkPos pos){return inspect(map,pos,ChunkStatus.FULL).thenApply(Probe::valid);}
 public static CompletableFuture<Probe> inspect(EarthAccess map,ChunkPos pos,ChunkStatus required){
  if(!SafetyPolicy.chunkInside(pos.x,pos.z))return CompletableFuture.completedFuture(new Probe(false,"OUTSIDE","unknown",required.toString()));
  synchronized(LOCK){
   if(WAITING.size()>=512)return CompletableFuture.completedFuture(new Probe(false,"STORAGE_BUDGET","unknown",required.toString()));
   long session=epoch;var result=new CompletableFuture<Probe>();PENDING.add(result);
   Runnable read=()->{inFlight++;try{map.hjEarth$read(pos).orTimeout(10,TimeUnit.SECONDS).whenComplete((tag,error)->{
    var probe=error!=null?new Probe(false,"READ_FAILED:"+error.getClass().getSimpleName(),"unknown",required.toString()):tag==null||tag.isEmpty()?new Probe(false,"DISK_MISSING","absent",required.toString()):validate(tag.get(),pos,required);
    synchronized(LOCK){if(epoch!=session){result.complete(new Probe(false,"STOPPED","unknown",required.toString()));return;}inFlight--;PENDING.remove(result);}
    if(!probe.valid())ExtentDiagnostics.proofFailure(pos);result.complete(probe);drain();
   });}catch(RuntimeException error){inFlight--;PENDING.remove(result);result.complete(new Probe(false,"READ_FAILED:"+error.getClass().getSimpleName(),"unknown",required.toString()));drain();}};
   WAITING.add(read);drain();return result;
  }
 }
 private static void drain(){synchronized(LOCK){while(inFlight<32&&!WAITING.isEmpty())WAITING.remove().run();}}
 public static Probe validate(CompoundTag tag,ChunkPos expected,ChunkStatus required){
  String name=tag.getString("Status").orElse("unknown"),need=required.toString();
  if(tag.getInt("xPos").orElse(Integer.MIN_VALUE)!=expected.x||tag.getInt("zPos").orElse(Integer.MIN_VALUE)!=expected.z)return new Probe(false,"WRONG_COORDINATES",name,need);
  if(tag.getList("sections").isEmpty())return new Probe(false,"INVALID_SECTIONS",name,need);
  var id=net.minecraft.resources.ResourceLocation.tryParse(name);
  if(id==null||!net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS.containsKey(id))return new Probe(false,"UNKNOWN_STATUS",name,need);
  var status=ChunkStatus.byName(name);return new Probe(!status.isBefore(required),status.isBefore(required)?"INCOMPLETE":"OK",name,need);
 }
 public static boolean full(CompoundTag tag,ChunkPos expected){return validate(tag,expected,ChunkStatus.FULL).valid();}
 public static String describe(){return "protection="+active+" ready="+ready()+" in_bounds=native outside=volatile-read-only-padding destination-proof=native-minimum-fresh denied="+denied.get()+" pending_disk_reads="+inFlight;}
 private EarthProtection(){}
}
