package org.humanjourney.core.wrap.safety;
import java.util.*;import java.nio.file.*;import java.util.concurrent.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.server.*;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.activation.*;
/** DEV ONLY. Fresh disposable CI world; no player/client gameplay test. */
public final class SafetyServerValidationActivation {
 private static MinecraftServer server;private static int ticks,phase;private static CompletableFuture<Void> reload;private static final List<String> checks=new ArrayList<>();
 private static void check(boolean value,String reason){if(!value)throw new IllegalStateException(reason+" | "+WrapActivation.status());checks.add(reason);}
 public static void register(){
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("isolated fixture only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null)return;try{run();}catch(Throwable t){com.mojang.logging.LogUtils.getLogger().error("WRAP_ACTIVATION_FAILED",t);try{Files.writeString(Path.of("ACTIVATION_FAILED.txt"),t.toString());}catch(Exception ignored){}server.halt(false);server=null;}});
 }
 private static void run()throws Exception{
  if(++ticks>600)throw new IllegalStateException("activation timeout");
  String mode=System.getProperty("humanjourney.safetyPhase");
  if(mode.equals("prepare_activation")){
   if(phase==0){
    check(!EarthProtection.ready(),"ordinary world remains unprotected despite old TOML");
    check(WrapActivation.status().contains("mode=OFF"),"no manifest defaults OFF");
    for(int x:TerrainIdentity.XS)for(int z:TerrainIdentity.ZS)server.overworld().getChunk(x,z);
    phase=1;return;
   }
   if(ticks<20)return;server.saveAllChunks(false,true,true);Files.writeString(Path.of("ACTIVATION_PREPARED.txt"),"synthetic fixture");server.halt(false);server=null;return;
  }
  if(mode.equals("removed_activation")){
   check(!EarthProtection.ready(),"restart with absent manifest releases session latch");
   check(WrapActivation.status().contains("mode=OFF"),"restart without manifest is OFF");
   done("WRAP_ACTIVATION_RESTART_OK.json");return;
  }
  if(phase==0){
   check(EarthProtection.ready(),"verified real datapack activates native protection before level loading");
   check(WrapActivation.physicalActive(),"verified real datapack selects physical handler");
   check(WrapActivation.status().contains("identity_valid=true"),"real local terrain pins validated");
   check(!org.humanjourney.core.wrap.virtual.SeamlessPorts.ready(),"unfinished seamless mode unavailable");
   Path manifest=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("datapacks/wrap-activation/data/human_journey/core/world_wrap.json");
   Files.delete(manifest);reload=server.reloadResources(server.getPackRepository().getSelectedIds());phase=1;return;
  }
  if(phase==1&&reload.isDone()){
   reload.join();if(WrapActivation.physicalActive())return;
   check(EarthProtection.ready(),"real reload removal retains protection until restart");
   check(!SafetyRuntime.busy(),"reload leaves no transfer/ticket ownership");
   check(WrapActivation.status().contains("mode=OFF"),"real reload removal disables physical crossings");
   check(ExistingDestination.ticketCount()==0,"no leaked destination tickets");
   done("WRAP_ACTIVATION_OK.json");
  }
 }
 private static void done(String file)throws Exception{
  Files.writeString(Path.of(file),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(Map.of("checks",checks,"count",checks.size(),"status",WrapActivation.status(),"gameplay_tested",false)));
  com.mojang.logging.LogUtils.getLogger().info("WRAP_ACTIVATION_OK {} checks",checks.size());server.halt(false);server=null;
 }
 private SafetyServerValidationActivation(){}
}
