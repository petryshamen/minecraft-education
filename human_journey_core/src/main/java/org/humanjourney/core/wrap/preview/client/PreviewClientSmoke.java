package org.humanjourney.core.wrap.preview.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.Minecraft;import org.humanjourney.core.wrap.preview.*;
/** DEV ONLY, excluded from runtime JAR. Connected disposable integrated-server render test. */
public final class PreviewClientSmoke{
 private static long lastLog;private static boolean done,checked,queued;private static volatile boolean placed,reloaded;private static volatile Throwable reloadError;private static Map<String,Long> west;private static int stage;private static Map<String,Long> east;private static long began=System.nanoTime();
 public static void tick(){
  var mc=Minecraft.getInstance();if(done||mc.getWindow()==null)return;
  try{
   if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","preview-client-smoke")))throw new IllegalStateException("isolated client smoke only");
   if(System.nanoTime()-lastLog>10000000000L){lastLog=System.nanoTime();com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_WAIT screen={} title={} world={} placed={} observations={}",mc.screen==null?"none":mc.screen.getClass().getName(),mc.screen==null?"none":mc.screen.getTitle().getString(),mc.level!=null,placed,PreviewClient.observations());if(mc.level!=null)com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_SERVER {}",PreviewServer.diagnostics());}
   if(System.nanoTime()-began>180000000000L)throw new IllegalStateException("connected client preview timeout: "+PreviewClient.observations()+" | "+PreviewServer.diagnostics());
   if(!checked){
    if(System.getProperty("humanjourney.wrapVisualPreview")!=null)throw new IllegalStateException("test must run without preview launch flag");
    if(PreviewClient.renderChunk(768,6)!=null||PreviewClient.lightChunk(768,6)!=null||PreviewClient.owns(768,6)||PreviewClient.ready(768,6))throw new IllegalStateException("hooks active without world/session");
    var empty=new it.unimi.dsi.fastutil.longs.LongOpenHashSet();if(PreviewClient.emptySections(empty)!=empty)throw new IllegalStateException("dormant hook changed vanilla empty set");
    var names=Map.of("net.minecraft.client.renderer.chunk.RenderRegionCache",PreviewHooks.Regions.class,"net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection",PreviewHooks.Sections.class,"net.minecraft.client.multiplayer.ClientChunkCache",PreviewHooks.EmptySections.class,"net.minecraft.client.multiplayer.ClientPacketListener",PreviewHooks.Listener.class,"net.minecraft.client.renderer.chunk.RenderSectionRegion",PreviewHooks.Tint.class,"net.minecraft.world.level.chunk.ChunkSource",PreviewHooks.LightSource.class);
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
    if(PreviewClient.owns(768,6)||PreviewClient.owns(-769,6)||PreviewClient.renderChunk(-769,6)!=null||PreviewClient.lightChunk(-769,6)!=null||PreviewClient.ready(-769,6))throw new IllegalStateException("disabled preview aliases still active");
    if(!PreviewServer.diagnostics().contains("canonical_leases=0")||!PreviewServer.diagnostics().contains("loading_only_tickets=0"))throw new IllegalStateException("disabled preview leaked leases");
    var result=new LinkedHashMap<String,Object>();result.put("tested_directions",2);result.put("east_observations",east);result.put("observations",west);result.put("client_mixin_targets",6);result.put("window_width",mc.getWindow().getWidth());result.put("world_started",true);result.put("visual_gameplay_verified",false);result.put("connected_native_mesh_check",true);result.put("datapack_only",true);result.put("dormant_hooks_checked",true);result.put("datapack_disable_cleanup",true);result.put("elapsed_ms",(System.nanoTime()-began)/1000000);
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
   if(observations.get("cached")==0||observations.get("renderer_lookups")==0||observations.get("meshes_installed")==0)return;
   if(!PreviewClient.ready(stage==0?768:-769,6))return;
   if(stage==0){east=Map.copyOf(observations);stage=1;placed=false;queued=false;return;}
   if(observations.get("renderer_lookups")<=east.get("renderer_lookups")||observations.get("meshes_installed")<=east.get("meshes_installed"))return;
   if(mc.player.getX()>=12288||mc.player.getX()< -12288)throw new IllegalStateException("client left canonical extent");
   west=Map.copyOf(observations);stage=2;server.execute(()->{
    try{
     Path resource=Path.of("saves","preview-fixture","datapacks","preview-test","data","human_journey","core","wrap_preview.json");
     if(!Files.isRegularFile(resource))throw new IllegalStateException("disposable preview resource missing");
     Files.writeString(resource,"{\"schema_version\":1,\"enabled\":false,\"development_test_world\":true}");
     server.reloadResources(server.getPackRepository().getSelectedIds()).whenComplete((value,error)->{reloadError=error;reloaded=true;});
    }catch(Throwable error){reloadError=error;reloaded=true;}
   });
  }catch(Throwable error){done=true;com.mojang.logging.LogUtils.getLogger().error("PREVIEW_CLIENT_STARTUP_FAILED",error);mc.stop();}
 }
 private PreviewClientSmoke(){}
}
