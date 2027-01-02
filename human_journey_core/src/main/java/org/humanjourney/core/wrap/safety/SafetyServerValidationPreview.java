package org.humanjourney.core.wrap.safety;
import java.util.*;import java.nio.*;import java.nio.file.*;import net.minecraft.server.MinecraftServer;import net.minecraft.world.level.ChunkPos;import net.minecraft.core.BlockPos;import net.minecraft.world.level.block.Blocks;import net.minecraft.world.level.chunk.LevelChunk;import net.minecraftforge.event.server.*;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.activation.WrapActivation;
/** DEV ONLY. Disposable CI flat world, native storage/tickets/codec; no graphical gameplay. */
public final class SafetyServerValidationPreview{
 private static final List<Map<String,Object>> performance=new ArrayList<>();private static PreviewPool bench;private static Set<PreviewPool.Key> wanted;private static int benchTrial;private static long benchAt,savedBytes,savedLatency;
 private static MinecraftServer server;private static PreviewPool pool;private static int ticks,phase,acquires,releases;private static long generation;private static Set<String> before;private static final List<String> checks=new ArrayList<>();
 private static final PreviewPool.Key WEST=new PreviewPool.Key(-768,6),EAST=new PreviewPool.Key(767,6),PARTIAL=new PreviewPool.Key(600,200),MISSING=new PreviewPool.Key(-500,200),CORRUPT=new PreviewPool.Key(-600,200);
 private static void check(boolean value,String name){if(!value)throw new IllegalStateException(name);checks.add(name);}
 public static void register(){if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("isolated preview fixture only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null)return;try{run();}catch(Throwable error){com.mojang.logging.LogUtils.getLogger().error("PREVIEW_SERVER_FAILED",error);if(pool!=null)pool.close();server.halt(false);server=null;}});
 }
 private static void run()throws Exception{
  ticks++;if(ticks>1400)throw new IllegalStateException("preview fixture timeout");var level=server.overworld();
  if(System.getProperty("humanjourney.safetyPhase","").equals("prepare_preview")){
   if(phase==0){check(!EarthProtection.ready(),"preparation world is ordinary isolated synthetic flat fixture");for(var key:List.of(WEST,EAST)){for(var p:PreviewBackend.requirements(new ChunkPos(key.x(),key.z())).keySet())level.getChunk(p.x,p.z);level.setBlock(new BlockPos(key.x()*16+1,64,key.z()*16+1),Blocks.GOLD_BLOCK.defaultBlockState(),2);level.setBlock(new BlockPos(key.x()*16+2,64,key.z()*16+1),Blocks.WATER.defaultBlockState(),2);}phase=1;return;}
   if(ticks<30)return;server.saveAllChunks(false,true,true);Files.writeString(Path.of("PREVIEW_PREPARED.txt"),"isolated synthetic fixture");server.halt(false);server=null;return;
  }
  if(phase==0){
   check(System.getProperty("humanjourney.wrapVisualPreview")==null,"preview activates without JVM launch flag");check(EarthProtection.ready(),"preview requires verified native Earth protection");check(WrapActivation.physicalSelected(),"schema 2 PHYSICAL selection preserved");check(PreviewServer.blocksPhysical(),"test resource alone enters exclusive visual mode");check(!WrapActivation.physicalActive(),"physical handler unavailable during preview");
   before=outsideRecords();generation=ExtentDiagnostics.terrainGenerationSteps();var nativeBackend=new PreviewBackend(level);
   pool=new PreviewPool(new PreviewPool.Backend(){public java.util.concurrent.CompletableFuture<String> prove(PreviewPool.Key k){return nativeBackend.prove(k);}public void acquire(PreviewPool.Key k){acquires++;nativeBackend.acquire(k);}public boolean ready(PreviewPool.Key k){return nativeBackend.ready(k);}public byte[] snapshot(PreviewPool.Key k){return nativeBackend.snapshot(k);}public void release(PreviewPool.Key k){releases++;nativeBackend.release(k);}});
   pool.reconcile(List.of(Set.of(WEST,EAST,PARTIAL,MISSING,CORRUPT),Set.of(WEST)),0);phase=1;return;
  }
  pool.tick(ticks);
  if(phase==1){
   if(!pool.get(WEST).ready()||!pool.get(EAST).ready()||pool.get(PARTIAL).failure.isEmpty()||pool.get(MISSING).failure.isEmpty()||pool.get(CORRUPT).failure.isEmpty())return;
   check(PreviewBackend.activeReads()==0,"native storage read permits returned after dependency proofs");check(pool.get(WEST).references==2,"two viewers deduplicate one canonical target lease");check(pool.tickets()==2&&acquires==2,"only two FULL targets acquire loading tickets");check(pool.get(PARTIAL).failure.contains("INCOMPLETE"),"stored CARVERS rejected before loading");check(pool.get(MISSING).failure.contains("DISK_MISSING"),"absent destination rejected before loading");check(pool.get(CORRUPT).failure.contains("READ_FAILED"),"corrupt destination rejected before loading");
   for(var key:List.of(WEST,EAST)){
    var entry=pool.get(key);int aliasX=key.x()<0?key.x()+1536:key.x()-1536;var source=level.getChunkSource().getChunkNow(key.x(),key.z());var packet=PreviewPackets.decode(entry.data,level.registryAccess());check(packet.getX()==key.x()&&packet.getZ()==key.z(),"native wire retains canonical X and Z");check(equivalent(packet,PreviewPackets.decode(PreviewPackets.encode(packet,level.registryAccess()),level.registryAccess())),"native sections/biome/heightmap/light semantic codec round trip");
    var alias=new LevelChunk(level,new ChunkPos(aliasX,key.z()));var read=packet.getChunkData().getReadBuffer();try{alias.replaceWithPacketData(read,packet.getChunkData().getHeightmaps(),consumer->{});}finally{read.release();}
    check(alias.getBlockState(new BlockPos(aliasX*16+1,64,key.z()*16+1)).is(Blocks.GOLD_BLOCK),"detached native alias contains original terrain marker");check(alias.getBlockState(new BlockPos(aliasX*16+2,64,key.z()*16+1)).is(Blocks.WATER),"detached native alias contains original water");
    check(level.getChunkSource().getChunkNow(key.x(),key.z())==source&&source.getPos().x==key.x(),"canonical chunk identity remains unchanged");check(level.getChunkSource().getChunkNow(aliasX,key.z())!=alias,"alias never installed in authoritative chunk source");check(alias.getBlockEntities().isEmpty(),"preview block-entity replicas excluded");
    var corridor=new net.minecraft.world.phys.AABB(key.x()*16+1,64,key.z()*16+1,key.x()*16+1.9,64.9,key.z()*16+1.9);
    byte[] beforeCopy=PreviewPackets.encode(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(source,level.getLightEngine(),null,null),level.registryAccess());
    check(org.humanjourney.core.wrap.traversal.CollisionSnapshot.matches(level,key,entry.data,corridor),"ACKed native collision snapshot matches both seam directions");
    check(Arrays.equals(beforeCopy,PreviewPackets.encode(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(source,level.getLightEngine(),null,null),level.registryAccess())),"detached collision decoding does not mutate canonical blocks/heightmaps/light");
    var remote=new BlockPos(key.x()*16+12,64,key.z()*16+12);var saved=level.getBlockState(remote);level.setBlock(remote,Blocks.STONE.defaultBlockState(),2);
    check(org.humanjourney.core.wrap.traversal.CollisionSnapshot.matches(level,key,entry.data,corridor),"unrelated distant geometry does not invalidate bounded arrival corridor");level.setBlock(remote,saved,2);
    var touched=new BlockPos(key.x()*16+1,64,key.z()*16+1);level.setBlock(touched,Blocks.AIR.defaultBlockState(),2);
    check(!org.humanjourney.core.wrap.traversal.CollisionSnapshot.matches(level,key,entry.data,corridor),"changed arrival collision state rejects stale ACKed snapshot");level.setBlock(touched,Blocks.GOLD_BLOCK.defaultBlockState(),2);
    check(!org.humanjourney.core.wrap.traversal.CollisionSnapshot.matches(level,key,new byte[]{1,2},corridor),"malformed acknowledged snapshot fails closed");check(!level.isPositionEntityTicking(new BlockPos(key.x()*16+1,64,key.z()*16+1)),"loading-only preview does not start distant entity simulation");
   }
   check(ExtentDiagnostics.terrainGenerationSteps()==generation,"preview loading performs zero terrain generation");
   savedBytes=pool.bytes();savedLatency=Math.max(pool.get(WEST).readyMillis,pool.get(EAST).readyMillis);pool.reconcile(List.of(Set.of(WEST)),ticks);check(pool.size()==1&&pool.get(WEST).references==1,"retreat/disconnect releases unwanted/shared references");pool.close();check(acquires==releases&&pool.tickets()==0&&pool.bytes()==0,"all preview-owned tickets and snapshot bytes cleaned");phase=2;
  }
  if(phase==2){if(!benchmark(level))return;
   server.saveAllChunks(false,true,true);check(outsideRecords().equals(before),"no new outside chunk records or alias saves");
   var result=Map.of("performance",performance,"count",checks.size(),"checks",checks,"canonical_packet_bytes",savedBytes,"max_prepare_ms",savedLatency,"terrain_generation_steps",ExtentDiagnostics.terrainGenerationSteps()-generation,"owned_tickets_after_cleanup",pool.tickets(),"client_visual_acceptance",false);
   Files.writeString(Path.of("PREVIEW_SERVER_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));com.mojang.logging.LogUtils.getLogger().info("PREVIEW_SERVER_OK {} checks",checks.size());server.halt(false);server=null;
  }
 }
 private static boolean benchmark(net.minecraft.server.level.ServerLevel level){
  if(benchTrial>=3)return true;
  int radius=new int[]{4,6,8}[benchTrial];
  if(bench==null){
   bench=new PreviewPool(new PreviewBackend(level));var east=new HashSet<PreviewPool.Key>();var west=new HashSet<PreviewPool.Key>();
   for(var c:PreviewPolicy.footprint(767,6,radius))east.add(new PreviewPool.Key(c.canonicalX(),c.z()));
   for(var c:PreviewPolicy.footprint(-768,6,radius))west.add(new PreviewPool.Key(c.canonicalX(),c.z()));
   wanted=new HashSet<>(east);wanted.addAll(west);bench.reconcile(List.of(east,west),ticks);benchAt=System.nanoTime();
  }
  bench.tick(ticks);if(!wanted.stream().allMatch(k->bench.get(k)!=null&&bench.get(k).ready()))return false;
  var row=new LinkedHashMap<String,Object>();row.put("distance",radius);row.put("owners",2);row.put("unique_columns",wanted.size());row.put("ready",wanted.size());row.put("elapsed_ms",(System.nanoTime()-benchAt)/1000000.0);row.put("encoded_bytes",bench.bytes());row.put("owned_tickets",bench.tickets());row.put("heap_used",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());row.put("server_mspt",server.getAverageTickTimeNanos()/1000000.0);row.put("phases",PreviewMetrics.snapshot());performance.add(row);
  bench.close();check(bench.tickets()==0&&bench.bytes()==0,"distance "+radius+" two-owner leases cleaned");bench=null;benchTrial++;return benchTrial>=3;
 }
 private static boolean equivalent(net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket a,net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket b){
  if(a.getX()!=b.getX()||a.getZ()!=b.getZ()||!a.getChunkData().getHeightmaps().keySet().equals(b.getChunkData().getHeightmaps().keySet()))return false;
  for(var key:a.getChunkData().getHeightmaps().keySet())if(!Arrays.equals(a.getChunkData().getHeightmaps().get(key),b.getChunkData().getHeightmaps().get(key)))return false;
  var x=a.getChunkData().getReadBuffer();var y=b.getChunkData().getReadBuffer();try{if(!io.netty.buffer.ByteBufUtil.equals(x,y))return false;}finally{x.release();y.release();}
  var p=a.getLightData();var q=b.getLightData();
  if(!p.getSkyYMask().equals(q.getSkyYMask())||!p.getBlockYMask().equals(q.getBlockYMask())||!p.getEmptySkyYMask().equals(q.getEmptySkyYMask())||!p.getEmptyBlockYMask().equals(q.getEmptyBlockYMask()))return false;
  if(p.getSkyUpdates().size()!=q.getSkyUpdates().size()||p.getBlockUpdates().size()!=q.getBlockUpdates().size())return false;
  for(int i=0;i<p.getSkyUpdates().size();i++)if(!Arrays.equals(p.getSkyUpdates().get(i),q.getSkyUpdates().get(i)))return false;
  for(int i=0;i<p.getBlockUpdates().size();i++)if(!Arrays.equals(p.getBlockUpdates().get(i),q.getBlockUpdates().get(i)))return false;return true;
 }
 private static Set<String> outsideRecords()throws Exception{var out=new TreeSet<String>();try(var files=Files.list(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("region"))){for(var p:files.filter(p->p.toString().endsWith(".mca")).toList()){String[] name=p.getFileName().toString().split("\\.");int rx=Integer.parseInt(name[1]),rz=Integer.parseInt(name[2]);byte[] header;try(var input=Files.newInputStream(p)){header=input.readNBytes(4096);}if(header.length==0)continue;if(header.length!=4096)throw new IllegalStateException("fixture header");for(int i=0;i<1024;i++)if(!SafetyPolicy.chunkInside(rx*32+i%32,rz*32+i/32)&&ByteBuffer.wrap(header,i*4,4).getInt()!=0)out.add(p.getFileName()+":"+i);}}return out;}
 private SafetyServerValidationPreview(){}
}
