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
 private static CompletableFuture<String> west,east,missing,corrupt,failed,concurrentJob;private static boolean failureStarted,concurrentTest;private static int blockedEvents;private static PreviewPool progressive;private static Set<PreviewPool.Key> progressiveKeys;private static boolean progressiveDone;private static PreviewBackend backend;private static final Set<PreviewPool.Key> held=new HashSet<>();
 private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);checks.add(m);}
 public static void register(){
  if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","safety-server")))throw new IllegalStateException("generated CI fixture only");
  net.minecraftforge.event.level.ChunkEvent.Load.BUS.addListener(e->{
   var pos=e.getChunk().getPos();if(!(e.getChunk() instanceof LevelChunk chunk)||!(pos.equals(new ChunkPos(-768,240))||pos.equals(new ChunkPos(767,-240))))return;
   blockedEvents++;var p=new net.minecraft.core.BlockPos(pos.x*16+8,5,pos.z*16+8);
   check(CompletionServer.nativeToken()!=null,"FULL load callback carries native ownership at "+pos);
   chunk.setBlockState(p,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),512);
   check(chunk.getBlockState(p).is(net.minecraft.world.level.block.Blocks.WATER),"unsafe FULL callback refused before storage mutation at "+pos);
  });
  ServerStartedEvent.BUS.addListener(e->server=e.getServer());
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{if(server==null)return;try{run();}catch(Throwable error){com.mojang.logging.LogUtils.getLogger().error("SEAM_COMPLETION_FAILED",error);server.halt(false);server=null;}});
 }
 private static void run()throws Exception{
  if(++ticks>2800)throw new IllegalStateException("seam fixture timeout "+CompletionServer.diagnostics());
  var level=server.overworld();
  if(System.getProperty("humanjourney.safetyPhase","").equals("prepare_seam")){
   if(started)return;started=true;check(!CompletionServer.enabled(),"ordinary world experiment remains disabled");
   var target=new ChunkPos(600,200);for(int x=589;x<=611;x++)for(int z=185;z<=215;z++)level.getChunk(x,z,ChunkStatus.CARVERS,true);
   // Native fixture marker: retained through completion and the preview packet.
   level.getChunk(600,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9608,5,3208),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),0);
   level.getChunk(599,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9592,64,3208),net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState(),0);
   level.getChunk(601,200,ChunkStatus.CARVERS,true).setBlockState(new net.minecraft.core.BlockPos(9624,64,3208),net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState(),0);
   var source=level.getChunk(600,200,ChunkStatus.CARVERS,true);
   source.setBlockState(new net.minecraft.core.BlockPos(9609,4,3208),net.minecraft.world.level.block.Blocks.KELP_PLANT.defaultBlockState(),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9610,5,3208),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9609,5,3207),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9609,5,3209),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9609,5,3208),net.minecraft.world.level.block.Blocks.KELP.defaultBlockState().setValue(net.minecraft.world.level.block.KelpBlock.AGE,19),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9609,6,3208),net.minecraft.world.level.block.Blocks.KELP.defaultBlockState(),0);
   source.setBlockState(new net.minecraft.core.BlockPos(9612,5,3212),net.minecraft.world.level.block.Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,1),0);
   source.markPosForPostprocessing(new net.minecraft.core.BlockPos(9609,5,3208));
   server.saveAllChunks(false,true,true);Files.writeString(Path.of("SEAM_COMPLETION_PREPARED.txt"),"Native CARVERS source fixture; no FULL downgrade");server.halt(false);server=null;return;
  }
  boolean eastFailure=System.getProperty("humanjourney.safetyPhase","").equals("verify_seam_failure_east");
  if(eastFailure){
   if(!started){started=true;began=System.nanoTime();failed=CompletionServer.request(level,new ChunkPos(767,-240));return;}
   finishFailure(level,true);return;
  }
  if(failureStarted){finishFailure(level,false);return;}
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
  if(!concurrentTest&&concurrentJob!=null&&CompletionServer.busy()){
   var c=level.getChunkSource().getChunkNow(WEST.x,WEST.z);
   if(c!=null){
    concurrentTest=true;var plant=new net.minecraft.core.BlockPos(WEST.x*16+9,5,WEST.z*16+8);
    var original=c.getBlockState(plant);
    c.postProcessGeneration(level);
    check(c.getBlockState(plant).is(net.minecraft.world.level.block.Blocks.KELP_PLANT),"native ticking post-processing reproduces kelp to kelp_plant");
    c.setBlockState(plant,original,512);
    var raw=new net.minecraft.core.BlockPos((WEST.x+1536)*16+8,5,WEST.z*16+8);var canonical=new net.minecraft.core.BlockPos(WEST.x*16+8,5,WEST.z*16+8);
    c.setBlockState(raw,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),512);
    check(c.getBlockState(canonical).isAir(),"presentation-coordinate diagnostic reproduces canonical storage change");
    c.setBlockState(canonical,net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),512);
    check(CompletionServer.nativeToken()==null,"concurrent runtime writes do not acquire generation ownership");
   }
  }
  if(!west.isDone()||!east.isDone()||!missing.isDone()||!corrupt.isDone()||CompletionServer.busy())return;
  if(!progressiveDone){
   if(progressive==null){
    progressive=new PreviewPool(new PreviewBackend(level));var westKeys=new HashSet<PreviewPool.Key>();var eastKeys=new HashSet<PreviewPool.Key>();
    for(int dz=-4;dz<=4;dz++){if(dz==0)continue;westKeys.add(new PreviewPool.Key(-768,100+dz));eastKeys.add(new PreviewPool.Key(767,-100+dz));}
    progressiveKeys=new HashSet<>(westKeys);progressiveKeys.addAll(eastKeys);progressive.reconcile(List.of(westKeys,eastKeys),ticks);
   }
   progressive.tick(ticks);
   if(!progressiveKeys.stream().allMatch(k->progressive.get(k).ready()))return;
   check(progressive.blockedCount()==0,"adjacent two-owner requests survive queue pressure without permanent rejection");
   check(progressive.size()==16,"sixteen adjacent chunks plus the two existing roots remain bounded");
   check(java.util.regex.Pattern.compile("hits=([1-9][0-9]*)").matcher(CompletionProofs.diagnostics()).find(),"overlapping native footprints reuse validated proof summaries");
   progressive.close();check(progressive.tickets()==0&&progressive.bytes()==0,"progressive retreat/disconnect releases all leases and images");
   progressiveDone=true;
  }
  if(concurrentJob==null){concurrentJob=CompletionServer.request(level,WEST);return;}
  if(!concurrentJob.isDone()||CompletionServer.busy())return;
  check(concurrentJob.join().isEmpty(),"ordinary post-processing does not fail a preparation in the same footprint");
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
   // Dependency holders may legitimately unload after owned leases are released.
   // Native WorldGenRegion identity/payload checks run during FEATURES; the offline
   // comparison verifies every canonical dependency record after the final save.
   byte[] bytes=backend.snapshot(key);check(bytes.length>0,"native chunk/light packet encoded for alias "+p);sizes.put(p.toString(),bytes.length);backend.release(key);
  }
  var diag=CompletionServer.diagnostics();check(diag.contains("owned_tickets=0"),"all completion leases released");check(!diag.contains("completed=0"),"progressive seam completions and concurrent-runtime regression succeeded");
  check(diag.contains("observed_block_state_changes=0")&&diag.contains("worldgen_block_writes=0"),"no observed native block mutations");
  check(java.util.regex.Pattern.compile("seam_context_checks=([1-9][0-9]*)").matcher(diag).find(),"native WorldGenRegion resolves opposite canonical neighbours");
  var counters=ExtentDiagnostics.summary();check(CompletionProofs.diagnostics().contains("outside_generation_steps=0"),"protected padding never runs outside terrain-generation stages");
  check(concurrentTest,"concurrent post-processing test ran during another preparation");
  check(java.util.regex.Pattern.compile("postprocess_changes=([1-9][0-9]*)").matcher(diag).find(),"actual post-processing changes remain diagnosed");
  var c=level.getChunkSource().getChunkNow(WEST.x,WEST.z);
  // Record successful checks before deliberately injecting the native failure.
  server.saveAllChunks(false,true,true);
  var result=new LinkedHashMap<String,Object>();result.put("checks",checks);result.put("count",checks.size());result.put("diagnostics",diag);result.put("extent",counters);result.put("elapsed_ms",(System.nanoTime()-began)/1000000);result.put("packets",sizes);result.put("client_gameplay_tested",false);result.put("semantics_pending",true);result.put("phase_timings",org.humanjourney.core.wrap.preview.PreviewMetrics.snapshot());result.put("server_mspt",server.getAverageTickTimeNanos()/1000000.0);result.put("heap_used",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
  Files.writeString(Path.of("SEAM_COMPLETION_SERVER_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
  failureStarted=true;failed=CompletionServer.request(level,new ChunkPos(-768,240));
 }
 private static void finishFailure(net.minecraft.server.level.ServerLevel level,boolean east)throws Exception{
  if(!failed.isDone()||CompletionServer.busy())return;
  var target=east?new ChunkPos(767,-240):new ChunkPos(-768,240);
  check(failed.join().contains("NATIVE_WRITE_REFUSED"),"unexpected native mutation rejects the attempt: "+failed.join());
  check(blockedEvents==1,"exactly one native failure injection");
  check(!CompletionServer.enabled(),"unsafe native failure halts automatic completion");
  check(CompletionServer.request(level,target).join().contains("UNSAFE_HALTED"),"automatic and manual retries remain latched");
  check(CompletionServer.previewFailure(target).contains("UNSAFE_TARGET"),"failed native target cannot pass preview as already FULL");
  var diag=CompletionServer.diagnostics();
  check(diag.contains("owned_tickets=0")&&diag.contains("native_writes_blocked=1"),"failed native work releases leases and counts refused write");
  check(diag.contains("observed_block_state_changes=0"),"blocked native write changes no block state");
  server.saveAllChunks(false,true,true);
  var result=new LinkedHashMap<String,Object>();result.put("checks",checks);result.put("count",checks.size());result.put("diagnostics",diag);result.put("target",target.toString());result.put("client_gameplay_tested",false);
  Files.writeString(Path.of(east?"SEAM_MUTATION_EAST_OK.json":"SEAM_MUTATION_WEST_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
  com.mojang.logging.LogUtils.getLogger().info("SEAM_MUTATION_OK {} checks={}",target,checks.size());server.halt(false);server=null;
 }
 private SafetyServerValidationSeamCompletion(){}
}
