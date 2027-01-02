package org.humanjourney.core.wrap.preview.client;
import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;import net.minecraft.client.multiplayer.ClientLevel;import net.minecraft.world.level.chunk.LevelChunk;import net.minecraft.world.level.ChunkPos;import net.minecraft.core.SectionPos;import net.minecraft.world.level.LightLayer;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.preview.*;
/** Renderer-only alias storage. Never inserts into ClientChunkCache.Storage or posts chunk-load events. */
public final class PreviewClient{
 private static final class Entry{final LevelChunk chunk;final int bytes;final long revision;final PreviewLightSnapshot light;final boolean lit=true;final long installed=System.nanoTime();final Set<Integer> meshed=java.util.concurrent.ConcurrentHashMap.newKeySet();Entry(LevelChunk c,int b,long r,PreviewLightSnapshot l){chunk=c;bytes=b;revision=r;light=l;}}
 private static final Map<Long,Entry> CACHE=new ConcurrentHashMap<>();private static Set<PreviewPolicy.Cell> allowed=Set.of();private static final PreviewAssembly assembly=new PreviewAssembly();
 private static org.humanjourney.core.wrap.virtual.CoordinateFrame frame;
 private static UUID session;private static long epoch,ticks,lastPlan,lastAck,bytes;private static volatile ClientLevel owner;private static int radius;private static String failure="";
 private static final AtomicLong LOOKUPS=new AtomicLong(),MESHES=new AtomicLong();
 private static final LinkedHashSet<Long> DIRTY=new LinkedHashSet<>();private static final ArrayDeque<String> EVENTS=new ArrayDeque<>();private static long generation,removals,resets,invalidations,refreshFailures,refreshInstalls,duplicateDeliveries,receivingTransfer,progressReportAt,rejectedTransfer,queueMillis;private static int receivedFragments;private static boolean heartbeatLate;
 private static void event(String value){EVENTS.addLast(value);while(EVENTS.size()>6)EVENTS.removeFirst();}
 private static String recent(){String s=EVENTS.toString();return s.length()>160?s.substring(s.length()-160):s;}
 private static void invalidate(long key){DIRTY.add(key);}
 private static void visibilityChanged(){var renderer=Minecraft.getInstance().levelRenderer;if(renderer instanceof PreviewHooks.Visibility v)v.hjPreview$changed();}
 private static void flushDirty(int limit){var mc=Minecraft.getInstance();if(owner==null||owner!=mc.level){DIRTY.clear();return;}int n=0;for(var key:List.copyOf(DIRTY)){if(n++>=limit)break;DIRTY.remove(key);for(int y=owner.getMinSectionY();y<=owner.getMaxSectionY();y++){mc.levelRenderer.setSectionDirtyWithNeighbors(ChunkPos.getX(key),y,ChunkPos.getZ(key));var installed=CACHE.get(key);if(installed!=null&&!installed.chunk.getSections()[y-owner.getMinSectionY()].hasOnlyAir())mc.levelRenderer.onSectionBecomingNonEmpty(SectionPos.asLong(ChunkPos.getX(key),y,ChunkPos.getZ(key)));}visibilityChanged();invalidations++;event("INVALIDATE_NEIGHBORS:"+ChunkPos.getX(key)+","+ChunkPos.getZ(key));}}
 private static void maintenance(){ticks++;var mc=Minecraft.getInstance();if(owner!=null&&(owner!=mc.level||mc.player==null||mc.getConnection()==null)){event("WORLD_CHANGE_OR_DISCONNECT");clear();}if(owner!=null){if(ticks-lastPlan>120&&!heartbeatLate){heartbeatLate=true;event("HEARTBEAT_LATE_RETAINED");}if(ticks%40==0)report(lastAck,true,"");}flushDirty(4);}

 public static void register(){
  if(Boolean.getBoolean("humanjourney.previewClientSmoke"))com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_REGISTERED activation=datapack-only");
  PreviewNetwork.receiver(PreviewClient::plan,PreviewClient::part);
  if(Boolean.getBoolean("humanjourney.previewClientSmoke")&&!Boolean.getBoolean("humanjourney.traversalClientSmoke"))TickEvent.RenderTickEvent.Post.BUS.addListener(e->{if(Boolean.getBoolean("humanjourney.previewPerf"))PreviewPerformanceSmoke.tick();else PreviewClientSmoke.tick();});
  TickEvent.ClientTickEvent.Post.BUS.addListener(e->maintenance());
 }
 private static String support(){
  for(String mod:List.of("sodium","embeddium","rubidium","oculus","iris","optifine"))if(net.minecraftforge.fml.ModList.get().isLoaded(mod))return "UNSUPPORTED_RENDERER_"+mod;
  try{
   if(!PreviewHooks.Visibility.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.LevelRenderer"))||!PreviewHooks.Visibility.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.SectionOcclusionGraph"))||!PreviewHooks.Regions.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.RenderRegionCache"))||!PreviewHooks.Sections.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection"))||!PreviewHooks.EmptySections.class.isAssignableFrom(Class.forName("net.minecraft.client.multiplayer.ClientChunkCache"))||!PreviewHooks.Tint.class.isAssignableFrom(Class.forName("net.minecraft.client.renderer.chunk.RenderSectionRegion")))return "NATIVE_PREVIEW_HOOKS_MISSING";
  }catch(ClassNotFoundException e){return "NATIVE_PREVIEW_CLASSES_MISSING";}
  return "";
 }
 private static void plan(PreviewNetwork.Plan p){
  if(org.humanjourney.core.wrap.traversal.client.TraversalClient.previewPlan(p))return;
  var mc=Minecraft.getInstance();if(!p.enabled()){if(session!=null&&session.equals(p.session())&&p.epoch()>=epoch){event("SERVER_STOP:"+p.reason());clear();}return;}
  if(mc.level==null||mc.player==null||mc.level.dimension()!=net.minecraft.world.level.Level.OVERWORLD)return;
  if(session!=null&&session.equals(p.session())&&p.epoch()<epoch)return;
  if(session==null||!session.equals(p.session())||owner!=mc.level){event("SESSION_START_OR_REPLACEMENT");clear();session=p.session();epoch=p.epoch();owner=mc.level;}
  if(p.epoch()!=epoch){assembly.clear();receivingTransfer=0;receivedFragments=0;epoch=p.epoch();lastAck=0;event("FOOTPRINT_EPOCH_OVERLAP_RETAINED");}
  radius=p.radius();lastPlan=ticks;heartbeatLate=false;String error=support();
  if(!error.isEmpty()){fail(error);return;}
  if(radius<2||radius>PreviewPolicy.MAX_VIEW){fail("VIEW_DISTANCE_BUDGET");return;}
  if(!failure.isEmpty()){report(0,false,failure);return;}
  frame=new org.humanjourney.core.wrap.virtual.CoordinateFrame(session,epoch,0,false).acknowledge(session,epoch);
  allowed=Set.copyOf(p.cells());var keep=new HashSet<Long>();for(var c:allowed)keep.add(ChunkPos.asLong(c.aliasX(),c.z()));
  for(var key:List.copyOf(CACHE.keySet()))if(!keep.contains(key)){event("FOOTPRINT_REMOVE:"+ChunkPos.getX(key)+","+ChunkPos.getZ(key));remove(key);}
  report(lastAck,true,"");
 }
 private static void part(PreviewNetwork.Part p){
  if(org.humanjourney.core.wrap.traversal.client.TraversalClient.previewPart(p))return;
  if(owner==null||owner!=Minecraft.getInstance().level||session==null||!session.equals(p.session())||epoch!=p.epoch()||!failure.isEmpty())return;
  try{
   frame.requirePacket(p.session(),p.epoch());queueMillis=Math.min(600000,Math.max(0,(System.nanoTime()-p.decodedAtNanos())/1000000));
   var cell=new PreviewPolicy.Cell(p.canonicalX(),p.z(),p.aliasX());if(!allowed.contains(cell))throw new IllegalArgumentException("unrequested alias");
   if(p.transfer()==rejectedTransfer)return;
   if(Boolean.getBoolean("humanjourney.previewClientSmoke"))PreviewClientSmoke.observePart(p);
   receivingTransfer=p.transfer();receivedFragments=p.index()+1;
   if(p.index()==0||p.index()==p.count()-1||ticks-progressReportAt>=20){progressReportAt=ticks;report(lastAck,true,"");}
   byte[] data=assembly.accept(p.transfer(),p.index(),p.count(),p.length(),p.data());if(data==null)return;
   long decodeAt=System.nanoTime();var nativePacket=PreviewPackets.decode(data,owner.registryAccess());PreviewMetrics.elapsed(PreviewMetrics.Phase.DECODE,decodeAt);PreviewMetrics.add(PreviewMetrics.Phase.CLIENT_QUEUE,queueMillis*1000000);long installAt=System.nanoTime();
   if(nativePacket.getX()!=cell.canonicalX()||nativePacket.getZ()!=cell.z())throw new IllegalArgumentException("canonical packet mismatch");
   long key=ChunkPos.asLong(cell.aliasX(),cell.z());var old=CACHE.get(key);
   if(old!=null&&old.revision>=p.revision()){duplicateDeliveries++;lastAck=p.transfer();report(lastAck,true,"");return;}
   long next=bytes-(old==null?0:old.bytes)+data.length;
   if((old==null&&CACHE.size()>=PreviewPolicy.MAX_CHUNKS)||next>PreviewPolicy.CLIENT_BYTES||owner.getSectionsCount()>32)throw new IllegalArgumentException("alias cache budget");
   var chunk=new LevelChunk(owner,new ChunkPos(cell.aliasX(),cell.z()));
   var read=nativePacket.getChunkData().getReadBuffer();
   try{chunk.replaceWithPacketData(read,nativePacket.getChunkData().getHeightmaps(),consumer->{});}finally{read.release();}
   var light=PreviewLightSnapshot.decode(nativePacket.getLightData(),owner.getLightEngine().getMinLightSection(),owner.getLightEngine().getLightSectionCount());
   var entry=new Entry(chunk,data.length,p.revision(),light);bytes=next;CACHE.put(key,entry);
   PreviewMetrics.elapsed(PreviewMetrics.Phase.INSTALL,installAt);invalidate(key);Minecraft.getInstance().levelRenderer.onChunkReadyToRender(chunk.getPos());if(old!=null)refreshInstalls++;event((old==null?"INSTALL:":"REFRESH:")+cell.aliasX()+","+cell.z()+" rev="+p.revision());lastAck=p.transfer();report(lastAck,true,"");
  }catch(Exception error){assembly.clear();rejectedTransfer=p.transfer();refreshFailures++;String detail=error instanceof IllegalArgumentException&&error.getMessage()!=null?error.getMessage():error.getClass().getSimpleName();String reason="SNAPSHOT_REJECTED:"+detail.substring(0,Math.min(90,detail.length()));event(reason+"_CACHED_RETAINED");report(lastAck,true,reason);}
 }
 public static LevelChunk renderChunk(int x,int z){if(org.humanjourney.core.wrap.traversal.client.TraversalClient.active())return null;if(owner==null||owner!=Minecraft.getInstance().level)return null;var e=CACHE.get(ChunkPos.asLong(x,z));if(e==null||!e.lit)return null;LOOKUPS.incrementAndGet();return e.chunk;}
 public static int brightness(LightLayer layer,net.minecraft.core.BlockPos pos){if(org.humanjourney.core.wrap.traversal.client.TraversalClient.active())return -1;if(owner==null||owner!=Minecraft.getInstance().level)return -1;var e=CACHE.get(ChunkPos.asLong(pos.getX()>>4,pos.getZ()>>4));return e==null?-1:e.light.value(layer,pos.getX(),pos.getY(),pos.getZ());}
 public static java.util.Map<Long,PreviewLightSnapshot> captureLights(int minX,int minZ){if(org.humanjourney.core.wrap.traversal.client.TraversalClient.active())return java.util.Map.of();if(owner==null||owner!=Minecraft.getInstance().level)return java.util.Map.of();var result=new HashMap<Long,PreviewLightSnapshot>();for(int x=minX;x<minX+3;x++)for(int z=minZ;z<minZ+3;z++){long key=ChunkPos.asLong(x,z);var e=CACHE.get(key);if(e!=null)result.put(key,e.light);}return java.util.Map.copyOf(result);}
 public static boolean owns(int x,int z){return ready(x,z);}
 public static boolean ready(int x,int z){if(org.humanjourney.core.wrap.traversal.client.TraversalClient.active())return false;if(owner==null||owner!=Minecraft.getInstance().level)return false;var e=CACHE.get(ChunkPos.asLong(x,z));return e!=null&&e.lit;}
 public static void mesh(long section){var entry=CACHE.get(ChunkPos.asLong(SectionPos.x(section),SectionPos.z(section)));if(entry!=null&&ready(SectionPos.x(section),SectionPos.z(section))){MESHES.incrementAndGet();if(entry.meshed.add(SectionPos.y(section)))PreviewMetrics.elapsed(PreviewMetrics.Phase.MESH_LATENCY,entry.installed);visibilityChanged();}}
 public static it.unimi.dsi.fastutil.longs.LongOpenHashSet emptySections(it.unimi.dsi.fastutil.longs.LongOpenHashSet original){
  if(org.humanjourney.core.wrap.traversal.client.TraversalClient.active()||CACHE.isEmpty()||owner==null||owner!=Minecraft.getInstance().level)return original;var result=new it.unimi.dsi.fastutil.longs.LongOpenHashSet(original);
  for(var e:CACHE.values())if(e.lit){var p=e.chunk.getPos();var sections=e.chunk.getSections();for(int i=0;i<sections.length;i++){long section=SectionPos.asLong(p.x,e.chunk.getSectionYFromSectionIndex(i),p.z);if(sections[i].hasOnlyAir())result.add(section);else result.remove(section);}}
  return result;
 }
 private static void remove(long key){
  var e=CACHE.remove(key);if(e==null)return;bytes-=e.bytes;removals++;invalidate(key);
 }
 private static void report(long transfer,boolean supported,String error){
  if(session==null||Minecraft.getInstance().getConnection()==null)return;
  long ack=transfer;if(Boolean.getBoolean("humanjourney.previewClientSmoke")&&!Boolean.getBoolean("humanjourney.previewPerf")&&PreviewClientSmoke.suppressAck(transfer))ack=0;
  PreviewNetwork.report(new PreviewNetwork.Report(session,epoch,supported,ack,CACHE.size(),bytes,LOOKUPS.get(),MESHES.get(),error,generation,receivingTransfer,receivedFragments,removals,resets,invalidations,refreshFailures,recent(),queueMillis,PreviewMetrics.clientSummary()));
 }
 private static void fail(String reason){event("FATAL:"+reason);if(session!=null)report(0,false,reason);clear();com.mojang.logging.LogUtils.getLogger().warn("[HJ seam preview] {}",reason);}
 public static void clear(){if(session!=null||!CACHE.isEmpty())resets++;generation++;for(var key:List.copyOf(CACHE.keySet()))remove(key);flushDirty(Integer.MAX_VALUE);assembly.clear();allowed=Set.of();owner=null;session=null;frame=null;epoch=bytes=lastAck=receivingTransfer=rejectedTransfer=0;receivedFragments=0;failure="";heartbeatLate=false;}
 public static java.util.Map<String,Long> observations(){return java.util.Map.ofEntries(Map.entry("cached",(long)CACHE.size()),Map.entry("encoded_size_accounting",bytes),Map.entry("renderer_lookups",LOOKUPS.get()),Map.entry("meshes_installed",MESHES.get()),Map.entry("cache_generation",generation),Map.entry("removals",removals),Map.entry("resets",resets),Map.entry("invalidations",invalidations),Map.entry("refresh_installs",refreshInstalls),Map.entry("refresh_failures",refreshFailures),Map.entry("duplicate_deliveries",duplicateDeliveries),Map.entry("client_queue_ms",queueMillis),Map.entry("pending_invalidations",(long)DIRTY.size()));}
 private PreviewClient(){}
}
