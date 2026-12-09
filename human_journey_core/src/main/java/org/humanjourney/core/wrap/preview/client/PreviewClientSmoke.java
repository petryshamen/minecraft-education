package org.humanjourney.core.wrap.preview.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.Minecraft;import org.humanjourney.core.wrap.preview.*;
/** DEV ONLY, excluded from runtime JAR. Connected disposable integrated-server render test. */
public final class PreviewClientSmoke{
 private static net.minecraft.world.level.BlockAndTintGetter heldRegion;private static int heldLight;private static long ackTarget,stableTick,stableGeneration,refreshBefore,meshBefore,dirtyBefore;private static volatile boolean retryObserved,taskDone;private static volatile Throwable taskError;private static int stabilityStep;private static boolean stationaryOk,refreshOk,retreatOk,reapproachOk,idleOk,reloadOk;
 public static boolean suppressAck(long id){if(id<=0)return false;if(ackTarget==0)ackTarget=id;return id==ackTarget&&!retryObserved;}
 public static void observePart(PreviewNetwork.Part p){if(p.transfer()==ackTarget&&p.index()==0)retryObserved=true;}
 private static long clientTicks()throws Exception{var f=PreviewClient.class.getDeclaredField("ticks");f.setAccessible(true);return f.getLong(null);}
 private static void move(Minecraft mc,double x){var server=mc.getSingleplayerServer();UUID id=mc.player.getUUID();server.execute(()->{var p=server.getPlayerList().getPlayer(id);var pose=new net.minecraft.world.entity.PositionMoveRotation(new net.minecraft.world.phys.Vec3(x,p.getY(),100),net.minecraft.world.phys.Vec3.ZERO,-90,20);p.teleportSetPosition(pose,Set.of());p.connection.teleport(pose,Set.of());p.connection.resetPosition();});}
 private static boolean stability(Minecraft mc,Map<String,Long> observations)throws Exception{
  if(taskError!=null)throw new IllegalStateException("stability fixture task failed",taskError);
  if(stabilityStep==0){
   if(!PreviewClient.ready(768,6)||observations.get("meshes_installed")==0)return false;
   stableTick=clientTicks();stableGeneration=observations.get("cache_generation");dirtyBefore=observations.get("invalidations");
   var last=PreviewClient.class.getDeclaredField("lastPlan");last.setAccessible(true);last.setLong(null,stableTick-200);
   var maintenance=PreviewClient.class.getDeclaredMethod("maintenance");maintenance.setAccessible(true);maintenance.invoke(null);
   if(!PreviewClient.ready(768,6)||PreviewClient.observations().get("cache_generation")!=stableGeneration)throw new IllegalStateException("late heartbeat cleared warm alias");idleOk=true;
   taskDone=false;var server=mc.getSingleplayerServer();server.execute(()->server.reloadResources(server.getPackRepository().getSelectedIds()).whenComplete((v,e)->{taskError=e;taskDone=true;}));stabilityStep=1;return false;
  }
  if(stabilityStep==1||stabilityStep==2)if(!PreviewClient.ready(768,6)||observations.get("cache_generation")!=stableGeneration)throw new IllegalStateException("stationary/refresh view reset");
  if(stabilityStep==1){
   if(!taskDone||!retryObserved||clientTicks()-stableTick<160)return false;stationaryOk=reloadOk=true;refreshBefore=observations.get("refresh_installs");meshBefore=observations.get("meshes_installed");stabilityStep=2;
   heldRegion=region(mc,767,5);heldLight=heldRegion.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,new net.minecraft.core.BlockPos(12291,64,97));
   mc.getSingleplayerServer().execute(()->{try{mc.getSingleplayerServer().overworld().setBlock(new net.minecraft.core.BlockPos(-12285,64,97),net.minecraft.world.level.block.Blocks.GLOWSTONE.defaultBlockState(),2);}catch(Throwable e){taskError=e;}});return false;
  }
  if(stabilityStep==2){
   var c=PreviewClient.renderChunk(768,6);if(!c.getBlockState(new net.minecraft.core.BlockPos(12291,64,97)).is(net.minecraft.world.level.block.Blocks.GLOWSTONE)||observations.get("refresh_installs")<=refreshBefore||observations.get("meshes_installed")<=meshBefore||observations.get("invalidations")<=dirtyBefore)return false;
   if(PreviewClient.brightness(net.minecraft.world.level.LightLayer.BLOCK,new net.minecraft.core.BlockPos(12291,64,97))<=heldLight)return false;
   if(heldRegion.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,new net.minecraft.core.BlockPos(12291,64,97))!=heldLight)throw new IllegalStateException("in-flight renderer light snapshot changed");
   refreshOk=true;stabilityStep=3;move(mc,12000);return false;
  }
  if(stabilityStep==3){if(observations.get("cached")!=0||!PreviewServer.diagnostics().contains("sessions=0")||!PreviewServer.diagnostics().contains("loading_only_tickets=0"))return false;retreatOk=true;stabilityStep=4;move(mc,12284);return false;}
  if(stabilityStep==4){if(!PreviewClient.ready(768,6)||!PreviewClient.renderChunk(768,6).getBlockState(new net.minecraft.core.BlockPos(12291,64,97)).is(net.minecraft.world.level.block.Blocks.GLOWSTONE))return false;reapproachOk=true;stabilityStep=5;}
  return true;
 }
 private static net.minecraft.world.level.BlockAndTintGetter region(Minecraft mc,int x,int z)throws Exception{Object copies=java.lang.reflect.Array.newInstance(Class.forName("net.minecraft.client.renderer.chunk.SectionCopy"),27);var constructor=net.minecraft.client.renderer.chunk.RenderSectionRegion.class.getDeclaredConstructor(net.minecraft.world.level.Level.class,int.class,int.class,int.class,copies.getClass());constructor.setAccessible(true);return (net.minecraft.world.level.BlockAndTintGetter)constructor.newInstance(mc.level,x,3,z,copies);}
 private static Object canonicalReference;private static String canonicalLight,paddingLight;private static boolean regressionChecked;private static long lastLog;private static boolean done,checked,queued;private static volatile boolean placed,reloaded;private static volatile Throwable reloadError;private static Map<String,Long> west;private static int stage;private static Map<String,Long> east;private static long began=System.nanoTime();
 public static void tick(){
  var mc=Minecraft.getInstance();if(done||mc.getWindow()==null)return;
  try{
   if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","preview-client-smoke")))throw new IllegalStateException("isolated client smoke only");
   if(System.nanoTime()-lastLog>10000000000L){lastLog=System.nanoTime();com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_WAIT screen={} title={} world={} placed={} observations={}",mc.screen==null?"none":mc.screen.getClass().getName(),mc.screen==null?"none":mc.screen.getTitle().getString(),mc.level!=null,placed,PreviewClient.observations());if(mc.level!=null)com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_SERVER {}",PreviewServer.diagnostics());}
   if(System.nanoTime()-began>180000000000L)throw new IllegalStateException("connected client preview timeout: "+PreviewClient.observations()+" | "+PreviewServer.diagnostics());
   if(!checked){
    if(System.getProperty("humanjourney.wrapVisualPreview")!=null)throw new IllegalStateException("test must run without preview launch flag");
    if(PreviewClient.renderChunk(768,6)!=null||PreviewClient.brightness(net.minecraft.world.level.LightLayer.SKY,new net.minecraft.core.BlockPos(12288,80,100))!=-1||PreviewClient.owns(768,6)||PreviewClient.ready(768,6))throw new IllegalStateException("hooks active without world/session");
    var empty=new it.unimi.dsi.fastutil.longs.LongOpenHashSet();if(PreviewClient.emptySections(empty)!=empty)throw new IllegalStateException("dormant hook changed vanilla empty set");
    var names=Map.of("net.minecraft.client.renderer.chunk.RenderRegionCache",PreviewHooks.Regions.class,"net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection",PreviewHooks.Sections.class,"net.minecraft.client.multiplayer.ClientChunkCache",PreviewHooks.EmptySections.class,"net.minecraft.client.renderer.chunk.RenderSectionRegion",PreviewHooks.Tint.class);
    for(var pair:names.entrySet())if(!pair.getValue().isAssignableFrom(Class.forName(pair.getKey())))throw new IllegalStateException("preview Mixin missing: "+pair.getKey());checked=true;
   }
   if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen backup && backup.getTitle().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupQuestion.experimental").getString())){
    if(!Files.isRegularFile(Path.of("saves","preview-fixture","level.dat")))throw new IllegalStateException("disposable fixture missing");
    for(var widget:backup.children())if(widget instanceof net.minecraft.client.gui.components.Button button && button.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinSkipButton").getString())){button.onPress();return;}
   }
   var server=mc.getSingleplayerServer();if(mc.level==null||mc.player==null||server==null)return;
   if(stage==2){
    if(reloadError!=null)throw new IllegalStateException("fixture reload failed",reloadError);if(!reloaded)return;
    if(PreviewClient.observations().get("cached")!=0||!org.humanjourney.core.wrap.activation.WrapActivation.physicalActive())return;
    if(PreviewClient.owns(768,6)||PreviewClient.owns(-769,6)||PreviewClient.renderChunk(-769,6)!=null||PreviewClient.brightness(net.minecraft.world.level.LightLayer.SKY,new net.minecraft.core.BlockPos(-12304,80,100))!=-1||PreviewClient.ready(-769,6))throw new IllegalStateException("disabled preview aliases still active");
    if(!PreviewServer.diagnostics().contains("canonical_leases=0")||!PreviewServer.diagnostics().contains("loading_only_tickets=0"))throw new IllegalStateException("disabled preview leaked leases");
    if(!lightDigest(mc,-768,6).equals(canonicalLight)||!lightDigest(mc,-769,6).equals(paddingLight))return;
    if(mc.level.getChunkSource().getChunk(-768,6,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false)!=canonicalReference)throw new IllegalStateException("canonical native chunk replaced by alias cleanup");
    var result=new LinkedHashMap<String,Object>();result.put("stationary_stability",stationaryOk);result.put("ack_recovery",retryObserved);result.put("atomic_refresh",refreshOk);result.put("retreat_reapproach",retreatOk&&reapproachOk);result.put("heartbeat_late_retained",idleOk);result.put("unchanged_reload_retained",reloadOk);result.put("tested_directions",2);result.put("east_observations",east);result.put("observations",west);result.put("client_mixin_targets",4);result.put("window_width",mc.getWindow().getWidth());result.put("world_started",true);result.put("visual_gameplay_verified",false);result.put("connected_native_mesh_check",true);result.put("canonical_render_readiness",regressionChecked);result.put("failed_alias_native_packets",regressionChecked);result.put("native_light_unchanged_after_cleanup",true);result.put("datapack_only",true);result.put("dormant_hooks_checked",true);result.put("datapack_disable_cleanup",true);result.put("elapsed_ms",(System.nanoTime()-began)/1000000);
    Files.writeString(Path.of("PREVIEW_CLIENT_STARTUP_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
    com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_CONNECTED_OK: no preview launch flag; dormant hooks; both seam meshes; datapack-disable cleanup; pixel/manual acceptance remains false");done=true;mc.stop();return;
   }
   if(!queued){queued=true;UUID player=mc.player.getUUID();server.execute(()->{
    var p=server.getPlayerList().getPlayer(player);if(p==null){queued=false;return;}
    p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);p.getAbilities().flying=true;p.onUpdateAbilities();
    var pose=new net.minecraft.world.entity.PositionMoveRotation(new net.minecraft.world.phys.Vec3(stage==0?12284:-12284,server.overworld().getMinY()+8,100),net.minecraft.world.phys.Vec3.ZERO,stage==0?-90:90,20);
    p.teleportSetPosition(pose,Set.of());p.connection.teleport(pose,Set.of());p.connection.resetPosition();placed=true;
   });return;}
   if(!placed||mc.screen!=null)return;var observations=PreviewClient.observations();
   if(stage==0&&!stability(mc,observations))return;
   if(observations.get("cached")==0||observations.get("renderer_lookups")==0||observations.get("meshes_installed")==0)return;
   if(!PreviewClient.ready(stage==0?768:-769,6))return;
   if(stage==0){east=Map.copyOf(observations);stage=1;placed=false;queued=false;return;}
   if(observations.get("renderer_lookups")<=east.get("renderer_lookups")||observations.get("meshes_installed")<=east.get("meshes_installed"))return;
   if(mc.player.getX()>=12288||mc.player.getX()< -12288)throw new IllegalStateException("client left canonical extent");
   west=Map.copyOf(observations);if(!probeNativeIsolation(mc))return;stage=2;server.execute(()->{
    try{
     Path resource=Path.of("saves","preview-fixture","datapacks","preview-test","data","human_journey","core","wrap_preview.json");
     if(!Files.isRegularFile(resource))throw new IllegalStateException("disposable preview resource missing");
     Files.writeString(resource,"{\"schema_version\":1,\"enabled\":false,\"development_test_world\":true}");
     server.reloadResources(server.getPackRepository().getSelectedIds()).whenComplete((value,error)->{reloadError=error;reloaded=true;});
    }catch(Throwable error){reloadError=error;reloaded=true;}
   });
  }catch(Throwable error){done=true;com.mojang.logging.LogUtils.getLogger().error("PREVIEW_CLIENT_STARTUP_FAILED",error);mc.stop();}
 }
 private static String lightDigest(Minecraft mc,int x,int z)throws Exception{
  var hash=java.security.MessageDigest.getInstance("SHA-256");var engine=mc.level.getLightEngine();
  hash.update((byte)(engine.lightOnInColumn(net.minecraft.core.SectionPos.getZeroNode(net.minecraft.core.SectionPos.asLong(x,0,z)))?1:0));
  for(var layer:net.minecraft.world.level.LightLayer.values())for(int y=engine.getMinLightSection();y<engine.getMaxLightSection();y++){
   var data=engine.getLayerListener(layer).getDataLayerData(net.minecraft.core.SectionPos.of(x,y,z));hash.update((byte)(data==null?0:1));if(data!=null)hash.update(data.getData());
  }return java.util.HexFormat.of().formatHex(hash.digest());
 }
 private static boolean probeNativeIsolation(Minecraft mc)throws Exception{
  var cache=mc.level.getChunkSource();var status=net.minecraft.world.level.chunk.status.ChunkStatus.FULL;
  var padding=cache.getChunk(-769,6,status,false);var canonical=cache.getChunk(-768,6,status,false);if(padding==null||canonical==null)return false;
  Class<?> type=Class.forName("net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection");
  var constructor=type.getDeclaredConstructor(net.minecraft.client.renderer.chunk.SectionRenderDispatcher.class,int.class,long.class);constructor.setAccessible(true);
  Object section=constructor.newInstance(mc.levelRenderer.getSectionRenderDispatcher(),-1,net.minecraft.core.SectionPos.asLong(-768,4,6));
  var exists=type.getDeclaredMethod("doesChunkExistAt",long.class);exists.setAccessible(true);long neighbor=net.minecraft.core.SectionPos.asLong(-769,4,6);
  // Native padding must already be light-ready. No alias readiness is used as the baseline.
  if(!mc.level.getLightEngine().lightOnInColumn(net.minecraft.core.SectionPos.getZeroNode(neighbor)))return false;
  var region=region(mc,-770,5);
  var aliasPos=new net.minecraft.core.BlockPos(-12303,80,97);
  if(region.getBrightness(net.minecraft.world.level.LightLayer.SKY,aliasPos)!=PreviewClient.brightness(net.minecraft.world.level.LightLayer.SKY,aliasPos))throw new IllegalStateException("renderer-only alias light path missing");
  canonicalReference=canonical;canonicalLight=lightDigest(mc,-768,6);paddingLight=lightDigest(mc,-769,6);
  var nativePacket=new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(padding,mc.level.getLightEngine(),null,null);
  PreviewClient.clear();
  if(!lightDigest(mc,-768,6).equals(canonicalLight)||!lightDigest(mc,-769,6).equals(paddingLight))throw new IllegalStateException("alias cleanup mutated native light");
  var plan=PreviewClient.class.getDeclaredMethod("plan",PreviewNetwork.Plan.class);plan.setAccessible(true);
  plan.invoke(null,new PreviewNetwork.Plan(UUID.randomUUID(),1,true,4,List.of(new PreviewPolicy.Cell(767,6,-769)),"controlled all-rejected/no-data probe"));
  if(PreviewClient.ready(-769,6)||PreviewClient.owns(-769,6))throw new IllegalStateException("unready request owns native padding");
  if(!(Boolean)exists.invoke(section,neighbor))throw new IllegalStateException("unready alias vetoed canonical render neighbor");
  // Real native handler calls, not a source-text substitute: forget must pass while a rejected alias is planned.
  mc.getConnection().handleForgetLevelChunk(new net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket(new net.minecraft.world.level.ChunkPos(-769,6)));
  if(cache.getChunk(-769,6,status,false)!=null)throw new IllegalStateException("rejected alias suppressed native unload");
  mc.getConnection().handleLevelChunkWithLight(nativePacket);
  if(cache.getChunk(-769,6,status,false)==null)throw new IllegalStateException("rejected alias suppressed native chunk");
  if(cache.getChunk(-768,6,status,false)!=canonical)throw new IllegalStateException("canonical chunk identity changed");
  PreviewClient.clear();regressionChecked=true;return true;
 }
 private PreviewClientSmoke(){}
}
