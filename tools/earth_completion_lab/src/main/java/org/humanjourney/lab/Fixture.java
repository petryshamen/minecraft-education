package org.humanjourney.lab;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.nio.file.*;
/** CI-generated synthetic terrain ONLY. Never reads an imported world. */
public final class Fixture {
 private static MinecraftServer server;private static boolean done;
 public static void register(){
  if(!Boolean.getBoolean("hj.fixture"))return;
  if(Boolean.getBoolean("hj.lab"))throw new IllegalStateException("Fixture generation and existing-only lab are exclusive");
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("earth-completion-lab","fixture-run")))throw new IllegalStateException("Synthetic fixture path only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{
   if(server==null||done)return;done=true;
   try{
    // Flat native fixture with features enabled. Halo is generated TO CARVERS, not downgraded from FULL.
    for(int x=289;x<=311;x++)for(int z=189;z<=211;z++)server.overworld().getChunk(x,z,ChunkStatus.CARVERS,true);
    server.saveAllChunks(false,true,true);
    Files.writeString(Path.of("FIXTURE_PREPARED.txt"),"Native synthetic CARVERS fixture; seed 1; no Earth data");
   }catch(Exception ex){throw new IllegalStateException(ex);}
   finally{server.halt(false);server=null;}
  });
 }
}
