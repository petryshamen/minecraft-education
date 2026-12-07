package org.humanjourney.core.wrap.preview.client;
import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;import net.minecraft.client.multiplayer.ClientLevel;import net.minecraft.world.level.chunk.LevelChunk;import net.minecraft.world.level.ChunkPos;import net.minecraft.core.SectionPos;import net.minecraft.world.level.LightLayer;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.preview.*;
/** Renderer-only alias storage. Never inserts into ClientChunkCache.Storage or posts chunk-load events. */
public final class PreviewClient{
 private static final class Entry{final LevelChunk chunk;final int bytes;final long revision;volatile boolean lit;Entry(LevelChunk c,int b,long r){chunk=c;bytes=b;revision=r;}}
 private static final Map<Long,Entry> CACHE=new ConcurrentHashMap<>();private static Set<PreviewPolicy.Cell> allowed=Set.of();private static volatile Set<Long> permitted=Set.of();private static final PreviewAssembly assembly=new PreviewAssembly();
 private static org.humanjourney.core.wrap.virtual.CoordinateFrame frame;
 private static UUID session;private static long epoch,ticks,lastPlan,lastAck,bytes;private static volatile ClientLevel owner;private static int radius;private static String failure="";
 private static final AtomicLong LOOKUPS=new AtomicLong(),MESHES=new AtomicLong();
 public static void register(){
  if(Boolean.getBoolean("humanjourney.previewClientSmoke"))com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_REGISTERED jvm_opt_in={}",PreviewPolicy.jvmOptIn());
  PreviewNetwork.receiver(PreviewClient::plan,PreviewClient::part);
  if(Boolean.getBoolean("humanjourney.previewClientSmoke"))TickEvent.RenderTickEvent.Post.BUS.addListener(e->PreviewClientSmoke.tick());
  TickEvent.ClientTickEvent.Post.BUS.addListener(e->{ticks++;var mc=Minecraft.getInstance();if(owner!=null&&(owner!=mc.level||mc.player==null||ticks-lastPlan>120))clear();if(owner!=null&&ticks%40==0)report(lastAck,true,"");});
 }
 private static String support(){
  if(!PreviewPolicy.jvmOptIn())return "CLIENT_JVM_OPT_IN_REQUIRED";
  for(String mod:List.of("sodium","embeddium","rubidium","oculus","iris","optifine"))if(net.minecraftforge.fml.ModList.get().isLoaded(mod))return "UNSUPPORTED_RENDERER_"+mod;
  try{
   if(!PreviewHooks.Regions.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.RenderRegionCache"))||!PreviewHooks.Sections.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection"))||!PreviewHooks.EmptySections.class.isAssignableFrom(Class.forName("net.minecraft.client.multiplayer.ClientChunkCache"))||!PreviewHooks.Listener.class.isAssignableFrom(Class.forName("net.minecraft.client.multiplayer.ClientPacketListener"))||!PreviewHooks.LightSource.class.isAssignableFrom(Class.forName("net.minecraft.world.level.chunk.ChunkSource"))||!PreviewHooks.Tint.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.RenderSectionRegion")))return "NATIVE_PREVIEW_HOOKS_MISSING";
  }catch(ClassNotFoundException e){return "NATIVE_PREVIEW_CLASSES_MISSING";}
  return "";
 }
 private static void plan(PreviewNetwork.Plan p){
  var mc=Minecraft.getInstance();if(!p.enabled()){if(session!=null&&session.equals(p.session())&&p.epoch()>=epoch)clear();return;}
  if(mc.level==null||mc.player==null||mc.level.dimension()!=net.minecraft.world.level.Level.OVERWORLD)return;
  if(session!=null&&session.equals(p.session())&&p.epoch()<epoch)return;
  if(session==null||!session.equals(p.session())||owner!=mc.level){clear();session=p.session();epoch=p.epoch();owner=mc.level;}
  if(p.epoch()!=epoch){assembly.clear();epoch=p.epoch();lastAck=0;}
  radius=p.radius();lastPlan=ticks;String error=support();
  if(!error.isEmpty()){fail(error);return;}
  if(radius<2||radius>PreviewPolicy.MAX_VIEW){fail("VIEW_DISTANCE_BUDGET");return;}
  if(!failure.isEmpty()){report(0,false,failure);return;}
  frame=new org.humanjourney.core.wrap.virtual.CoordinateFrame(session,epoch,0,false).acknowledge(session,epoch);
  allowed=Set.copyOf(p.cells());var keep=new HashSet<Long>();for(var c:allowed)keep.add(ChunkPos.asLong(c.aliasX(),c.z()));permitted=Set.copyOf(keep);
  for(var key:List.copyOf(CACHE.keySet()))if(!keep.contains(key))remove(key);
  report(lastAck,true,"");
 }
 private static void part(PreviewNetwork.Part p){
  if(owner==null||owner!=Minecraft.getInstance().level||session==null||!session.equals(p.session())||epoch!=p.epoch()||!failure.isEmpty())return;
  try{
   frame.requirePacket(p.session(),p.epoch());
   var cell=new PreviewPolicy.Cell(p.canonicalX(),p.z(),p.aliasX());if(!allowed.contains(cell))throw new IllegalArgumentException("unrequested alias");
   byte[] data=assembly.accept(p.transfer(),p.index(),p.count(),p.length(),p.data());if(data==null)return;
   var nativePacket=PreviewPackets.decode(data,owner.registryAccess());
   if(nativePacket.getX()!=cell.canonicalX()||nativePacket.getZ()!=cell.z())throw new IllegalArgumentException("canonical packet mismatch");
   long key=ChunkPos.asLong(cell.aliasX(),cell.z());var old=CACHE.get(key);
   if(old!=null&&old.revision>=p.revision()){lastAck=p.transfer();report(lastAck,true,"");return;}
   long next=bytes-(old==null?0:old.bytes)+data.length;
   if((old==null&&CACHE.size()>=PreviewPolicy.MAX_CHUNKS)||next>PreviewPolicy.CLIENT_BYTES||owner.getSectionsCount()>32)throw new IllegalArgumentException("alias cache budget");
   var chunk=new LevelChunk(owner,new ChunkPos(cell.aliasX(),cell.z()));
   var read=nativePacket.getChunkData().getReadBuffer();
   try{chunk.replaceWithPacketData(read,nativePacket.getChunkData().getHeightmaps(),consumer->{});}finally{read.release();}
   var entry=new Entry(chunk,data.length,p.revision());bytes=next;CACHE.put(key,entry);
   ClientLevel level=owner;
   level.queueLightUpdate(()->{
    if(owner!=level||Minecraft.getInstance().level!=level||CACHE.get(key)!=entry)return;
    try{var mc=Minecraft.getInstance();var listener=mc.getConnection();if(!(listener instanceof PreviewLightAccess access))throw new IllegalStateException("light bridge missing");
     access.hjPreview$light(cell.aliasX(),cell.z(),nativePacket.getLightData(),true);access.hjPreview$enable(chunk,cell.aliasX(),cell.z());entry.lit=true;mc.levelRenderer.onChunkReadyToRender(chunk.getPos());lastAck=p.transfer();report(lastAck,true,"");
    }catch(Exception error){fail("ALIAS_LIGHT_INSTALL_FAILED");}
   });
  }catch(Exception error){fail("ALIAS_DECODE_OR_CACHE_REJECTED:"+error.getClass().getSimpleName());}
 }
 public static LevelChunk renderChunk(int x,int z){if(owner==null||owner!=Minecraft.getInstance().level)return null;var e=CACHE.get(ChunkPos.asLong(x,z));if(e==null||!e.lit)return null;LOOKUPS.incrementAndGet();return e.chunk;}
 public static LevelChunk lightChunk(int x,int z){if(owner==null||owner!=Minecraft.getInstance().level)return null;var e=CACHE.get(ChunkPos.asLong(x,z));return e==null?null:e.chunk;}
 public static boolean owns(int x,int z){return owner!=null&&owner==Minecraft.getInstance().level&&permitted.contains(ChunkPos.asLong(x,z));}
 public static boolean ready(int x,int z){var e=CACHE.get(ChunkPos.asLong(x,z));return e!=null&&e.lit;}
 public static void mesh(long section){if(ready(SectionPos.x(section),SectionPos.z(section)))MESHES.incrementAndGet();}
 public static it.unimi.dsi.fastutil.longs.LongOpenHashSet emptySections(it.unimi.dsi.fastutil.longs.LongOpenHashSet original){
  if(CACHE.isEmpty()||owner==null||owner!=Minecraft.getInstance().level)return original;var result=new it.unimi.dsi.fastutil.longs.LongOpenHashSet(original);
  for(var e:CACHE.values())if(e.lit){var p=e.chunk.getPos();var sections=e.chunk.getSections();for(int i=0;i<sections.length;i++){long section=SectionPos.asLong(p.x,e.chunk.getSectionYFromSectionIndex(i),p.z);if(sections[i].hasOnlyAir())result.add(section);else result.remove(section);}}
  return result;
 }
 private static void remove(long key){
  var e=CACHE.remove(key);if(e==null)return;bytes-=e.bytes;ClientLevel level=owner;if(level==null)return;var pos=e.chunk.getPos();var light=level.getLightEngine();light.setLightEnabled(pos,false);
  for(int y=light.getMinLightSection();y<light.getMaxLightSection();y++){light.queueSectionData(LightLayer.BLOCK,SectionPos.of(pos,y),null);light.queueSectionData(LightLayer.SKY,SectionPos.of(pos,y),null);}
  for(int y=level.getMinSectionY();y<=level.getMaxSectionY();y++){light.updateSectionStatus(SectionPos.of(pos,y),true);if(Minecraft.getInstance().level==level)Minecraft.getInstance().levelRenderer.setSectionDirtyWithNeighbors(pos.x,y,pos.z);}
 }
 private static void report(long transfer,boolean supported,String error){if(session!=null&&Minecraft.getInstance().getConnection()!=null)PreviewNetwork.report(new PreviewNetwork.Report(session,epoch,supported,transfer,CACHE.size(),bytes,LOOKUPS.get(),MESHES.get(),error));}
 private static void fail(String reason){UUID id=session;long frame=epoch;for(var key:List.copyOf(CACHE.keySet()))remove(key);assembly.clear();allowed=Set.of();permitted=Set.of();failure=reason;bytes=0;if(id!=null)PreviewNetwork.report(new PreviewNetwork.Report(id,frame,false,0,0,0,LOOKUPS.get(),MESHES.get(),reason));com.mojang.logging.LogUtils.getLogger().warn("[HJ seam preview] {}",reason);}
 public static void clear(){for(var key:List.copyOf(CACHE.keySet()))remove(key);assembly.clear();allowed=Set.of();permitted=Set.of();owner=null;session=null;frame=null;epoch=bytes=lastAck=0;failure="";LOOKUPS.set(0);MESHES.set(0);}
 public static java.util.Map<String,Long> observations(){return java.util.Map.of("cached",(long)CACHE.size(),"encoded_size_accounting",bytes,"renderer_lookups",LOOKUPS.get(),"meshes_installed",MESHES.get());}
 private PreviewClient(){}
}
