package org.humanjourney.core.wrap.safety;
import java.util.*;import java.nio.*;import java.nio.file.*;import java.util.concurrent.*;
import net.minecraft.server.*;import net.minecraft.server.level.*;import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.chunk.status.*;
import net.minecraft.world.level.block.Blocks;import net.minecraft.world.entity.*;import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.*;import net.minecraftforge.event.TickEvent;import org.humanjourney.core.wrap.*;
/** DEV ONLY; excluded from runtime JAR. All worlds/fixtures live in build/safety-server. */
public final class SafetyServerValidation {
 private static MinecraftServer server;private static int phase,ticks;private static Throwable failure;private static Set<String> before;private static Optional<net.minecraft.nbt.CompoundTag> outsideTagBefore;
 private static final List<String> checks=new ArrayList<>();private static final ChunkPos FAR=new ChunkPos(-682,-269);
 private static void check(boolean ok,String label){if(!ok)throw new IllegalStateException(label);checks.add(label);}
 public static void register(){
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("Isolated fixture only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null||failure!=null)return;try{run();}catch(Throwable t){failure=t;com.mojang.logging.LogUtils.getLogger().error("EARTH_REPAIR_FAILED phase="+phase,t);try{Files.writeString(Path.of("FAILED.txt"),t.toString());}catch(Exception ignored){}server.halt(false);}});
 }
 private static void run()throws Exception{
  ticks++;var level=server.overworld();String mode=System.getProperty("humanjourney.safetyPhase","verify");
  if(mode.equals("prepare")){
   if(phase==0){check(!EarthProtection.ready(),"protection-disabled fixture uses vanilla pipeline");for(var pos:List.of(new ChunkPos(0,0),new ChunkPos(20,20),new ChunkPos(766,0),FAR))level.getChunk(pos.x,pos.z);
    level.setBlock(new BlockPos(320,62,320),Blocks.GOLD_BLOCK.defaultBlockState(),2);level.setBlock(new BlockPos(320,63,320),Blocks.WATER.defaultBlockState(),2);phase=1;
   }else if(ticks>20){server.saveAllChunks(false,true,true);Files.writeString(Path.of("PREPARED.txt"),"isolated fixture only");server.halt(false);server=null;}return;
  }
  if(ticks>1000)throw new IllegalStateException("unload/reload timeout "+ExtentDiagnostics.details());
  if(phase==0){
   check(EarthProtection.ready(),"protection active after real dedicated restart");check(!WrapConfig.ENABLED.get(),"protection alone does not request crossing");check(SafetyRuntime.status().contains("wrapping_active=false"),"crossing remains inactive");
   before=outsideRecords();outsideTagBefore=level.getChunkSource().chunkMap.read(new ChunkPos(768,0)).get(10,TimeUnit.SECONDS);
   var raw=level.getChunkSource().chunkMap.read(new ChunkPos(20,20)).get(10,TimeUnit.SECONDS).orElseThrow();
   check(mode.equals("verify")?raw.getString("Status").orElse("").equals("liquid_carvers"):raw.getString("Status").orElse("").equals("minecraft:full"),"legacy fixture on first restart / completed fixture on subsequent restart");
   var legacy=level.getChunk(20,20);check(legacy.getPersistedStatus()==ChunkStatus.FULL,"legacy non-FULL import completes through native pipeline");
   check(level.getBlockState(new BlockPos(320,62,320)).is(Blocks.GOLD_BLOCK),"existing imported block marker preserved");check(level.getFluidState(new BlockPos(320,63,320)).is(net.minecraft.tags.FluidTags.WATER),"existing imported fluid preserved");
   var far=level.getChunk(FAR.x,FAR.z);check(far.getPersistedStatus()==ChunkStatus.FULL,"cold existing FULL chunk loads inside Earth");
   for(int x:new int[]{12270,12287,12288,12320,-12289}){level.getBlockState(new BlockPos(x,65,0));level.getFluidState(new BlockPos(x,65,0));}
   check(level.getChunk(768,0) instanceof EmptyLevelChunk,"outside native FULL query resolves read-only native padding");
   check(level.getBlockState(new BlockPos(12288,65,0)).is(Blocks.VOID_AIR),"outside normal block reads are safe without terrain");check(level.getFluidState(new BlockPos(12288,65,0)).isEmpty(),"outside normal fluid reads are safe");
   check(!level.setBlock(new BlockPos(12288,65,0),Blocks.DIAMOND_BLOCK.defaultBlockState(),2),"outside writes rejected");
   var cachedPadding=level.getChunk(768,0);boolean sameCache=true;for(int i=0;i<128;i++){sameCache&=level.getChunk(768,0)==cachedPadding;level.getBlockState(new BlockPos(12288,65,0));}
   check(sameCache,"repeated required queries hit native cache without denial/retry loop");
   check(!EarthProtection.active(server.getLevel(Level.NETHER))&&!EarthProtection.active(server.getLevel(Level.END)),"Nether and End remain outside protection");
   level.getChunkSource().removeTicketWithRadius(TicketType.UNKNOWN,FAR,0);server.saveAllChunks(false,true,true);phase=1;return;
  }
  if(phase==1){
   if(level.getChunkSource().getChunkNow(FAR.x,FAR.z)!=null)return;
   check(true,"real native unload completed");
   dynamicRead(level,new BlockPos(FAR.getMinBlockX()+1,65,FAR.getMinBlockZ()+1));
   check(level.getChunkSource().getChunkNow(FAR.x,FAR.z)!=null,"Dynamic Lights removeLight cold-read reloads existing chunk");
   var player=new ServerPlayer(server,level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"RepairFixture"),ClientInformation.createDefault());
   var connection=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);player.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,connection,player,net.minecraft.server.network.CommonListenerCookie.createInitial(player.getGameProfile(),false));
   for(var pos:List.of(new BlockPos(320,65,320),new BlockPos(12270,65,0),new BlockPos(FAR.getMinBlockX()+1,71,FAR.getMinBlockZ()+1),new BlockPos(1,65,1))){level.getChunk(pos.getX()>>4,pos.getZ()>>4);player.teleportSetPosition(new PositionMoveRotation(Vec3.atCenterOf(pos),Vec3.ZERO,0,0),Set.of());player.doTick();level.getBlockState(pos);level.getFluidState(pos);dynamicRead(level,pos);}
   check(true,"native player doTick fluid-on-eyes and position teleport paths survive distant regions / boundary return");
   check(ExtentDiagnostics.summary().contains("failed_native_reads=0"),"no failed native reads during normal existing loads");
   check(ExistingDestination.ticketCount()==0,"no wrap jobs/tickets required for ordinary world loading");
   server.saveAllChunks(false,true,true);check(outsideTagBefore.equals(level.getChunkSource().chunkMap.read(new ChunkPos(768,0)).get(10,TimeUnit.SECONDS)),"pre-existing outside saved chunk remains unchanged");check(outsideRecords().equals(before),"zero new outside chunk records across reads, light, tick and native completion");
   var result=Map.of("checks",checks,"count",checks.size(),"phase",mode,"tick",ticks,"new_outside_chunk_records",0,"live_gameplay_acceptance",false,"diagnostics",ExtentDiagnostics.details());
   Files.writeString(Path.of("EARTH_SAFETY_SERVER_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
   com.mojang.logging.LogUtils.getLogger().info("EARTH_SAFETY_SERVER_OK {} checks phase={} | {}",checks.size(),mode,ExtentDiagnostics.summary());server.halt(false);server=null;
  }
 }
 private static void dynamicRead(ServerLevel level,BlockPos pos)throws Exception{
  Class<?> api=Class.forName("atomicstryker.dynamiclights.server.IDynamicLightSource"),container=Class.forName("atomicstryker.dynamiclights.server.DynamicLightSourceContainer");
  var entity=net.minecraft.world.entity.EntityType.ARMOR_STAND.create(level,EntitySpawnReason.COMMAND);entity.absSnapTo(pos.getX(),pos.getY(),pos.getZ(),0,0);
  Object source=java.lang.reflect.Proxy.newProxyInstance(api.getClassLoader(),new Class<?>[]{api},(proxy,method,args)->method.getName().equals("getAttachmentEntity")?entity:method.getName().equals("getLightLevel")?Integer.valueOf(14):null);
  Object instance=container.getConstructor(api).newInstance(source);var field=container.getDeclaredField("activeLightPos");field.setAccessible(true);((BlockPos.MutableBlockPos)field.get(instance)).set(pos);
  var remove=container.getDeclaredMethod("removeLight",Level.class);remove.setAccessible(true);remove.invoke(instance,level);
 }
 private static Set<String> outsideRecords()throws Exception{
  var result=new TreeSet<String>();try(var files=Files.list(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("region"))){for(var p:files.filter(p->p.toString().endsWith(".mca")).toList()){
   String[] names=p.getFileName().toString().split("\\.");int rx=Integer.parseInt(names[1]),rz=Integer.parseInt(names[2]);byte[] header;try(var in=Files.newInputStream(p)){header=in.readNBytes(4096);}if(header.length==0)continue;if(header.length!=4096)throw new java.io.IOException("Truncated fixture header");
   for(int i=0;i<1024;i++)if(!SafetyPolicy.chunkInside(rx*32+i%32,rz*32+i/32)&&ByteBuffer.wrap(header,i*4,4).getInt()!=0)result.add(p.getFileName()+":"+i);
  }}return result;
 }
 private SafetyServerValidation(){}
}
