package org.humanjourney.core.wrap.preview.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.Minecraft;import net.minecraft.core.SectionPos;import org.humanjourney.core.wrap.preview.*;
/** Disposable native connected-client benchmark. Software-rendered CI, not manual visual acceptance. */
public final class PreviewPerformanceSmoke{
 private static final List<Map<String,Object>> rows=new ArrayList<>();private static int trial=-1;private static boolean done;private static long start=System.nanoTime(),at,readyAt,frames,priorFrame,firstAll;private static long frameTotal,frameMax;private static double yaw,pitch;private static String problem="";
 private static int distance(){return new int[]{4,4,6,6,8,8}[trial];}
 private static boolean east(){return trial%2==0;}
 private static int visibleAliases(Minecraft mc)throws Exception{
  var f=mc.levelRenderer.getClass().getDeclaredField("visibleSections");f.setAccessible(true);int count=0;
  for(var v:(Iterable<?>)f.get(mc.levelRenderer)){var s=(net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection)v;long p=s.getSectionNode();if(PreviewClient.ready(SectionPos.x(p),SectionPos.z(p))&&s.getSectionMesh().hasRenderableLayers())count++;}
  return count;
 }
 private static void begin(Minecraft mc){
  trial++;at=System.nanoTime();firstAll=0;readyAt=frames=frameTotal=frameMax=priorFrame=0;problem="";PreviewClient.clear();
  mc.options.renderDistance().set(distance());mc.options.broadcastOptions();
  var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
  server.execute(()->{server.getPlayerList().setViewDistance(distance());var p=server.getPlayerList().getPlayer(id);p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);p.getAbilities().flying=true;p.onUpdateAbilities();var pose=new net.minecraft.world.entity.PositionMoveRotation(new net.minecraft.world.phys.Vec3(east()?12284:-12284,server.overworld().getMinY()+8,100),net.minecraft.world.phys.Vec3.ZERO,east()?-90:90,20);p.teleportSetPosition(pose,Set.of());p.connection.teleport(pose,Set.of());p.connection.resetPosition();});
 }
 public static void tick(){
  if(done)return;var mc=Minecraft.getInstance();
  try{
   if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","preview-client-smoke")))throw new IllegalStateException("disposable benchmark only");
   if(System.nanoTime()-start>500_000_000_000L)throw new IllegalStateException("performance client deadline");
   if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen backup){for(var w:backup.children())if(w instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinSkipButton").getString())){b.onPress();return;}}
   if(mc.level==null||mc.player==null||mc.getSingleplayerServer()==null)return;
   if(trial<0){begin(mc);return;}if(mc.screen!=null)return;
   long now=System.nanoTime();if(priorFrame!=0){long dt=now-priorFrame;frameTotal+=dt;frameMax=Math.max(frameMax,dt);frames++;}priorFrame=now;
   var obs=PreviewClient.observations();int expected=distance()==4?55:distance()==6?105:171;boolean position=east()?mc.player.getX()>12280:mc.player.getX()< -12280;
   if(position&&readyAt==0){yaw=mc.player.getYRot();pitch=mc.player.getXRot();readyAt=now;}
   if(readyAt>0&&(mc.player.getYRot()!=yaw||mc.player.getXRot()!=pitch))throw new IllegalStateException("camera changed during fixed-camera trial");
   boolean all=position&&obs.get("cached")==expected&&obs.get("pending_invalidations")==0;
   int visible=all?visibleAliases(mc):0;if(all&&firstAll==0)firstAll=now;
   if((all&&visible>0&&firstAll>0&&now-firstAll>3_000_000_000L)||now-at>65_000_000_000L){
    var server=mc.getSingleplayerServer();var row=new LinkedHashMap<String,Object>();row.put("distance",distance());row.put("direction",east()?"east":"west");row.put("expected",expected);row.put("cached",obs.get("cached"));row.put("visible_nonempty_alias_sections",visible);row.put("camera_fixed",true);row.put("all_eligible_ready",all);row.put("first_ready_ms",firstAll==0?-1:(firstAll-at)/1000000.0);row.put("elapsed_ms",(now-at)/1000000.0);row.put("frame_mean_ms",frames==0?0:frameTotal/1000000.0/frames);row.put("frame_max_ms",frameMax/1000000.0);row.put("server_mspt",server.getAverageTickTimeNanos()/1000000.0);row.put("heap_used",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());row.put("observations",obs);row.put("phases",PreviewMetrics.snapshot());row.put("server",PreviewServer.diagnostics());rows.add(row);
    com.mojang.logging.LogUtils.getLogger().info("PREVIEW_PERFORMANCE_ROW {}",new com.google.gson.Gson().toJson(row));
    if(trial<5){begin(mc);return;}
    var report=Map.of("rows",rows,"software_renderer",true,"manual_visual_acceptance",false,"complete",rows.size()==6);
    Files.writeString(Path.of("PREVIEW_PERFORMANCE.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));done=true;mc.stop();
   }
  }catch(Throwable e){done=true;com.mojang.logging.LogUtils.getLogger().error("PREVIEW_PERFORMANCE_FAILED",e);mc.stop();}
 }
 private PreviewPerformanceSmoke(){}
}
