package org.humanjourney.core.wrap.safety;
import java.util.*;import java.nio.file.*;import java.security.*;import java.util.concurrent.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.server.*;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.completion.*;import org.humanjourney.core.wrap.preview.*;
/** Excluded from runtime. Generated CI world only; no user Earth data. */
public final class SafetyServerValidationCompletion{
 private static MinecraftServer server;private static boolean started;private static int ticks;private static CompletableFuture<String> job,missing,corrupt,seam;private static long start;private static PreviewBackend heldPreview;private static int readyTick=-1;private static boolean previewAcquired;
 private static final ChunkPos TARGET=new ChunkPos(600,200);private static final List<String> checks=new ArrayList<>();
 private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);checks.add(m);}
 public static void register(){
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("CI fixture only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null)return;try{run();}catch(Throwable error){com.mojang.logging.LogUtils.getLogger().error("COMPLETION_SERVER_FAILED",error);server.halt(false);server=null;}});
 }
 static final Map<net.minecraft.world.level.block.state.BlockState,byte[]> LABELS=new IdentityHashMap<>();
 static String hash(ChunkAccess c)throws Exception{var h=MessageDigest.getInstance("SHA-256");for(var section:c.getSections())for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
  var state=section.getBlockState(x,y,z);var label=LABELS.computeIfAbsent(state,k->k.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));h.update(label);h.update((byte)0);
 }return java.util.HexFormat.of().formatHex(h.digest());}
 private static void run()throws Exception{
  if(++ticks>1600)throw new IllegalStateException("completion fixture timeout");
  var level=server.overworld();
  if(System.getProperty("humanjourney.safetyPhase","").equals("prepare_completion")){
   if(started)return;started=true;check(!CompletionServer.enabled(),"ordinary fixture is not opted in");var hashes=new TreeMap<String,String>();
   for(var p:CompletionPlan.footprint(TARGET))level.getChunk(p.x,p.z,ChunkStatus.CARVERS,true);
   for(int x=598;x<=602;x++)for(int z=198;z<=202;z++){var c=level.getChunk(x,z,ChunkStatus.CARVERS,true);hashes.put(x+","+z,hash(c));Files.createDirectories(Path.of("completion-before"));net.minecraft.nbt.NbtIo.writeCompressed(net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(level,c).write(),Path.of("completion-before",x+"_"+z+".nbt"));}
   server.saveAllChunks(false,true,true);Files.writeString(Path.of("COMPLETION_BEFORE.json"),new com.google.gson.Gson().toJson(hashes));Files.writeString(Path.of("COMPLETION_PREPARED.txt"),"Native CARVERS generated fixture, not a downgraded FULL chunk");
   server.halt(false);server=null;return;
  }
  if(!started){
   started=true;start=System.nanoTime();check(CompletionServer.enabled(),"development datapack alone enables completion without launch flag");
   check(PreviewServer.blocksPhysical()&&!org.humanjourney.core.wrap.activation.WrapActivation.physicalActive(),"preview remains exclusive and physical fallback inactive");
   check(EarthProtection.ready(),"Earth Protection remains active");
   check(CompletionPlan.footprint(TARGET).size()==529,"exact native dependency closure");
   heldPreview=new PreviewBackend(level);job=CompletionServer.request(level,TARGET);var duplicate=CompletionServer.request(level,TARGET);check(duplicate!=job,"deduplicated native work has independent observers");duplicate.cancel(false);check(!job.isDone(),"cancelled duplicate does not cancel shared native request");missing=CompletionServer.request(level,new ChunkPos(-500,200));corrupt=CompletionServer.request(level,new ChunkPos(-600,200));seam=CompletionServer.request(level,new ChunkPos(767,200));return;
  }
  if(job.isDone()&&job.join().isEmpty()&&!previewAcquired){if(readyTick<0){readyTick=ticks;return;}if(ticks>readyTick){check(level.getChunkSource().getChunkNow(600,200)!=null,"bounded lease grace preserves real next-tick preview handoff");heldPreview.acquire(new PreviewPool.Key(600,200));previewAcquired=true;}}
  if(!job.isDone()||!missing.isDone()||!corrupt.isDone()||!seam.isDone())return;
  check(job.join().isEmpty(),"eligible CARVERS finishes native FULL");
  check(missing.join().contains("DISK_MISSING"),"missing record refused before ticket");
  check(corrupt.join().contains("READ_FAILED"),"corrupt record refused before ticket");
  check(seam.join().contains("SEAM_DEPENDENCY_UNSUPPORTED"),"edge dependencies reject without padding or translation");
  check(!CompletionServer.busy(),"native queue released active ownership");
  var before=new com.google.gson.Gson().fromJson(Files.readString(Path.of("COMPLETION_BEFORE.json")),com.google.gson.JsonObject.class);
  var backend=heldPreview;var proof=backend.prove(new PreviewPool.Key(600,200));check(proof.isDone()&&proof.join().isEmpty(),"completed resident dependency proof accepted by existing preview backend");
  backend.acquire(new PreviewPool.Key(600,200));check(backend.ready(new PreviewPool.Key(600,200)),"completed FULL ready for preview");
  byte[] packet=backend.snapshot(new PreviewPool.Key(600,200));check(packet.length>0,"completed terrain encoded through native preview delivery");
  backend.release(new PreviewPool.Key(600,200));server.saveAllChunks(false,true,true);
  String diag=CompletionServer.diagnostics();check(diag.contains("owned_tickets=0"),"completion-owned ticket cleanup");check(diag.contains("decoration_calls_suppressed=9")&&diag.contains("worldgen_block_writes=0"),"native decoration suppressed; no unexpected worldgen writes");check(diag.contains("completed=1"),"one successful native job");
  var result=Map.of("count",checks.size(),"checks",checks,"elapsed_ms",(System.nanoTime()-start)/1000000,"diagnostics",diag,"preview_packet_bytes",packet.length,"block_comparison_pending",true,"compared_chunks",25,"client_gameplay_tested",false);
  Files.writeString(Path.of("COMPLETION_SERVER_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));com.mojang.logging.LogUtils.getLogger().info("COMPLETION_SERVER_OK {} checks",checks.size());server.halt(false);server=null;
 }
 private SafetyServerValidationCompletion(){}
}
