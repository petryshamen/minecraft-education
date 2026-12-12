package org.humanjourney.core.wrap.safety;
import java.util.*;import java.nio.file.*;import java.util.concurrent.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.chunk.status.*;
import net.minecraftforge.event.server.*;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.completion.*;import org.humanjourney.core.wrap.preview.*;
/** Native generated fixtures only. Excluded from the runtime JAR. */
public final class SafetyServerValidationSeamCompletion{
 private static MinecraftServer server;private static boolean started;private static int ticks;private static long began;
 private static final List<String> checks=new ArrayList<>();
 private static final ChunkPos WEST=new ChunkPos(-768,100),EAST=new ChunkPos(767,-100);
 private static CompletableFuture<String> west,east,missing,corrupt;private static PreviewBackend backend;private static final Set<PreviewPool.Key> held=new HashSet<>();
 private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);checks.add(m);}
 public static void register(){
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("generated CI fixture only");
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null)return;try{run();}catch(Throwable error){com.mojang.logging.LogUtils.getLogger().error("SEAM_COMPLETION_FAILED",error);server.halt(false);server=null;}});
 }
 private static void run()throws Exception{
  if(++ticks>2800)throw new IllegalStateException("seam fixture timeout "+CompletionServer.diagnostics());
  var level=server.overworld();
  if(System.getProperty("humanjourney.safetyPhase","").equals("prepare_seam")){
   if(started)return;started=true;check(!CompletionServer.enabled(),"ordinary world experiment remains disabled");
   var target=new ChunkPos(600,200);for(var p:CompletionPlan.footprint(target))level.getChunk(p.x,p.z,ChunkStatus.CARVERS,true);
   // Native fixture marker: retained through completion and the preview packet.
   level.getChunk(600,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9608,5,3208),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),0);
   level.getChunk(599,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9592,64,3208),net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState(),0);
   level.getChunk(601,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9624,64,3208),net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState(),0);
   server.saveAllChunks(false,true,true);Files.writeString(Path.of("SEAM_COMPLETION_PREPARED.txt"),"Native CARVERS source fixture; no FULL downgrade");server.halt(false);server=null;return;
  }
  if(!started){
   started=true;began=System.nanoTime();check(CompletionServer.enabled(),"explicit test datapack activates native completion: "+CompletionServer.diagnostics()+" | "+PreviewServer.diagnostics());
   check(EarthProtection.ready(),"Earth Protection stays active");check(PreviewServer.blocksPhysical()&&!org.humanjourney.core.wrap.activation.WrapActivation.physicalActive(),"preview and physical transfer stay exclusive");
   check(CompletionPlan.footprint(WEST).size()==529&&CompletionPlan.footprint(EAST).size()==529,"both complete canonical footprints are 529");
   backend=new PreviewBackend(level);
   // Exercise the real automatic preview -> completion -> fresh proof path.
   west=backend.prove(new PreviewPool.Key(WEST.x,WEST.z));east=backend.prove(new PreviewPool.Key(EAST.x,EAST.z));
   missing=CompletionServer.request(level,new ChunkPos(-768,200));corrupt=CompletionServer.request(level,new ChunkPos(767,-200));return;
  }
  for(var p:List.of(WEST,EAST)){
   var result=p.equals(WEST)?west:east;
   if(result.isDone()&&result.join().isEmpty()&&held.add(new PreviewPool.Key(p.x,p.z)))backend.acquire(new PreviewPool.Key(p.x,p.z));
  }
  if(!west.isDone()||!east.isDone()||!missing.isDone()||!corrupt.isDone()||CompletionServer.busy())return;
  check(west.join().isEmpty(),"western edge native completion and preview fresh proof: "+west.join());
  check(east.join().isEmpty(),"eastern edge native completion and preview fresh proof: "+east.join());
  check(missing.join().contains("DISK_MISSING"),"missing wrapped dependency refused before native work: "+missing.join());
  check(corrupt.join().contains("READ_FAILED"),"corrupt wrapped dependency refused before native work: "+corrupt.join());
  var sizes=new LinkedHashMap<String,Integer>();
  for(var p:List.of(WEST,EAST)){
   var key=new PreviewPool.Key(p.x,p.z);check(backend.ready(key),"native FULL and light ready at "+p);
   var c=level.getChunkSource().getChunkNow(p.x,p.z);check(c!=null&&c.getPos().equals(p),"canonical runtime identity preserved at "+p);
   check(c.getBlockState(new net.minecraft.core.BlockPos(p.x*16+8,5,p.z*16+8)).is(net.minecraft.world.level.block.Blocks.WATER),"water marker retained at "+p);
   long generationBefore=ExtentDiagnostics.generationSteps();var fullProof=backend.prove(key);check(fullProof.isDone()&&fullProof.join().isEmpty()&&ExtentDiagnostics.generationSteps()==generationBefore,"already FULL preview does not repeat completion at "+p);
   int neighbourX=p.equals(WEST)?767:-768;var neighbour=((EarthAccess)level.getChunkSource().chunkMap).hjCompletion$present(new ChunkPos(neighbourX,p.z),ChunkStatus.FEATURES);
   check(neighbour!=null&&neighbour.getPos().equals(new ChunkPos(neighbourX,p.z)),"wrapped neighbour canonical identity is retained at "+p);
   check(neighbour.getBlockState(new net.minecraft.core.BlockPos(neighbourX*16+8,64,p.z*16+8)).is(p.equals(WEST)?net.minecraft.world.level.block.Blocks.GOLD_BLOCK:net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK),"correct opposite-edge dependency payload at "+p);
   byte[] bytes=backend.snapshot(key);check(bytes.length>0,"native chunk/light packet encoded for alias "+p);sizes.put(p.toString(),bytes.length);backend.release(key);
  }
  var diag=CompletionServer.diagnostics();check(diag.contains("owned_tickets=0"),"all completion leases released");check(diag.contains("completed=2"),"exactly two successful seam jobs");
  check(diag.contains("observed_block_state_changes=0")&&diag.contains("worldgen_block_writes=0"),"no observed native block mutations");
  check(java.util.regex.Pattern.compile("seam_context_checks=([1-9][0-9]*)").matcher(diag).find(),"native WorldGenRegion resolves opposite canonical neighbours");
  var counters=ExtentDiagnostics.summary();check(counters.contains("padding_loads=0"),"completion created no external padding chunks");
  server.saveAllChunks(false,true,true);
  var result=new LinkedHashMap<String,Object>();result.put("checks",checks);result.put("count",checks.size());result.put("diagnostics",diag);result.put("extent",counters);result.put("elapsed_ms",(System.nanoTime()-began)/1000000);result.put("packets",sizes);result.put("client_gameplay_tested",false);result.put("semantics_pending",true);
  Files.writeString(Path.of("SEAM_COMPLETION_SERVER_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
  com.mojang.logging.LogUtils.getLogger().info("SEAM_COMPLETION_SERVER_OK {}",checks.size());server.halt(false);server=null;
 }
 private SafetyServerValidationSeamCompletion(){}
}
