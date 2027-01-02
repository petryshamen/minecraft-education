package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;
import net.minecraft.resources.ResourceLocation;import net.minecraft.server.MinecraftServer;import net.minecraft.server.level.ServerPlayer;import net.minecraft.server.packs.resources.*;import net.minecraft.world.level.Level;import net.minecraft.network.chat.Component;
import org.humanjourney.core.wrap.activation.*;import org.humanjourney.core.wrap.safety.*;
/** Visual leases only. Delivery failures never reset a healthy complete view. */
public final class PreviewServer{
 private record Policy(boolean enabled,String error){}
 private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("human_journey","core/wrap_preview.json");
 private static MinecraftServer server;private static Policy policy=new Policy(false,""),pending;private static boolean exclusive;private static PreviewPool pool;
 private static final Map<UUID,Session> sessions=new LinkedHashMap<>();private static final ArrayDeque<String> events=new ArrayDeque<>();private static String last="OFF";private static long tick,serial;private static int slicesThisTick;
 private static void event(String text){events.addLast(tick+":"+text);while(events.size()>12)events.removeFirst();}
 private static final class Stream{final long began=System.nanoTime();final PreviewPolicy.Cell cell;final byte[] data;final long revision;final PreviewTransfer delivery;Stream(PreviewPolicy.Cell c,PreviewPool.Entry e){cell=c;data=e.data;revision=e.revision;delivery=new PreviewTransfer(++serial,data.length,tick);}}
 private static final class Session{
  int slicesThisTick;final ServerPlayer player;final UUID id=UUID.randomUUID();long epoch,ackAt,planAt,clientGeneration=-1,retries,abandoned,resyncs,blockedUntil;boolean fatal;String failure="",lastFailure="",event="NEW_SESSION";int radius;double previousX,previousZ;boolean positioned;Map<PreviewPool.Key,Integer> preparation=Map.of();
  org.humanjourney.core.wrap.virtual.CoordinateFrame frame;Set<PreviewPolicy.Cell> cells=Set.of(),advertised=Set.of();Map<PreviewPolicy.Cell,Long> sent=new HashMap<>(),suppressed=new HashMap<>(),deliveredAt=new HashMap<>();Stream stream;PreviewNetwork.Report report;Map<PreviewPolicy.Cell,byte[]> collisionSnapshots=new HashMap<>();
  Session(ServerPlayer p){player=p;frame=org.humanjourney.core.wrap.virtual.CoordinateFrame.begin(id);ackAt=tick;}
 }
 private static Policy read(ResourceManager manager){
  try{var resource=manager.getResource(ID);if(resource.isEmpty())return new Policy(false,"");try(var reader=resource.get().openAsReader()){char[] a=new char[2049];int n=0,r;while(n<a.length&&(r=reader.read(a,n,a.length-n))>0)n+=r;if(n>2048)throw new IllegalArgumentException("policy cap");return new Policy(PreviewPolicy.parse(StrictJson.parse(new String(a,0,n))).enabled(),"");}}
  catch(Exception e){return new Policy(false,"PREVIEW_POLICY_REJECTED");}
 }
 public static final class Reload implements PreparableReloadListener{
  public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager manager,Executor background,Executor game){MinecraftServer owner=server;return CompletableFuture.supplyAsync(()->read(manager),background).thenCompose(barrier::wait).thenAcceptAsync(p->{if(owner!=null&&server==owner)pending=p;},game);}
 }
 public static void start(MinecraftServer value){close();PreviewMetrics.clear();server=value;policy=read(value.getResourceManager());exclusive=eligible(policy);last=exclusive?"VISUAL_ONLY_BOUNDARY_HELD":"OFF";}
 private static boolean eligible(Policy p){return (p.enabled||!p.error.isEmpty())&&WrapActivation.physicalSelected()&&EarthProtection.ready();}
 public static boolean enabledForCompletion(){return server!=null&&exclusive&&policy.enabled&&policy.error.isEmpty()&&pending==null;}
 public static boolean blocksPhysical(){return exclusive||(server!=null&&pending!=null&&(pending.enabled||!pending.error.isEmpty()));}
 private static void abandon(Session s,String reason){if(s.stream!=null){s.suppressed.put(s.stream.cell,tick+600);s.abandoned++;s.event=reason+" cell="+s.stream.cell;s.stream=null;}s.failure=reason;s.lastFailure=reason;event("SNAPSHOT_ABANDONED_RETAINED "+reason);}
 public static void report(ServerPlayer player,PreviewNetwork.Report q){
  var s=sessions.get(player.getUUID());if(s==null||!s.id.equals(q.session())||s.epoch!=q.epoch()||q.cacheGeneration()<s.clientGeneration)return;
  if(s.clientGeneration>=0&&s.clientGeneration!=q.cacheGeneration()){
   s.sent.clear();s.deliveredAt.clear();s.resyncs++;s.event="CLIENT_CACHE_RESET_RESYNC";
   if(s.stream!=null&&!s.stream.delivery.rewind(tick))abandon(s,"CACHE_RESET_RETRY_LIMIT");
  }
  s.clientGeneration=q.cacheGeneration();s.report=q;s.ackAt=tick;
  if(!q.supported()){s.fatal=true;s.failure=q.error().isEmpty()?"CLIENT_PREVIEW_UNSUPPORTED":q.error();s.stream=null;plan(s,s.failure,false);return;}
  s.frame=s.frame.acknowledge(q.session(),q.epoch());
  if(!q.error().isEmpty()){if(q.error().startsWith("SNAPSHOT_REJECTED")){if(s.stream!=null&&s.stream.delivery.id==q.receivingTransfer())abandon(s,q.error());return;}s.fatal=true;s.failure=q.error();plan(s,s.failure,false);return;}
  if(s.stream!=null){var d=s.stream.delivery;d.progress(q.receivingTransfer(),q.receivedFragments(),tick);if(d.accepts(q.acknowledgedTransfer())){PreviewMetrics.elapsed(PreviewMetrics.Phase.DISPATCH_ACK,s.stream.began);s.sent.put(s.stream.cell,s.stream.revision);if(org.humanjourney.core.wrap.traversal.TraversalServer.owns(s.player)){var cell=s.stream.cell;if(Math.min(Math.abs(cell.canonicalX()+768),Math.abs(767-cell.canonicalX()))<=2&&Math.abs(cell.z()-s.player.chunkPosition().z)<=2){s.collisionSnapshots.put(cell,s.stream.data);while(s.collisionSnapshots.size()>15||s.collisionSnapshots.values().stream().mapToLong(a->a.length).sum()>16L*1048576)s.collisionSnapshots.remove(s.collisionSnapshots.keySet().iterator().next());}}s.deliveredAt.put(s.stream.cell,tick);s.stream=null;s.failure="";s.event="SNAPSHOT_ACKED";deliver(s);}}
 }
 private static Set<PreviewPolicy.Cell> available(Session s){return s.cells.stream().filter(c->{var e=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));return e==null||e.failure.isEmpty();}).collect(java.util.stream.Collectors.toUnmodifiableSet());}
 private static List<PreviewPolicy.Cell> ordered(Session s,Set<PreviewPolicy.Cell> cells){return cells.stream().sorted(Comparator.comparingInt((PreviewPolicy.Cell c)->Math.abs(c.aliasX()-s.player.chunkPosition().x)+Math.abs(c.z()-s.player.chunkPosition().z)).thenComparingInt(PreviewPolicy.Cell::aliasX).thenComparingInt(PreviewPolicy.Cell::z)).toList();}
 private static void plan(Session s,String reason,boolean enabled){
  if(!PreviewNetwork.available(s.player))return;var live=s.stream==null?available(s):s.advertised;if(enabled)s.advertised=live;
  try{PreviewNetwork.plan(s.player,new PreviewNetwork.Plan(s.id,s.epoch,enabled,s.radius,ordered(s,live),reason));}
  catch(RuntimeException e){s.failure="PLAN_SEND_FAILED_RETAINED";s.event=s.failure;s.blockedUntil=tick+200;}
  s.planAt=tick;
 }
 private static void remove(UUID player,String reason){var s=sessions.remove(player);if(s!=null){plan(s,reason,false);event(reason+" epoch="+s.epoch);}}
 private static void status(Session s){
  if(tick%100!=0)return;int ready=0,rejected=0,preparing=0,stale=0;
  for(var c:s.cells){var e=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(e==null){preparing++;continue;}if(!e.failure.isEmpty())rejected++;else if(e.ready()){ready++;if(!e.refreshError.isEmpty())stale++;}else preparing++;}
  String state=s.fatal?"STOPPED "+s.failure:tick-s.ackAt>600?"CLIENT_SILENT_RETAINED":s.failure.isEmpty()?"ACTIVE":s.failure;
  s.player.displayClientMessage(Component.literal("HJ seam preview: "+ready+"/"+s.cells.size()+" ready; "+rejected+" rejected; "+preparing+" preparing; cached="+(s.report==null?0:s.report.cached())+" stale="+stale+" | "+state+" / "+(org.humanjourney.core.wrap.traversal.TraversalServer.owns(s.player)?"unmounted traversal experiment.":"boundary held.")),true);
 }
 public static void tick(MinecraftServer current){
  if(server!=current)return;long workAt=System.nanoTime();tick++;
  if(pending!=null&&!SafetyRuntime.busy()&&!org.humanjourney.core.wrap.completion.CompletionServer.busy()&&!org.humanjourney.core.wrap.traversal.TraversalServer.busy()){var next=pending;pending=null;if(!next.equals(policy)){stopViews("POLICY_CHANGED");policy=next;}else event("RELOAD_UNCHANGED_RETAINED");}
  boolean wanted=eligible(policy);if(!wanted||!policy.error.isEmpty()){if(!sessions.isEmpty()||pool!=null)stopViews(policy.error.isEmpty()?"PREVIEW_DISABLED":policy.error);exclusive=wanted;last=wanted?"HELD "+policy.error:"OFF";return;}exclusive=true;
  if(pool==null)pool=new PreviewPool(new PreviewBackend(current.overworld()));var present=new HashSet<UUID>();
  for(var p:current.getPlayerList().getPlayers()){
   if(!p.isAlive()||p.level().dimension()!=Level.OVERWORLD)continue;int cx=p.chunkPosition().x,cz=p.chunkPosition().z;
   if(cx< -768||cx>=768||cz< -384||cz>=384||Math.min(cx+768,767-cx)>48)continue;
   present.add(p.getUUID());var s=sessions.get(p.getUUID());
   if(s==null){if(sessions.size()>=PreviewPolicy.MAX_PLAYERS){if(tick%100==0)p.displayClientMessage(Component.literal("HJ seam preview: player budget (2); boundary held."),true);continue;}s=new Session(p);sessions.put(p.getUUID(),s);event("SESSION_START");}
   if(!PreviewNetwork.available(p)){s.fatal=true;s.failure="CLIENT_PREVIEW_CHANNEL_MISSING";continue;}
   int radius=Math.min(current.getPlayerList().getViewDistance(),p.requestedViewDistance());
   if(radius<2||radius>PreviewPolicy.MAX_VIEW){if(!s.fatal){s.fatal=true;s.failure="VIEW_DISTANCE_UNSUPPORTED_SET_BOTH_2_TO_8";plan(s,s.failure,false);}continue;}
   if(s.fatal)continue;var footprint=PreviewPolicy.footprint(cx,cz,radius);
   if((!s.cells.equals(footprint)||s.radius!=radius)&&s.stream==null){s.cells=footprint;s.radius=radius;s.epoch++;s.frame=new org.humanjourney.core.wrap.virtual.CoordinateFrame(s.id,s.epoch,0,false);s.ackAt=tick;s.sent.keySet().retainAll(footprint);s.collisionSnapshots.keySet().retainAll(footprint);s.suppressed.keySet().retainAll(footprint);s.deliveredAt.keySet().retainAll(footprint);s.event="FOOTPRINT_EPOCH_OVERLAP_RETAINED";plan(s,"VISUAL_ONLY_BOUNDARY_HELD",true);}
   if(tick-s.planAt>=40)plan(s,tick-s.ackAt>600?"CLIENT_SILENT_RETAINED":"VISUAL_ONLY_BOUNDARY_HELD",true);
   double vx=s.positioned?p.getX()-s.previousX:p.getDeltaMovement().x,vz=s.positioned?p.getZ()-s.previousZ:p.getDeltaMovement().z;
   s.previousX=p.getX();s.previousZ=p.getZ();s.positioned=true;
   var currentCells=new HashSet<PreviewPolicy.Cell>(s.cells);currentCells.addAll(footprint);
   s.preparation=SeamDemand.plan(p.getX(),p.getZ(),vx,vz,radius,currentCells,org.humanjourney.core.wrap.completion.CompletionServer.accepts(current.overworld()),SeamDemand.leadTicks(PreviewMetrics.meanMillis(PreviewMetrics.Phase.NATIVE,1000),PreviewMetrics.meanMillis(PreviewMetrics.Phase.PROOF,300)));

  }
  for(var id:List.copyOf(sessions.keySet()))if(!present.contains(id))remove(id,"RETREAT_DISCONNECT_DIMENSION_OR_DEATH");
  var owners=new ArrayList<Map<PreviewPool.Key,Integer>>();var visible=new HashSet<PreviewPool.Key>();for(var s:sessions.values())if(!s.fatal&&(s.frame.acknowledged()||s.report!=null)){owners.add(s.preparation);for(var c:s.cells)visible.add(new PreviewPool.Key(c.canonicalX(),c.z()));}
  pool.reconcilePrioritized(owners,visible,tick);pool.tick(tick);slicesThisTick=0;for(var session:sessions.values())session.slicesThisTick=0;
  for(var s:sessions.values()){status(s);deliver(s);}
  last="VISUAL_ONLY_BOUNDARY_HELD";PreviewMetrics.elapsed(PreviewMetrics.Phase.PREVIEW_TICK,workAt);
 }
 private static void deliver(Session s){
   if(pool==null||s.fatal||!s.frame.acknowledged()||tick-s.ackAt>600||tick<s.blockedUntil||slicesThisTick>=8||s.slicesThisTick>=4)return;
   if(s.stream==null){
    if(!available(s).equals(s.advertised))plan(s,"INITIAL_SOURCE_REJECTIONS_ONLY",true);
    for(var c:s.cells.stream().sorted(Comparator.comparingInt((PreviewPolicy.Cell c)->s.sent.containsKey(c)?1:0).thenComparingLong(c->s.deliveredAt.getOrDefault(c,Long.MIN_VALUE)).thenComparingInt(c->Math.abs(c.aliasX()-s.player.chunkPosition().x)+Math.abs(c.z()-s.player.chunkPosition().z))).toList()){var e=pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(s.advertised.contains(c)&&e!=null&&e.ready()&&tick>=s.suppressed.getOrDefault(c,0L)&&s.sent.getOrDefault(c,0L)<e.revision){s.stream=new Stream(c,e);s.event="SNAPSHOT_DISPATCH";break;}}
   }
   var stream=s.stream;if(stream==null)return;var d=stream.delivery;String priorStage=d.stage();var decision=d.poll(tick);
   if(decision==PreviewTransfer.Decision.ABANDON){abandon(s,"CHUNK_ACK_RETRY_LIMIT_"+d.stage());return;}
   if(decision==PreviewTransfer.Decision.RETRY){s.retries++;s.event="CHUNK_ACK_RETRY_"+priorStage+" id="+d.id;event(s.event);}
   int local=0;
   while(d.index<d.count&&slicesThisTick<8&&s.slicesThisTick<4){
    int index=d.next(tick),from=index*PreviewPolicy.SLICE;var c=stream.cell;byte[] data=Arrays.copyOfRange(stream.data,from,Math.min(stream.data.length,from+PreviewPolicy.SLICE));
    try{PreviewNetwork.part(s.player,new PreviewNetwork.Part(s.id,s.epoch,d.id,c.canonicalX(),c.z(),c.aliasX(),stream.revision,index,d.count,stream.data.length,data));}
    catch(RuntimeException error){abandon(s,"SNAPSHOT_SEND_FAILED_RETAINED");s.blockedUntil=tick+200;break;}
    slicesThisTick++;s.slicesThisTick++;local++;if(s.stream!=stream)break;
   }
  }
 private static void stopViews(String reason){for(var id:List.copyOf(sessions.keySet()))remove(id,reason);if(pool!=null){pool.close();pool=null;}}
 public static void close(){stopViews("SERVER_STOP_OR_RESTART");server=null;pending=null;exclusive=false;tick=serial=0;policy=new Policy(false,"");last="OFF";}
 /** Read-only current player view, or aggregate when invoked by the server console. */
 public static String conciseStatus(UUID player){
  var selected=player==null?List.copyOf(sessions.values()):sessions.containsKey(player)?List.of(sessions.get(player)):List.<Session>of();
  int ready=0,rejected=0,preparing=0,reports=0,cached=0;long meshes=0;String failure=policy.error;
  for(var session:selected){
   if(!session.failure.isEmpty())failure=session.failure;else if(!session.lastFailure.isEmpty())failure=session.lastFailure;
   for(var c:session.cells){var e=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));
    if(e==null)preparing++;else if(!e.failure.isEmpty()){rejected++;failure=e.failure;}else if(e.ready())ready++;else preparing++;
    if(e!=null&&!e.delayReason.isEmpty())failure=e.delayReason;
    if(e!=null&&!e.refreshError.isEmpty())failure=e.refreshError;
   }
   if(session.report!=null){reports++;cached+=session.report.cached();meshes+=session.report.meshes();if(!session.report.error().isEmpty())failure=session.report.error();}
  }
  return "Preview: mode="+(org.humanjourney.core.wrap.traversal.TraversalServer.active()?"UNMOUNTED_TRAVERSAL_EXPERIMENT":last)+" exclusive="+exclusive+" sessions="+selected.size()+" scope="+(player==null?"all":"self")
   +"\nready="+ready+" rejected="+rejected+" preparing="+preparing+" cache="+(reports==0?"unknown":Integer.toString(cached))+" meshes="+(reports==0?"unknown":Long.toString(meshes))+" client_reports="+reports+"/"+selected.size()
   +"\nscheduling_global: "+preparationSummary()+" last_failure="+(failure.isEmpty()?"none":failure);
 }
 public static String diagnostics(){
  var details=new ArrayList<String>();
  for(var s:sessions.values()){long ready=0,bad=0,preparing=0,stale=0,latency=0;var problems=new ArrayList<String>();for(var c:s.cells){var e=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(e==null){preparing++;continue;}if(e.ready())ready++;if(!e.failure.isEmpty()){bad++;if(problems.size()<4)problems.add(e.key+":"+e.failure);}if(!e.refreshError.isEmpty()){stale++;if(problems.size()<4)problems.add(e.key+":"+e.refreshError+" age_ticks="+(tick-e.staleSince));}if(e.refreshError.isEmpty()&&e.refreshFailures>0&&problems.size()<4)problems.add(e.key+":recovered "+e.lastRefreshFailure+" incidents="+e.refreshFailures);latency=Math.max(latency,e.readyMillis);}
   String transfer=s.stream==null?"none":"id="+s.stream.delivery.id+" sent="+s.stream.delivery.index+"/"+s.stream.delivery.count+" client_received="+s.stream.delivery.received+" state="+s.stream.delivery.stage()+" retries="+s.stream.delivery.retries+" ack_age="+(tick-Math.max(s.stream.delivery.sentAt,s.stream.delivery.progressAt));
   details.add("canonicalXZ="+s.player.getX()+","+s.player.getZ()+" epoch="+s.epoch+" footprint="+s.cells.size()+" radius="+s.radius+" ready="+ready+" rejected="+bad+" preparing="+preparing+" retained_stale="+stale+" max_prepare_ms="+latency+" failure="+s.failure+" last_failure="+s.lastFailure+" event="+s.event+" retry_total="+s.retries+" abandoned_snapshots="+s.abandoned+" cache_resyncs="+s.resyncs+" heartbeat_age="+(tick-s.ackAt)+" transfer={"+transfer+"} client="+s.report+" problems="+problems);
  }
  return org.humanjourney.core.wrap.completion.CompletionServer.diagnostics()+" | visual_elements=terrain+water entities=unsupported block_entities=unsupported snapshots=atomic-retained-refresh protocol=3 preview="+last+" exclusive="+exclusive+" activation=datapack-only sessions="+sessions.size()+" canonical_leases="+(pool==null?0:pool.size())+" storage_reads="+PreviewBackend.activeReads()+" loading_only_tickets="+(pool==null?0:pool.tickets())+" serialized_cache_bytes="+(pool==null?0:pool.bytes())+" events="+events+" adaptive_lead_ticks="+SeamDemand.leadTicks(PreviewMetrics.meanMillis(PreviewMetrics.Phase.NATIVE,1000),PreviewMetrics.meanMillis(PreviewMetrics.Phase.PROOF,300))+" phase_timings="+PreviewMetrics.snapshot()+" server_mspt="+(server==null?0:server.getAverageTickTimeNanos()/1000000.0)+" heap_used="+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())+" heap_max="+Runtime.getRuntime().maxMemory()+" "+details;
 }
 public static void resetClient(UUID player){remove(player,"TRAVERSAL_RECEIVER_RESET");}
 public static boolean traversalSnapshotCurrent(UUID player,PreviewPool.Key key,net.minecraft.world.phys.AABB region){
  var session=sessions.get(player);if(session==null||pool==null||session.fatal)return false;var cell=session.cells.stream().filter(c->c.canonicalX()==key.x()&&c.z()==key.z()).findFirst().orElse(null);if(cell==null)return false;var entry=pool.get(key);byte[] data=session.collisionSnapshots.get(cell);if(entry==null||!entry.ready()||data==null)return false;
  boolean matches=org.humanjourney.core.wrap.traversal.CollisionSnapshot.matches(server.overworld(),key,data,region);if(!matches)pool.refreshSoon(key);return matches;
 }
 public static String preparationSummary(){return pool==null?"deferred=0 blocked=0 temporary=0 prefetched=0":"prefetched="+pool.prefetchedCount()+" deferred="+pool.deferredCount()+" blocked="+pool.blockedCount()+" temporary="+pool.temporaryCount();}
 private PreviewServer(){}
}
