package org.humanjourney.core.wrap.traversal.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.Minecraft;import net.minecraft.core.*;import net.minecraft.world.phys.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.entity.*;import net.minecraft.world.*;import net.minecraftforge.event.TickEvent;import net.minecraftforge.event.server.ServerStoppedEvent;
import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.safety.*;
/** DEV ONLY. Native input + packets in a disposable integrated world, never a user save. */
public final class TraversalClientSmoke{
 private record View(double x,double y,double z,float yaw,float pitch,long time,int leases,String traversal,String preview,boolean inventoryOk){}
 private static volatile View view;private static volatile boolean taskDone;private static volatile Throwable taskError;private static volatile int serverBlock=-1;private static boolean registered,done,started;private static int stage,trial;private static long began=System.nanoTime(),stageAt,lastLog,baselineCrossings,blockedAt,timeoutEpoch=-1;private static Object world,player;private static float look;private static double previousX,maxFrameStep,crossVelocity;private static int visibleMinimum=Integer.MAX_VALUE;private static final List<Map<String,Object>> trials=new ArrayList<>();private static final List<String> checks=new ArrayList<>();private static BlockPos block;private static boolean timeoutRequested,missingHeld,deathCleaned;private static long expectedChart;
 public static boolean suppressFrameAck(long epoch){if(!timeoutRequested)return false;if(timeoutEpoch<0)timeoutEpoch=epoch;return epoch==timeoutEpoch;}
 private static void check(boolean v,String message){if(!v)throw new IllegalStateException(message);checks.add(message);}
 private static long crossings(){return ((Number)TraversalClient.observations().get("crossings")).longValue();}
 private static void key(Minecraft mc,boolean down){mc.options.keyUp.setDown(down);}
 private static int visible(Minecraft mc)throws Exception{
  var f=mc.levelRenderer.getClass().getDeclaredField("visibleSections");f.setAccessible(true);int n=0;for(var value:(Iterable<?>)f.get(mc.levelRenderer))if(((net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection)value).getSectionMesh().hasRenderableLayers())n++;return n;
 }
 private static void task(Minecraft mc,Runnable body){taskDone=false;taskError=null;mc.getSingleplayerServer().execute(()->{try{body.run();}catch(Throwable e){taskError=e;}finally{taskDone=true;}});}
 private static void placement(Minecraft mc,double x,double y,double z,float yaw,boolean flying){
  var server=mc.getSingleplayerServer();var id=mc.player.getUUID();task(mc,()->{var p=server.getPlayerList().getPlayer(id);p.setGameMode(GameType.CREATIVE);p.getAbilities().flying=flying;p.onUpdateAbilities();var pos=new PositionMoveRotation(new Vec3(x,y,z),Vec3.ZERO,yaw,0);p.connection.teleport(pos,Set.of());p.connection.resetPosition();});
 }
 private static void next(Minecraft mc){
  key(mc,false);baselineCrossings=crossings();boolean east=trial%2==0,flight=trial<2;double x=east?12287.4:-12284;
  expectedChart=TraversalClient.chart()+(east?1:-1);placement(mc,x,flight?-48:-60,flight?100:200,east?-90:90,flight);stage=2;stageAt=System.nanoTime();maxFrameStep=0;visibleMinimum=Integer.MAX_VALUE;
 }
 public static void tick(){
  if(done)return;var mc=Minecraft.getInstance();
  try{
   if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","traversal-client-smoke"))||!Files.isRegularFile(Path.of("saves/traversal-fixture/HJ_TRAVERSAL_FIXTURE.txt")))throw new IllegalStateException("disposable traversal fixture only");
   if(System.nanoTime()-began>360_000_000_000L)throw new IllegalStateException("traversal client deadline stage="+stage+" trial="+trial+" client="+TraversalClient.observations()+" server="+view);
   if(System.nanoTime()-lastLog>10_000_000_000L){lastLog=System.nanoTime();com.mojang.logging.LogUtils.getLogger().info("TRAVERSAL_CLIENT_WAIT stage={} trial={} client={} server={}",stage,trial,TraversalClient.observations(),view);}
   if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen backup){for(var widget:backup.children())if(widget instanceof net.minecraft.client.gui.components.Button button&&button.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinSkipButton").getString())){button.onPress();return;}}
   var server=mc.getSingleplayerServer();if(mc.level==null||mc.player==null||server==null){if(started)throw new IllegalStateException("unexpected connected-client disconnect stage="+stage);return;}
   if(!registered){
    registered=true;world=mc.level;player=mc.player;UUID id=mc.player.getUUID();
    TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(e.getServer()==server){var p=server.getPlayerList().getPlayer(id);if(p!=null)view=new View(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot(),p.level().getGameTime(),ExistingDestination.leaseCount(),TraversalServer.status(),org.humanjourney.core.wrap.preview.PreviewServer.conciseStatus(id),p.getInventory().getItem(8).is(net.minecraft.world.item.Items.DIAMOND)&&p.getInventory().getItem(8).getCount()==7&&p.getInventory().getItem(8).get(net.minecraft.core.component.DataComponents.CUSTOM_NAME)!=null&&p.getInventory().getItem(8).get(net.minecraft.core.component.DataComponents.CUSTOM_NAME).getString().equals("Traversal sentinel"));}});
    ServerStoppedEvent.BUS.addListener(e->{if(e.getServer()==server)try{Files.writeString(Path.of("TRAVERSAL_SERVER_CLEANUP_OK.json"),new com.google.gson.Gson().toJson(Map.of("owned_tickets",ExistingDestination.ticketCount(),"busy",TraversalServer.busy(),"canonical_persistence",true)));}catch(Exception error){throw new RuntimeException(error);}});
   }
   if(taskError!=null)throw new IllegalStateException("native fixture task",taskError);
   if(stage==0){
    if(!TraversalClient.active())return;started=true;task(mc,()->{
     var sentinel=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND,7);sentinel.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Traversal sentinel"));server.getPlayerList().getPlayer(mc.player.getUUID()).getInventory().setItem(8,sentinel);
     var l=server.overworld();for(int cx:List.of(-768,-767,-766,-765,764,765,766,767))for(int cz=4;cz<=8;cz++){l.getChunk(cx,cz);for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++)for(int y=-60;y<=-53;y++)l.setBlock(new BlockPos(x,y,z),Blocks.WATER.defaultBlockState(),2);}
    });stage=1;return;
   }
   if(stage==1){if(!taskDone)return;next(mc);return;}
   if(stage==2){
    if(!taskDone||view==null||mc.screen!=null)return;
    double source=trial%2==0?12287.4:-12284;double present=source+TraversalClient.chart()*24576.0;
    if(Math.abs(mc.player.getX()-present)>.2||Math.abs(view.x()-source)>.2||!TraversalClient.active())return;
    check(mc.level==world&&mc.player==player,"placement retains client level/player trial "+trial);
    look=mc.player.getYRot();previousX=mc.player.getX();baselineCrossings=crossings();stage=3;stageAt=System.nanoTime();key(mc,true);return;
   }
   if(stage==3){
    if(mc.screen!=null)throw new IllegalStateException("loading or other screen during crossing "+mc.screen.getClass().getName());
    checkRuntime(mc);double dx=Math.abs(mc.player.getX()-previousX);maxFrameStep=Math.max(maxFrameStep,dx);previousX=mc.player.getX();
    if(dx>3)throw new IllegalStateException("presentation camera/position snap "+dx);
    if(Math.abs(net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot()-look))>.01||Math.abs(mc.player.getXRot())>.01)throw new IllegalStateException("unexpected look change");
    int seen=visible(mc);if(seen>0)visibleMinimum=Math.min(visibleMinimum,seen);
    if(crossings()<=baselineCrossings)return;
    check(TraversalClient.chart()==expectedChart,"acknowledged expected chart trial "+trial);crossVelocity=mc.player.getDeltaMovement().x;check(crossVelocity*(trial%2==0?1:-1)>=-.001,"horizontal direction preserved at release trial "+trial);
    if(trial==0){var sample=new BlockPos((int)Math.floor(mc.player.getX()),-52,100);var drink=new toughasnails.network.DrinkInWorldPacket(sample);check(((org.humanjourney.core.water.DrinkPacketAccess)drink).hjPosition().equals(new BlockPos(TraversalMath.canonicalBlock(sample.getX()),sample.getY(),sample.getZ())),"TAN hand-drink packet preserves canonical water position");}
    key(mc,false);stage=4;blockedAt=view.time();return;
   }
   if(stage==4){
    if(view.time()-blockedAt<12)return;
    check(view.x()>=-12288&&view.x()<12288,"server canonical after crossing trial "+trial);check(view.inventoryOk(),"inventory count and custom component preserved trial "+trial);
    check(Math.abs(mc.player.getX()-(view.x()+TraversalClient.chart()*24576.0))<.3,"client/server frame agrees trial "+trial);
    check(visibleMinimum!=Integer.MAX_VALUE&&visible(mc)>0,"native terrain stays in visible list trial "+trial);
    var row=new LinkedHashMap<String,Object>();row.put("trial",trial);row.put("mode",trial<2?"creative_flight_water":"walking_land");row.put("direction",trial%2==0?"east":"west");row.put("canonical_x",view.x());row.put("presented_x",mc.player.getX());row.put("chart",TraversalClient.chart());row.put("max_frame_x_step",maxFrameStep);row.put("velocity_x_at_release",crossVelocity);row.put("minimum_nonempty_visible_sections",visibleMinimum);row.put("elapsed_ms",(System.nanoTime()-stageAt)/1000000);trials.add(row);
    if(trial==2){beginInteractions(mc);return;}
    trial++;if(trial<6){next(mc);return;}
    beginTimeout(mc);return;
   }
   if(stage>=10&&stage<=18){interactions(mc);return;}
   if(stage==20){
    if(!taskDone||Math.abs(mc.player.getX()-(12287.4+TraversalClient.chart()*24576.0))>.2)return;
    timeoutRequested=true;timeoutEpoch=-1;baselineCrossings=crossings();key(mc,true);stage=21;return;
   }
   if(stage==21){
    if(timeoutEpoch>=0){key(mc,false);stage=22;stageAt=System.nanoTime();}return;
   }
   if(stage==22){
    if(TraversalClient.chart()==0&&view.x()>12280&&view.traversal().contains("failed=1")&&!((Boolean)TraversalClient.observations().get("pending"))){
     timeoutRequested=false;check(crossings()==baselineCrossings,"timeout rollback does not count as successful crossing");check(TraversalClient.chart()==0,"timeout restores source chart");check(view.x()>12280&&view.x()<12288,"timeout retains canonical source");check(Math.abs(mc.player.getX()-view.x())<.3,"timeout source client/server synchronised");beginMissing(mc);return;
    }return;
   }
   if(stage==30){
    if(!taskDone||Math.abs(mc.player.getZ()-512)>.2||Math.abs(mc.player.getX()-12287.4)>.2)return;key(mc,true);blockedAt=view.time();baselineCrossings=crossings();stage=31;return;
   }
   if(stage==31){
    if(view.time()-blockedAt<60)return;key(mc,false);
    check(crossings()==baselineCrossings&&view.x()<12288&&mc.player.getX()<12288,"genuinely missing destination safely holds player");
    check(view.preview().contains("DISK_MISSING"),"missing destination stays diagnosed");missingHeld=true;
    placement(mc,12287.4,-48,100,-90,true);stage=35;return;
   }
   if(stage==35){if(!taskDone||Math.abs(mc.player.getZ()-100)>.2||Math.abs(mc.player.getX()-12287.4)>.2)return;baselineCrossings=crossings();key(mc,true);stage=36;return;}
   if(stage==36){
    if(crossings()<=baselineCrossings)return;key(mc,false);check(TraversalClient.chart()==1,"death cleanup starts in nonzero frame");
    task(mc,()->{var p=server.getPlayerList().getPlayer(mc.player.getUUID());server.getPlayerList().saveAll();try{Files.copy(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("playerdata").resolve(p.getUUID()+".dat"),Path.of("TRAVERSAL_CANONICAL_PLAYER.dat"));Files.writeString(Path.of("TRAVERSAL_CANONICAL_PLAYER_EXPECTED.json"),new com.google.gson.Gson().toJson(Map.of("x",p.getX(),"y",p.getY(),"z",p.getZ(),"client_chart_at_save",1)));}catch(java.io.IOException error){throw new RuntimeException(error);}p.setHealth(0);p.die(p.damageSources().genericKill());});stage=37;return;
   }
   if(stage==37){if(!taskDone||mc.player.isAlive()||view.leases()!=0)return;check(!TraversalServer.busy(),"death clears pending server transaction and leases");mc.player.respawn();stage=38;return;}
   if(stage==38){
    if(!mc.player.isAlive()||TraversalClient.chart()!=0||mc.level.dimension()!=Level.OVERWORLD)return;
    check(TraversalClient.chart()==0,"native respawn resets presentation frame");deathCleaned=true;
    task(mc,()->{var p=server.getPlayerList().getPlayer(mc.player.getUUID());p.teleportTo(server.getLevel(Level.NETHER),0,80,0,Set.of(),0,0,true);});stage=40;return;
   }
   if(stage==40){
    if(!taskDone||mc.level.dimension()!=Level.NETHER)return;
    check(!TraversalClient.active()&&TraversalClient.chart()==0,"dimension transition clears client presentation");
    if(view.leases()!=0)return;check(!TraversalServer.busy(),"dimension transition clears pending server transaction");finish(mc);return;
   }
  }catch(Throwable error){done=true;key(mc,false);com.mojang.logging.LogUtils.getLogger().error("TRAVERSAL_CLIENT_FAILED",error);mc.stop();}
 }
 private static void checkRuntime(Minecraft mc){if(mc.level!=world||mc.player!=player)throw new IllegalStateException("client level/player recreated during crossing");if(view!=null&&(view.x()< -12288||view.x()>=12288))throw new IllegalStateException("server escaped canonical space");}
 private static void beginInteractions(Minecraft mc){
  key(mc,false);var server=mc.getSingleplayerServer();var id=mc.player.getUUID();int x=(int)Math.floor(view.x())+2,y=-60,z=200;block=new BlockPos(x+(int)(TraversalClient.chart()*24576),y,z);
  task(mc,()->{var p=server.getPlayerList().getPlayer(id);p.getInventory().setItem(0,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE,64));p.containerMenu.broadcastChanges();server.overworld().setBlock(new BlockPos(x,y-1,z),Blocks.STONE.defaultBlockState(),3);});stage=10;
 }
 private static void interactions(Minecraft mc){
  var server=mc.getSingleplayerServer();
  if(stage==10){
   if(!taskDone||!mc.player.getMainHandItem().is(net.minecraft.world.item.Items.STONE))return;
   var ground=block.below();mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(ground).add(0,.5,0),Direction.UP,ground,false));stage=11;serverBlock=-1;return;
  }
  if(stage==11){
   task(mc,()->{serverBlock=server.overworld().getBlockState(new BlockPos(TraversalMath.canonicalBlock(block.getX()),block.getY(),block.getZ())).is(Blocks.STONE)?1:0;});stage=12;return;
  }
  if(stage==12){
   if(!taskDone)return;if(serverBlock!=1){stage=11;return;}check(mc.level.getBlockState(block).is(Blocks.STONE),"post-cross placement updates native client and canonical server");mc.gameMode.startDestroyBlock(block,Direction.UP);serverBlock=-1;stage=13;return;
  }
  if(stage==13){task(mc,()->serverBlock=server.overworld().getBlockState(new BlockPos(TraversalMath.canonicalBlock(block.getX()),block.getY(),block.getZ())).isAir()?1:0);stage=14;return;}
  if(stage==14){if(!taskDone)return;if(serverBlock!=1){stage=13;return;}check(mc.level.getBlockState(block).isAir(),"post-cross breaking updates canonical server and native client");task(mc,()->{var at=new BlockPos(TraversalMath.canonicalBlock(block.getX()),block.getY(),block.getZ());server.overworld().setBlock(at,Blocks.STONE.defaultBlockState(),3);server.overworld().setBlock(at.above(),Blocks.STONE.defaultBlockState(),3);});stage=15;}
  if(stage==15){if(!taskDone||!mc.level.getBlockState(block).is(Blocks.STONE)||!mc.level.getBlockState(block.above()).is(Blocks.STONE))return;blockedAt=view.time();key(mc,true);stage=16;return;}
  if(stage==16){
   if(view.time()-blockedAt<30)return;key(mc,false);
   check(mc.player.getX()<=block.getX()-.27&&view.x()<=TraversalMath.canonicalBlock(block.getX())-.27,"client and canonical server collide with arrival wall");
   task(mc,()->{var pos=new BlockPos(TraversalMath.canonicalBlock(block.getX()),block.getY(),block.getZ());server.overworld().setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);server.overworld().setBlock(pos,Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE,net.minecraft.world.level.block.state.properties.AttachFace.FLOOR),3);var player=server.getPlayerList().getPlayer(mc.player.getUUID());player.getInventory().setItem(0,net.minecraft.world.item.ItemStack.EMPTY);player.containerMenu.broadcastChanges();});stage=17;return;
  }
  if(stage==17){if(!taskDone||!mc.player.getMainHandItem().isEmpty()||!mc.level.getBlockState(block).is(Blocks.LEVER))return;mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(block),Direction.UP,block,false));serverBlock=-1;stage=18;return;}
  if(stage==18){
   if(!taskDone)return;
   if(serverBlock<0){task(mc,()->serverBlock=server.overworld().getBlockState(new BlockPos(TraversalMath.canonicalBlock(block.getX()),block.getY(),block.getZ())).getValue(LeverBlock.POWERED)?1:0);return;}
   if(serverBlock==0){serverBlock=-1;return;}
   if(!mc.level.getBlockState(block).getValue(LeverBlock.POWERED))return;check(true,"post-cross lever interaction and section block updates work");trial++;next(mc);
  }

 }
 private static void beginTimeout(Minecraft mc){expectedChart=1;placement(mc,12287.4,-48,100,-90,true);stage=20;}
 private static void beginMissing(Minecraft mc){placement(mc,12287.4,80,512,-90,true);stage=30;}
 private static void finish(Minecraft mc)throws Exception{
  check(trials.size()==6,"six bidirectional water-flight and land-walk crossings");check(missingHeld,"missing destination rejection executed");
  var result=new LinkedHashMap<String,Object>();result.put("checks",checks);result.put("count",checks.size());result.put("trials",trials);result.put("timeout_rollback",true);result.put("missing_destination_hold",missingHeld);result.put("death_respawn_cleanup",deathCleaned);result.put("native_input_and_packets",true);result.put("canonical_player_storage",true);result.put("loading_screen_during_crossings",false);result.put("world_and_player_recreated_on_crossing",false);result.put("manual_visual_acceptance",false);result.put("client",TraversalClient.observations());result.put("server",view);result.put("elapsed_ms",(System.nanoTime()-began)/1000000);
  Files.writeString(Path.of("TRAVERSAL_CLIENT_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));com.mojang.logging.LogUtils.getLogger().info("TRAVERSAL_CLIENT_OK {}",new com.google.gson.Gson().toJson(result));done=true;mc.stop();
 }
 private TraversalClientSmoke(){}
}
