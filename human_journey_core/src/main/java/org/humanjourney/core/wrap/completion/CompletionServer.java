package org.humanjourney.core.wrap.completion;
import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.server.level.*;import net.minecraft.world.level.*;import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.chunk.status.*;import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;import net.minecraft.server.packs.resources.*;
import org.humanjourney.core.wrap.safety.*;import org.humanjourney.core.wrap.preview.PreviewServer;import org.humanjourney.core.wrap.activation.*;
/** One global existing-only native operation. Server tick never joins native generation. */
public final class CompletionServer{
 private static final ResourceLocation ID=ResourceLocation.parse("human_journey:core/wrap_completion.json");
 private static final net.minecraftforge.registries.DeferredRegister<TicketType> TYPES=net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TICKET_TYPE,"human_journey_core");
 private static final net.minecraftforge.registries.RegistryObject<TicketType> TYPE=TYPES.register("experimental_completion",()->new TicketType(0,false,TicketType.TicketUse.LOADING));
 private static MinecraftServer server;private static CompletionPolicy policy=CompletionPolicy.off(),pending;private static long tick;
 private static final LinkedHashMap<ChunkPos,Job> queued=new LinkedHashMap<>();private static volatile Job active;private static final Set<Job> RETIRING=ConcurrentHashMap.newKeySet();private static String last="OFF";private static long completed,rejected,suppressedTotal,writesTotal,changesTotal,seamChecksTotal;private static boolean halted;private static boolean unsafeLatched;private static final Set<Long> unsafeTargets=ConcurrentHashMap.newKeySet();private static long blockedTotal,concurrentTotal,postTotal;private static String mutationEvent="none";private static final LinkedHashMap<ChunkPos,Long> approachAttempts=new LinkedHashMap<>();
 private static String lastTarget="none",lastFailure="";private static long lastEstimate,lastChanges;private static Map<String,Integer> lastStages=Map.of();
 private static long attemptSequence;private static CompletionAttempt lastAttempt=CompletionAttempt.empty();
 private static final LinkedHashMap<Long,CompletionAttempt> attemptHistory=new LinkedHashMap<>();private static final LinkedHashMap<Long,String> mutationHistory=new LinkedHashMap<>();
 private static final ThreadLocal<Job> OWNED=new ThreadLocal<>();
 private static final ThreadLocal<Job> DECORATION=new ThreadLocal<>();
 private static final class Job{
  final long id=++attemptSequence;final long inputLimit=CompletionPolicy.MAX_INPUT,estimateLimit=CompletionPolicy.MAX_ESTIMATE;volatile int records;volatile boolean proofPassed,cancelled;String phase="QUEUED",failure="";
  final Set<ChunkPos> ownedTickets=new LinkedHashSet<>();final ServerLevel level;final ChunkPos target;final List<ChunkPos> footprint;final Set<Long> approved;final List<CompletableFuture<String>> listeners=new ArrayList<>();
  final AtomicInteger blocked=new AtomicInteger(),concurrent=new AtomicInteger(),post=new AtomicInteger();volatile boolean unsafe;String mutation="none";
  final AtomicInteger seamChecks=new AtomicInteger(),decorations=new AtomicInteger(),writes=new AtomicInteger(),changes=new AtomicInteger();final Map<String,Integer> stages=new ConcurrentHashMap<>();
  CompletableFuture<ChunkResult<LevelChunk>> promotion;ChunkHolder promotionHolder;boolean promoting,nativeScheduled;final Map<ChunkHolder,CompletableFuture<ChunkResult<LevelChunk>>> dependencyPromotions=new LinkedHashMap<>();
  CompletableFuture<String> proof;CompletableFuture<ChunkResult<ChunkAccess>> nativeFuture;final long queuedAt=System.nanoTime();long nativeAt;long began=System.nanoTime(),ticketAt;volatile long input,estimate;boolean ticket,stalled,done;long releaseAt;String result="";volatile boolean nativeStarted;volatile String violation="";
  Job(ServerLevel l,ChunkPos p){level=l;target=p;footprint=CompletionPlan.footprint(p);approved=footprint.stream().map(ChunkPos::toLong).collect(java.util.stream.Collectors.toUnmodifiableSet());}
 }
 public static void register(net.minecraftforge.eventbus.api.bus.BusGroup group){TYPES.register(group);}
 private static CompletionPolicy read(ResourceManager manager){
  try{var r=manager.getResource(ID);if(r.isEmpty())return CompletionPolicy.off();try(var reader=r.get().openAsReader()){char[] b=new char[4097];int n=0,k;while(n<b.length&&(k=reader.read(b,n,b.length-n))>0)n+=k;if(n>4096)throw new IllegalArgumentException("completion policy cap");return CompletionPolicy.parse(StrictJson.parse(new String(b,0,n)));}}
  catch(Exception e){return new CompletionPolicy(false,"COMPLETION_POLICY_REJECTED: "+e.getMessage());}
 }
 public static final class Reload implements PreparableReloadListener{
  public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager manager,Executor background,Executor game){MinecraftServer owner=server;return CompletableFuture.supplyAsync(()->read(manager),background).thenCompose(barrier::wait).thenAcceptAsync(p->{if(server==owner&&owner!=null)pending=p;},game);}
 }
 public static void start(MinecraftServer s){close();server=s;policy=read(s.getResourceManager());last=policy.enabled()?"WAITING_FOR_PREVIEW":"OFF";}
 private static boolean hooksReady(){return CompletionHooks.Storage.class.isAssignableFrom(net.minecraft.world.level.chunk.storage.ChunkStorage.class)&&CompletionHooks.Full.class.isAssignableFrom(ChunkStatusTasks.class)&&CompletionSource.class.isAssignableFrom(ServerChunkCache.class)&&CompletionHooks.Step.class.isAssignableFrom(ChunkStep.class)&&CompletionHooks.Decoration.class.isAssignableFrom(ChunkGenerator.class)&&CompletionHooks.Region.class.isAssignableFrom(WorldGenRegion.class)&&CompletionHooks.Cache.class.isAssignableFrom(net.minecraft.util.StaticCache2D.class)&&CompletionHooks.Task.class.isAssignableFrom(ChunkGenerationTask.class)&&CompletionHooks.Holder.class.isAssignableFrom(GenerationChunkHolder.class);}
 public static boolean enabled(){return !unsafeLatched&&server!=null&&pending==null&&!halted&&RETIRING.isEmpty()&&hooksReady()&&CompletionPolicy.eligible(policy,PreviewServer.enabledForCompletion(),WrapActivation.physicalSelected(),EarthProtection.ready());}
 public static boolean waiting(ChunkPos p){return active!=null&&active.target.equals(p)||queued.containsKey(p);}
 public static boolean busy(){return active!=null;}
 public static boolean currentWorld(ServerLevel l){return server!=null&&l==server.overworld();}
 public static boolean accepts( ServerLevel l){return enabled()&&l==server.overworld();}
 public static void approach(ServerLevel level,int x,int z){
  if(!accepts(level))return;ChunkPos seed;try{seed=CompletionPlan.approachSeed(x,z);}catch(IllegalArgumentException e){return;}
  if(tick<approachAttempts.getOrDefault(seed,0L))return;
  approachAttempts.put(seed,tick+1200);while(approachAttempts.size()>128)approachAttempts.remove(approachAttempts.keySet().iterator().next());
  request(level,seed);
 }
 public static CompletableFuture<String> request(ServerLevel l,ChunkPos target){
  if(!l.getServer().isSameThread()){var out=new CompletableFuture<String>();l.getServer().execute(()->{var in=request(l,target);out.whenComplete((v,e)->{if(out.isCancelled())in.cancel(false);});in.whenComplete((v,e)->{if(e!=null)out.completeExceptionally(e);else out.complete(v);});});return out;}
  if(unsafeLatched)return CompletableFuture.completedFuture("COMPLETION_UNSAFE_HALTED: native mutation refused; inspect diagnostics and restore test backup if needed");
  if(!accepts(l))return CompletableFuture.completedFuture("EXPERIMENT_DISABLED_OR_PREVIEW_NOT_ACTIVE");
  Job j=active!=null&&active.target.equals(target)?active:queued.get(target);
  if(j==null){if(queued.size()>=CompletionPolicy.MAX_QUEUE)return CompletableFuture.completedFuture("COMPLETION_QUEUE_BUDGET");
   try{j=new Job(l,target);}catch(IllegalArgumentException e){rejected++;last=e.getMessage();lastTarget=target.toString();lastFailure=last;lastEstimate=lastChanges=0;lastStages=Map.of();retain(new CompletionAttempt(attemptSequence,target.toString(),"REJECTED",0,0,CompletionPolicy.MAX_INPUT,CompletionPolicy.MAX_ESTIMATE,0,0,false,last,Map.of(),0));return CompletableFuture.completedFuture(last);}
   queued.put(target,j);remember(j,"QUEUED","");
  }
  if(j.done)return CompletableFuture.completedFuture(j.result);
  var answer=new CompletableFuture<String>();Job job=j;job.listeners.add(answer);
  answer.whenComplete((v,e)->{if(answer.isCancelled())l.getServer().execute(()->{job.listeners.remove(answer);if(job.listeners.isEmpty()){job.cancelled=true;if(active!=job)queued.remove(job.target,job);}});});
  return answer;
 }
 private static CompletableFuture<String> prove(Job job){
  if(!(job.level.getChunkSource().chunkMap instanceof EarthAccess access))return CompletableFuture.completedFuture("STORAGE_BRIDGE_MISSING");
  CompletableFuture<String> chain=CompletableFuture.completedFuture("");
  for(var pos:job.footprint)chain=chain.thenComposeAsync(error->{
   if(!error.isEmpty()||job!=active||job.cancelled)return CompletableFuture.completedFuture(error.isEmpty()?"CANCELLED_BEFORE_NATIVE":error);
   return CompletionProofs.read(job.level,pos,()->{long ioAt=System.nanoTime();return access.hjEarth$read(pos).orTimeout(10,TimeUnit.SECONDS).handle((tag,e)->{
    org.humanjourney.core.wrap.preview.PreviewMetrics.elapsed(org.humanjourney.core.wrap.preview.PreviewMetrics.Phase.DISK_DFU,ioAt);
    if(e!=null)return new RecordProofCache.Value(false,0,0,"READ_FAILED "+pos+" "+e.getClass().getSimpleName());
    if(tag==null||tag.isEmpty())return new RecordProofCache.Value(false,0,0,CompletionDiskFailure.emptyNativeRead(job.level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("region"),pos));
    var validation=EarthProtection.validate(tag.get(),pos,ChunkStatus.CARVERS);
    if(!validation.valid())return new RecordProofCache.Value(false,0,0,"UNSUPPORTED_OR_INVALID "+pos+" "+validation);
    var value=tag.get();long bytes=value.sizeInBytes(),estimate=bytes*4L+value.getListOrEmpty("sections").size()*12288L;
    long validateAt=System.nanoTime();try{CompletionRecords.validate(job.level,value);}catch(Exception ex){return new RecordProofCache.Value(true,bytes,estimate,"INVALID_PALETTE_OR_SECTIONS "+pos+" "+ex.getMessage());}
    org.humanjourney.core.wrap.preview.PreviewMetrics.elapsed(org.humanjourney.core.wrap.preview.PreviewMetrics.Phase.VALIDATION,validateAt);return new RecordProofCache.Value(true,bytes,estimate,"");
   });}).thenApply(value->{
    if(value.accounted()){synchronized(job){job.input+=value.bytes();job.estimate+=value.estimated();job.records++;}
     String budget=CompletionPolicy.budgetFailure(job.input,job.estimate);
     if(!budget.isEmpty())return budget+" attempt="+job.id+" target="+job.target+" records="+job.records+"/"+job.footprint.size()+" input_bytes="+job.input+" input_limit="+job.inputLimit+" estimated_bytes="+job.estimate+" estimate_limit="+job.estimateLimit;
    }
    return value.error();
   });
  },ForkJoinPool.commonPool());
  return chain.thenApply(error->{org.humanjourney.core.wrap.preview.PreviewMetrics.elapsed(org.humanjourney.core.wrap.preview.PreviewMetrics.Phase.COMPLETION_PROOF,job.began);job.proofPassed=error.isEmpty();return error;});
 }
 public static void tick(MinecraftServer current){
  if(server!=current)return;tick++;
  if(pending!=null&&active==null){CompletionProofs.clear();failQueued("EXPERIMENT_RELOADED");policy=pending;pending=null;halted=false;last=policy.enabled()?"READY_EXPERIMENT_WORLD_MODIFYING":"OFF";}
  if(!enabled()&&active==null){failQueued("EXPERIMENT_DISABLED");return;}
  if(active==null&&!queued.isEmpty()){active=queued.values().iterator().next();queued.remove(active.target);org.humanjourney.core.wrap.preview.PreviewMetrics.elapsed(org.humanjourney.core.wrap.preview.PreviewMetrics.Phase.COMPLETION_QUEUE,active.queuedAt);active.began=System.nanoTime();lastTarget=active.target.toString();lastFailure="";remember(active,"PROVING","");active.proof=prove(active);last="PROVING "+active.target;}
  Job j=active;if(j==null)return;
  if(j.unsafe&&!unsafeLatched){unsafeLatched=true;halted=true;unsafeTargets.add(j.target.toLong());failQueued("COMPLETION_UNSAFE_HALTED");}
  if(j.done){if(tick>=j.releaseAt)release(j);return;}
  try{
   if(!j.proof.isDone()){if(age(j)>30_000)finish(j,"PROOF_TIMEOUT");return;}
   String error=j.proof.join();if(!error.isEmpty()){finish(j,error);return;}
   if(!j.violation.isEmpty()&&!j.nativeScheduled){finish(j,j.violation);return;}
   if(!j.ticket){
    if(!enabled()||j.listeners.stream().allMatch(CompletableFuture::isCancelled)){finish(j,"CANCELLED_BEFORE_NATIVE");return;}
    if(!(j.level.getChunkSource() instanceof CompletionSource)){finish(j,"ASYNC_NATIVE_BRIDGE_MISSING");return;}
    if(CompletionPlan.crosses(j.target)&&!((EarthAccess)j.level.getChunkSource().chunkMap).hjCompletion$idle(j.footprint)){finish(j,"NATIVE_DEPENDENCY_BUSY: existing generation task; retry after ordinary loading settles");return;}
    var heap=Runtime.getRuntime();String headroom=CompletionPolicy.runtimeFailure(j.estimate,heap.maxMemory(),heap.totalMemory()-heap.freeMemory());
    if(!headroom.isEmpty()){finish(j,headroom);return;}
    j.nativeAt=System.nanoTime();j.nativeStarted=true;j.ticket=true;j.ticketAt=tick;
    for(var anchor:CompletionPlan.anchors(j.target)){j.level.getChunkSource().addTicketWithRadius(TYPE.get(),anchor,0);j.ownedTickets.add(anchor);}
    remember(j,"LOADING_CANONICAL_HOLDERS","");return;
   }
   if(j.nativeFuture==null&&tick>j.ticketAt){
    ((CompletionSource)j.level.getChunkSource()).hjCompletion$refreshHolders();
    if(!((EarthAccess)j.level.getChunkSource().chunkMap).hjCompletion$holdersReady(j.footprint)){
     if(tick-j.ticketAt>40)finish(j,"CANONICAL_GENERATION_HOLDERS_NOT_READY");return;
    }
    j.nativeScheduled=true;
    if(j.promotion!=null&&!j.promotion.isDone()){
     j.promoting=true;
     try{var deferred=j.promotion;((EarthAccess)j.level.getChunkSource().chunkMap).hjCompletion$promote(j.promotionHolder).whenComplete((result,promotionError)->{if(promotionError!=null)deferred.complete(ChunkResult.error("NATIVE_PROMOTION_FAILED: "+promotionError.getClass().getSimpleName()));else deferred.complete(result);});}
     finally{j.promoting=false;}
    }
    j.nativeFuture=((CompletionSource)j.level.getChunkSource()).hjCompletion$request(j.target.x,j.target.z,ChunkStatus.FULL,true);
    remember(j,"COMPLETING","");last="COMPLETING_NO_DECORATION "+j.target;
   }
   if(j.nativeFuture!=null&&j.nativeFuture.isDone()){
    if(j.promotion!=null&&!j.promotion.isDone())return;
    if(j.promotion!=null&&!j.promotion.join().isSuccess()){finish(j,"PRIMARY_NATIVE_PROMOTION_FAILED "+j.promotion.join().getError());return;}
    var result=j.nativeFuture.join();var chunk=result.orElse(null);
    if(!j.violation.isEmpty()||!result.isSuccess()||!(chunk instanceof LevelChunk full)||full.getPersistedStatus()!=ChunkStatus.FULL||!full.isLightCorrect()){finish(j,"NATIVE_COMPLETION_FAILED "+j.violation+" "+result.getError());return;}
    var map=(EarthAccess)j.level.getChunkSource().chunkMap;
    for(var e:org.humanjourney.core.wrap.preview.PreviewBackend.requirements(j.target).entrySet())if(map.hjCompletion$present(e.getKey(),e.getValue())==null){finish(j,"POST_COMPLETION_DEPENDENCY_NOT_READY "+e.getKey());return;}
    if(j.level.getChunkSource().getChunkNow(j.target.x,j.target.z)==null){finish(j,"PRIMARY_ACCESSIBILITY_NOT_READY: native FULL future is not accessible; retry after loading leases settle");return;}
    completed++;finish(j,"");return;
   }
   if(age(j)>60_000&&!j.stalled){j.stalled=true;halted=true;lastFailure="NATIVE_TIMEOUT_WORK_RETAINED";remember(j,"STALLED",lastFailure);for(var f:j.listeners)if(!f.isDone())f.complete("NATIVE_TIMEOUT_WORK_RETAINED");last="STALLED_NATIVE_WORK_RETAINED "+j.target+"; no rollback; no additional jobs until settled/restart";failQueued("NATIVE_TIMEOUT_QUEUE_HALTED");log(last);}
  }catch(Exception e){
   if(j.nativeScheduled&&(j.nativeFuture==null||!j.nativeFuture.isDone())){j.stalled=true;halted=true;last="NATIVE_FAILURE_IN_FLIGHT_RETAINED "+e;lastFailure=last;remember(j,"STALLED",lastFailure);failQueued(last);}
   else finish(j,"COMPLETION_FAILED "+e.getClass().getSimpleName());
  }
 }
 private static long age(Job j){return (System.nanoTime()-j.began)/1000000;}
 private static String mutationSummary(Job j){return "native_writes_blocked="+j.blocked+" concurrent_runtime_changes="+j.concurrent+" postprocess_changes="+j.post+" last_mutation={"+j.mutation+"}";}
 private static String mutationSummary(long id){if(active!=null&&active.id==id)return mutationSummary(active);return mutationHistory.getOrDefault(id,"mutation_detail=none");}
 private static void finish(Job j,String error){
  if(j.nativeAt>0)org.humanjourney.core.wrap.preview.PreviewMetrics.elapsed(org.humanjourney.core.wrap.preview.PreviewMetrics.Phase.NATIVE,j.nativeAt);
  if(j.unsafe){unsafeLatched=true;halted=true;unsafeTargets.add(j.target.toLong());if(error.isEmpty())error="COMPLETION_UNSAFE_MUTATION "+j.violation;failQueued("COMPLETION_UNSAFE_HALTED");}
  if(j.promotion!=null&&!j.promotion.isDone()&&!j.nativeScheduled)j.dependencyPromotions.put(j.promotionHolder,j.promotion);
  remember(j,error.isEmpty()?"COMPLETED":"REJECTED",error);
  lastTarget=j.target.toString();lastFailure=error;lastEstimate=j.estimate;lastChanges=j.changes.get();lastStages=Map.copyOf(j.stages);
  last=(error.isEmpty()?"COMPLETED":"REJECTED")+" attempt="+j.id+" target="+j.target+" reason="+error+" elapsed_ms="+age(j)+" decoration_calls_suppressed="+j.decorations+" worldgen_block_writes="+j.writes+" observed_block_state_changes="+j.changes+" native_writes_blocked="+j.blocked+" concurrent_runtime_changes="+j.concurrent+" postprocess_changes="+j.post+" last_mutation={"+j.mutation+"} stages="+j.stages+" footprint="+j.footprint.size()+" records="+j.records+"/"+j.footprint.size()+" input_bytes="+j.input+" input_limit="+j.inputLimit+" estimated_bytes="+j.estimate+" estimate_limit="+j.estimateLimit;
  blockedTotal+=j.blocked.get();concurrentTotal+=j.concurrent.get();postTotal+=j.post.get();mutationEvent=j.mutation;seamChecksTotal+=j.seamChecks.get();suppressedTotal+=j.decorations.get();writesTotal+=j.writes.get();changesTotal+=j.changes.get();if(!error.isEmpty())rejected++;log(last);
  // Complete observers before releasing the owned ticket, allowing preview handoff on this tick.
  for(var f:List.copyOf(j.listeners))if(!f.isDone())f.complete(error);
  j.done=true;j.result=error;
  if(j.ticket)j.releaseAt=tick+2;else release(j);
 }
 private static void release(Job j){if(j.ticket){for(var anchor:j.ownedTickets)j.level.getChunkSource().removeTicketWithRadius(TYPE.get(),anchor,0);j.ownedTickets.clear();j.ticket=false;settleDependencyPromotions(j,false);}if(active==j)active=null;}
 private static void settleDependencyPromotions(Job j,boolean closing){
  if(j.dependencyPromotions.isEmpty())return;
  if(!closing)((CompletionSource)j.level.getChunkSource()).hjCompletion$refreshHolders();
  for(var entry:j.dependencyPromotions.entrySet()){
   var deferred=entry.getValue();if(deferred.isDone())continue;
   if(!closing&&((CompletionHooks.Holder)entry.getKey()).hjCompletion$ticketLevel()<=ChunkLevel.byStatus(FullChunkStatus.FULL)){
    // An independent player/mod lease still needs ordinary accessibility after our scope.
    ((EarthAccess)j.level.getChunkSource().chunkMap).hjCompletion$promote(entry.getKey()).whenComplete((result,failure)->{if(failure!=null)deferred.complete(ChunkResult.error("DEFERRED_NATIVE_PROMOTION_FAILED"));else deferred.complete(result);});
   }else deferred.complete(ChunkResult.error(closing?"SERVER_STOP":"DEPENDENCY_LEASE_RELEASED"));
  }
  j.dependencyPromotions.clear();
 }
 private static void failQueued(String reason){for(var j:queued.values()){remember(j,"CANCELLED",reason);for(var f:j.listeners)if(!f.isDone())f.complete(reason);}queued.clear();}
 public static void close(){failQueued("SERVER_STOP");Job j=active;if(j!=null){settleDependencyPromotions(j,true);if(j.promotion!=null&&!j.promotion.isDone()&&!j.nativeScheduled)j.promotion.complete(ChunkResult.error("SERVER_STOP"));for(var f:j.listeners)if(!f.isDone())f.complete("SERVER_STOP");if(j.nativeScheduled&&(j.nativeFuture==null||!j.nativeFuture.isDone())){RETIRING.add(j);if(j.nativeFuture!=null)j.nativeFuture.whenComplete((v,e)->RETIRING.remove(j));}if(j.ticket)for(var anchor:j.ownedTickets)j.level.getChunkSource().removeTicketWithRadius(TYPE.get(),anchor,0);j.ownedTickets.clear();}active=null;server=null;CompletionProofs.clear();unsafeLatched=false;unsafeTargets.clear();blockedTotal=concurrentTotal=postTotal=0;mutationEvent="none";policy=CompletionPolicy.off();pending=null;tick=completed=rejected=suppressedTotal=writesTotal=changesTotal=seamChecksTotal=0;halted=false;approachAttempts.clear();last="OFF";lastTarget="none";lastFailure="";lastEstimate=lastChanges=0;lastStages=Map.of();attemptSequence=0;attemptHistory.clear();mutationHistory.clear();lastAttempt=CompletionAttempt.empty();}
 private static void log(String text){com.mojang.logging.LogUtils.getLogger().info("[HJ experimental completion] {}",text);}
 private static CompletionAttempt snapshot(Job j){synchronized(j){return new CompletionAttempt(j.id,j.target.toString(),j.phase,j.input,j.estimate,j.inputLimit,j.estimateLimit,j.records,j.footprint.size(),j.proofPassed,j.violation.isEmpty()?j.failure:j.violation,j.stages,j.changes.get());}}
 private static void retain(CompletionAttempt a){attemptHistory.remove(a.id());attemptHistory.put(a.id(),a);while(attemptHistory.size()>32)attemptHistory.remove(attemptHistory.keySet().iterator().next());lastAttempt=a;}
 private static void remember(Job j,String phase,String failure){j.phase=phase;j.failure=failure;mutationHistory.put(j.id,mutationSummary(j));while(mutationHistory.size()>32)mutationHistory.remove(mutationHistory.keySet().iterator().next());retain(snapshot(j));}
 public record Status(boolean enabled,boolean hooksReady,String activeTarget,int queued,long completed,long rejected,String lastTarget,String lastFailure,long estimatedBytes,Map<String,Integer> stages,long observedChanges,CompletionAttempt attempt){
  public Status(boolean enabled,boolean hooksReady,String activeTarget,int queued,long completed,long rejected,String lastTarget,String lastFailure,long estimatedBytes,Map<String,Integer> stages,long observedChanges){this(enabled,hooksReady,activeTarget,queued,completed,rejected,lastTarget,lastFailure,estimatedBytes,stages,observedChanges,null);}
  public Status{stages=Map.copyOf(stages);}
  public String describe(){String header="Completion: enabled="+enabled+" hooks_ready="+hooksReady+" active="+activeTarget+" queue="+queued+"/"+CompletionPolicy.MAX_QUEUE+" completed="+completed+" rejected="+rejected;
   return header+" "+org.humanjourney.core.wrap.preview.PreviewServer.preparationSummary()+"\n"+(attempt!=null?attempt.describe():"last_target="+lastTarget+" last_failure="+(lastFailure.isEmpty()?"none":lastFailure)+"\nestimated_memory="+estimatedBytes+" / "+CompletionPolicy.MAX_ESTIMATE+" bytes (352 MiB limit; estimate, not peak RAM)\nnative_stages="+new TreeMap<>(stages)+" observed_block_changes="+observedChanges)+(attempt==null?"":"\n"+mutationSummary(attempt.id()));}
 }
 public static Status status(){Job j=active;var a=j==null?lastAttempt:snapshot(j);return new Status(enabled(),hooksReady(),j==null?"none":j.target.toString(),queued.size(),completed,rejected,a.target(),a.failure(),a.estimatedBytes(),a.stages(),a.changes(),a);}
 public static String attemptStatus(ChunkPos target){
  if(active!=null&&active.target.equals(target))return snapshot(active).describe()+"\n"+mutationSummary(active.id);
  var pending=queued.get(target);if(pending!=null)return snapshot(pending).describe()+"\n"+mutationSummary(pending.id);
  CompletionAttempt found=null;for(var a:attemptHistory.values())if(a.target().equals(target.toString()))found=a;
  return found==null?"NO_RECORDED_ATTEMPT target="+target+" (history retains 32 attempts per session)":found.describe()+"\n"+mutationSummary(found.id());
 }
 public static String diagnostics(){return "completion_enabled="+enabled()+" hooks_ready="+hooksReady()+" retiring="+RETIRING.size()+" policy="+policy+" world_data_modifying=true unsafe_latched="+unsafeLatched+" native_writes_blocked="+blockedTotal+" concurrent_runtime_changes="+concurrentTotal+" postprocess_changes="+postTotal+" last_mutation={"+mutationEvent+"} cross_seam_dependencies=SCOPED_CANONICAL_CACHE queued="+queued.size()+"/8 active="+(active==null?"none":active.target)+" approach_seeds="+approachAttempts.size()+" owned_tickets="+(active==null?0:active.ownedTickets.size())+" decoration_calls_suppressed="+suppressedTotal+" worldgen_block_writes="+writesTotal+" observed_block_state_changes="+changesTotal+" completed="+completed+" rejected="+rejected+" selected_attempt={"+status().attempt().describe()+"} last_finished_event={"+last+"} seam_context_checks="+seamChecksTotal+" retained_attempts="+attemptHistory.size()+"/32 "+CompletionProofs.diagnostics();}
 /** Native ticket propagation creates the two holder grids before promotion can acquire them. */
 public static CompletableFuture<ChunkResult<LevelChunk>> deferPromotion(ServerLevel level,ChunkHolder holder){
  Job j=active;if(j==null||j.done||!j.nativeStarted||!j.proofPassed||j.level!=level||!CompletionPlan.crosses(j.target)||!j.ownedTickets.contains(holder.getPos()))return null;
  if(!holder.getPos().equals(j.target))return j.dependencyPromotions.computeIfAbsent(holder,key->new CompletableFuture<>());
  if(j.promoting)return null;
  if(j.promotion==null){j.promotion=new CompletableFuture<>();j.promotionHolder=holder;}
  return j.promotion;
 }
 /** Called only at native cache construction; canonical holders remain authoritative. */
 public static boolean wrapRange(ServerLevel level,ChunkPos target,int radius){
  Job j=active;return j!=null&&!j.done&&j.nativeStarted&&j.proofPassed&&j.level==level&&CompletionPlan.crosses(j.target)&&j.target.equals(target)&&radius<=1;
 }
 public static boolean cacheScope(Object token){return token instanceof Job j&&j.nativeStarted&&!j.done&&(active==j||RETIRING.contains(j));}
 public static net.minecraft.util.StaticCache2D<GenerationChunkHolder> generationCache(int x,int z,int radius,net.minecraft.util.StaticCache2D.Initializer<GenerationChunkHolder> original,GeneratingChunkMap map,ChunkStatus status,ChunkPos target){
  Job j=active;
  if(j==null||j.done||!j.nativeStarted||!j.proofPassed||!CompletionPlan.crosses(j.target)||!(map instanceof EarthAccess access)||access.hjEarth$level()!=j.level||!j.approved.contains(target.toLong()))return net.minecraft.util.StaticCache2D.create(x,z,radius,original);
  if(!j.nativeScheduled){j.violation="CONCURRENT_NATIVE_GENERATION_BEFORE_HOLDERS_READY target="+target;return net.minecraft.util.StaticCache2D.create(x,z,radius,original);}
  var required=CompletionPlan.required(j.target,target);
  if(required==null||status.isAfter(required)){j.violation="CONCURRENT_NATIVE_TASK_OUTSIDE_APPROVED_STAGE "+target+" requested="+status+" approved="+required;return net.minecraft.util.StaticCache2D.create(x,z,radius,original);}
  if(radius>CompletionPlan.radius())throw new IllegalStateException("UNSUPPORTED_NATIVE_CACHE_RADIUS");
  for(int cx=x-radius;cx<=x+radius;cx++)for(int cz=z-radius;cz<=z+radius;cz++)if(!j.approved.contains(CompletionPlan.canonical(cx,cz).toLong()))throw new IllegalStateException("UNPROVED_SEAM_CACHE_DEPENDENCY target="+target+" status="+status+" radius="+radius+" root="+j.target);
  var acquired=new ArrayList<GenerationChunkHolder>();
  try{
   var cache=net.minecraft.util.StaticCache2D.create(x,z,radius,(int cx,int cz)->{
    var canonical=CompletionPlan.canonical(cx,cz);var holder=map.acquireGeneration(canonical.toLong());acquired.add(holder);
    if(!holder.getPos().equals(canonical))throw new IllegalStateException("CANONICAL_HOLDER_IDENTITY_MISMATCH");
    return holder;
   });
   ((CompletionHooks.Cache)(Object)cache).hjCompletion$bind(j,x);return cache;
  }catch(Throwable error){for(var holder:acquired)map.releaseGeneration(holder);throw error;}
 }
 public static String guard(WorldGenContext context,ChunkStep step,net.minecraft.util.StaticCache2D<?> cache,ChunkAccess chunk){
  Job j=active;if(j==null||context.level()!=j.level||!j.approved.contains(chunk.getPos().toLong()))j=RETIRING.stream().filter(x->x.level==context.level()&&x.approved.contains(chunk.getPos().toLong())).findFirst().orElse(null);if(j==null||!j.nativeStarted||j.done)return "";if(CompletionPlan.crosses(j.target)&&(!(cache instanceof CompletionHooks.Cache scoped)||!scoped.hjCompletion$ownedBy(j)))return "";OWNED.set(j);
  if(chunk.getPersistedStatus().isBefore(step.targetStatus())){
   if(step.targetStatus().isOrBefore(ChunkStatus.CARVERS)){j.violation="EARLY_GENERATION_REFUSED "+chunk.getPos()+" "+step.targetStatus();return j.violation;}
   j.stages.merge(step.targetStatus().toString(),1,Integer::sum);
   if(step.targetStatus()==ChunkStatus.FEATURES)DECORATION.set(j);
  }return "";
 }
 public static void leaveStep(){DECORATION.remove();OWNED.remove();}
 public static boolean suppressDecoration(ChunkAccess chunk,net.minecraft.world.level.WorldGenLevel region){
  Job j=DECORATION.get();if(j==null||!j.approved.contains(chunk.getPos().toLong()))return false;
  var pos=chunk.getPos();
  if(CompletionPlan.crosses(j.target)&&(pos.x==-768||pos.x==767)){
   int logicalX=pos.x==-768?-769:768;var expected=CompletionPlan.canonical(logicalX,pos.z);
   var neighbour=region.getChunk(logicalX,pos.z,ChunkStatus.CARVERS,true);
   if(neighbour==null||!neighbour.getPos().equals(expected)||!j.approved.contains(expected.toLong())){
    j.violation="SEAM_GENERATION_CONTEXT_IDENTITY_MISMATCH "+pos+" expected="+expected+" actual="+(neighbour==null?"none":neighbour.getPos())+" root="+j.target;throw new IllegalStateException(j.violation);
   }
   var logical=new net.minecraft.core.BlockPos(logicalX*16+8,64,pos.z*16+8);
   var canonical=new net.minecraft.core.BlockPos(expected.x*16+8,64,pos.z*16+8);
   if(!region.getBlockState(logical).equals(neighbour.getBlockState(canonical))){j.violation="SEAM_GENERATION_CONTEXT_BLOCK_MISMATCH "+pos;throw new IllegalStateException(j.violation);}
   j.seamChecks.incrementAndGet();
  }
  j.decorations.incrementAndGet();return true;
 }
 public static void worldgenWrite(ServerLevel level,net.minecraft.core.BlockPos pos){Job j=DECORATION.get();if(j!=null&&j.level==level){j.writes.incrementAndGet();j.violation="UNEXPECTED_WORLDGEN_BLOCK_WRITE "+pos;}}
 /** The FULL conversion schedules its callback after ChunkStep.apply returns. Carry ownership explicitly. */
 public static Object nativeToken(){return OWNED.get();}
 public static <T>T inNativeScope(Object token,java.util.function.Supplier<T> action){
  if(!(token instanceof Job j))return action.get();
  Job previous=OWNED.get();OWNED.set(j);
  try{return action.get();}finally{if(previous==null)OWNED.remove();else OWNED.set(previous);}
 }
 public static String previewFailure(ChunkPos p){return unsafeTargets.contains(p.toLong())?"COMPLETION_UNSAFE_TARGET: "+p+"; no new preview proof":"";}
 public static boolean refuseNativeWrite(ChunkAccess c,net.minecraft.core.BlockPos requested,net.minecraft.world.level.block.state.BlockState next){
  Job j=OWNED.get();if(j==null||!j.nativeStarted||j.done)return false;
  if(requested.getY()<c.getMinY()||requested.getY()>=c.getMaxY())return false;
  var canonical=CompletionMutation.canonical(c.getPos(),requested);var before=c.getBlockState(canonical);
  if(before.equals(next))return false;
  j.blocked.incrementAndGet();j.unsafe=true;unsafeTargets.add(j.target.toLong());
  String event="NATIVE_WRITE_REFUSED owner="+c.getPos()+" requested="+requested.immutable()+" canonical="+canonical+" "+before+" -> "+next;
  j.mutation=event;if(j.violation.isEmpty())j.violation=event;return true;
 }
 /** Called exactly at section storage, not at method return or from the requested state. */
 public static void observeStorageChange(ChunkAccess c,net.minecraft.core.BlockPos requested,net.minecraft.core.BlockPos canonical,net.minecraft.world.level.block.state.BlockState old,net.minecraft.world.level.block.state.BlockState actual){
  if(old==null||old.equals(actual))return;
  Job owned=OWNED.get(),j=owned;
  if(j==null&&c instanceof LevelChunk full){j=active;if(j==null||full.getLevel()!=j.level||!j.approved.contains(c.getPos().toLong()))return;}
  if(j==null||j.done)return;
  String origin=owned!=null?"NATIVE_OWNED":CompletionMutation.origin(StackWalker.getInstance().walk(frames->frames.limit(32).map(x->x.getClassName()+"."+x.getMethodName()).toList()));
  String event=origin+" owner="+c.getPos()+" requested="+requested.immutable()+" canonical="+canonical+" "+old+" -> "+actual;
  j.mutation=event;
  if(owned!=null){j.changes.incrementAndGet();j.unsafe=true;unsafeTargets.add(j.target.toLong());if(j.violation.isEmpty())j.violation="OBSERVED_NATIVE_BLOCK_STATE_CHANGE "+event;}
  else {j.concurrent.incrementAndGet();if(origin.equals("RUNTIME_POSTPROCESS"))j.post.incrementAndGet();}
 }
 private CompletionServer(){}
}
