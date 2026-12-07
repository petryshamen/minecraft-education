package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;
import net.minecraft.resources.ResourceLocation;import net.minecraft.server.MinecraftServer;import net.minecraft.server.level.ServerPlayer;import net.minecraft.server.packs.resources.*;import net.minecraft.world.level.Level;import net.minecraft.network.chat.Component;
import org.humanjourney.core.wrap.activation.*;import org.humanjourney.core.wrap.safety.*;
/** Development-only visual owner. No entity movement or world writes. */
public final class PreviewServer{
 private record Policy(boolean enabled,String error){}
 private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("human_journey","core/wrap_preview.json");
 private static MinecraftServer server;private static Policy policy=new Policy(false,"");private static Policy pending;private static boolean exclusive;private static PreviewPool pool;
 private static final Map<UUID,Session> sessions=new LinkedHashMap<>();private static String last="OFF";
 private static long tick,serial;
 private static final class Stream{final PreviewPolicy.Cell cell;final byte[] data;final long revision,id;int index;long began;Stream(PreviewPolicy.Cell c,PreviewPool.Entry e,long now){cell=c;data=e.data;revision=e.revision;id=++serial;began=now;}}
 private static final class Session{
  final ServerPlayer player;final UUID id=UUID.randomUUID();long epoch,ackAt,planAt;boolean failed;org.humanjourney.core.wrap.virtual.CoordinateFrame frame;String failure="";int radius;Set<PreviewPolicy.Cell> cells=Set.of(),advertised=Set.of();Map<PreviewPolicy.Cell,Long> sent=new HashMap<>();Stream stream;PreviewNetwork.Report report;
  Session(ServerPlayer p){player=p;frame=org.humanjourney.core.wrap.virtual.CoordinateFrame.begin(id);ackAt=tick;}
 }
 private static Policy read(ResourceManager manager){
  try{var resource=manager.getResource(ID);if(resource.isEmpty())return new Policy(false,"");try(var reader=resource.get().openAsReader()){char[] a=new char[2049];int n=0,r;while(n<a.length&&(r=reader.read(a,n,a.length-n))>0)n+=r;if(n>2048)throw new IllegalArgumentException("policy cap");return new Policy(PreviewPolicy.parse(StrictJson.parse(new String(a,0,n))).enabled(),"");}}
  catch(Exception e){return new Policy(false,"PREVIEW_POLICY_REJECTED");}
 }
 public static final class Reload implements PreparableReloadListener{
  public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager manager,Executor background,Executor game){MinecraftServer owner=server;return CompletableFuture.supplyAsync(()->read(manager),background).thenCompose(barrier::wait).thenAcceptAsync(p->{if(owner!=null&&server==owner)pending=p;},game);}
 }
 public static void start(MinecraftServer value){close();server=value;policy=read(value.getResourceManager());exclusive=eligible(policy);last=exclusive?(policy.error.isEmpty()?"PREVIEW_HELD_VISUAL_ONLY":"HELD "+policy.error):"OFF";}
 private static boolean eligible(Policy p){return PreviewPolicy.jvmOptIn()&&(p.enabled||!p.error.isEmpty())&&WrapActivation.physicalSelected()&&EarthProtection.ready();}
 public static boolean blocksPhysical(){return exclusive||(server!=null&&pending!=null&&PreviewPolicy.jvmOptIn()&&(pending.enabled||!pending.error.isEmpty()));}
 public static void report(ServerPlayer player,PreviewNetwork.Report report){var s=sessions.get(player.getUUID());if(s==null||!s.id.equals(report.session())||s.epoch!=report.epoch())return;s.report=report;s.ackAt=tick;if(!report.supported()||!report.error().isEmpty()){s.failed=true;s.failure=report.error().isEmpty()?"CLIENT_PREVIEW_UNSUPPORTED":report.error();s.stream=null;return;}s.frame=s.frame.acknowledge(report.session(),report.epoch());if(s.stream!=null&&report.acknowledgedTransfer()==s.stream.id&&s.stream.index==(s.stream.data.length+PreviewPolicy.SLICE-1)/PreviewPolicy.SLICE){s.sent.put(s.stream.cell,s.stream.revision);s.stream=null;}}
 private static void plan(Session s,String reason,boolean enabled){if(!PreviewNetwork.available(s.player))return;Set<PreviewPolicy.Cell> available=s.stream==null?s.cells.stream().filter(c->{var entry=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));return entry==null||entry.failure.isEmpty();}).collect(java.util.stream.Collectors.toUnmodifiableSet()):s.advertised;
  if(enabled)s.advertised=available;
  var cells=available.stream().sorted(Comparator.comparingInt((PreviewPolicy.Cell c)->Math.abs(c.aliasX()-s.player.chunkPosition().x)+Math.abs(c.z()-s.player.chunkPosition().z)).thenComparingInt(PreviewPolicy.Cell::aliasX).thenComparingInt(PreviewPolicy.Cell::z)).toList();try{PreviewNetwork.plan(s.player,new PreviewNetwork.Plan(s.id,s.epoch,enabled,s.radius,cells,reason));}catch(RuntimeException error){s.failed=true;s.failure="NETWORK_SEND_FAILED";}s.planAt=tick;}
 private static void remove(UUID player){var s=sessions.remove(player);if(s!=null&&s.player.connection!=null&&PreviewNetwork.available(s.player))plan(s,"PREVIEW_STOPPED",false);}
 public static void tick(MinecraftServer current){
  if(server!=current)return;tick++;
  if(pending!=null&&!SafetyRuntime.busy()){stopViews();policy=pending;pending=null;}
  boolean wanted=eligible(policy);if(!wanted||!policy.error.isEmpty()){stopViews();exclusive=wanted;last=wanted?"HELD "+policy.error:"OFF";return;}exclusive=true;
  if(pool==null)pool=new PreviewPool(new PreviewBackend(current.overworld()));
  var present=new HashSet<UUID>();
  for(var p:current.getPlayerList().getPlayers()){
   if(!p.isAlive()||p.level().dimension()!=Level.OVERWORLD)continue;
   int cx=p.chunkPosition().x,cz=p.chunkPosition().z;
   if(cx< -768||cx>=768||cz< -384||cz>=384)continue;
   int radius=Math.min(current.getPlayerList().getViewDistance(),p.requestedViewDistance());
   if(cx> -768+PreviewPolicy.MAX_VIEW+2&&cx<768-PreviewPolicy.MAX_VIEW-3)continue;
   present.add(p.getUUID());var s=sessions.get(p.getUUID());
   if(s==null){if(sessions.size()>=PreviewPolicy.MAX_PLAYERS){if(tick%100==0)p.displayClientMessage(Component.literal("HJ seam preview: player budget (2); boundary held."),true);continue;}s=new Session(p);sessions.put(p.getUUID(),s);}
   if(!PreviewNetwork.available(p)){s.failed=true;s.failure="CLIENT_PREVIEW_CHANNEL_MISSING";continue;}
   if(radius<2||radius>PreviewPolicy.MAX_VIEW){if(!s.failed){s.failed=true;s.failure="VIEW_DISTANCE_UNSUPPORTED_SET_BOTH_CLIENT_AND_SERVER_2_TO_8";plan(s,s.failure,false);}continue;}
   if(s.failed)continue;
   var footprint=PreviewPolicy.footprint(cx,cz,radius);
   if((!s.cells.equals(footprint)||s.radius!=radius)&&s.stream==null){s.cells=footprint;s.radius=radius;s.epoch++;s.frame=new org.humanjourney.core.wrap.virtual.CoordinateFrame(s.id,s.epoch,0,false);s.ackAt=tick;s.sent.keySet().retainAll(footprint);plan(s,"VISUAL_ONLY_BOUNDARY_HELD",true);}
   if(tick-s.ackAt>120){s.failed=true;s.failure="CLIENT_ACK_TIMEOUT";s.stream=null;plan(s,s.failure,false);continue;}
   if(tick-s.planAt>=40)plan(s,"VISUAL_ONLY_BOUNDARY_HELD",true);
  }
  for(var id:List.copyOf(sessions.keySet()))if(!present.contains(id))remove(id);
  var owners=new ArrayList<Set<PreviewPool.Key>>();
  for(var s:sessions.values())if(!s.failed&&s.frame.acknowledged()){var set=new HashSet<PreviewPool.Key>();for(var c:s.cells)set.add(new PreviewPool.Key(c.canonicalX(),c.z()));owners.add(set);}
  pool.reconcile(owners,tick);pool.tick(tick);
  int slices=0;
  for(var s:sessions.values()){
   if(s.failed||!s.frame.acknowledged())continue;
   if(s.stream!=null&&!s.cells.contains(s.stream.cell))s.stream=null;
   if(s.stream==null){
    var live=s.cells.stream().filter(c->{var entry=pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));return entry==null||entry.failure.isEmpty();}).collect(java.util.stream.Collectors.toUnmodifiableSet());
    if(!live.equals(s.advertised))plan(s,"UNAVAILABLE_COLUMNS_REMOVED_SEE_DIAGNOSTICS",true);
    for(var c:s.cells.stream().sorted(Comparator.comparingInt((PreviewPolicy.Cell c)->Math.abs(c.aliasX()-s.player.chunkPosition().x)+Math.abs(c.z()-s.player.chunkPosition().z)).thenComparingInt(PreviewPolicy.Cell::aliasX).thenComparingInt(PreviewPolicy.Cell::z)).toList()){
     var entry=pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(s.advertised.contains(c)&&entry!=null&&entry.ready()&&s.sent.getOrDefault(c,0L)<entry.revision){s.stream=new Stream(c,entry,tick);break;}
    }
   }
   var stream=s.stream;
   if(stream!=null){if(tick-stream.began>120){s.failed=true;s.failure="CHUNK_ACK_TIMEOUT";plan(s,s.failure,false);s.stream=null;continue;}
    int count=(stream.data.length+PreviewPolicy.SLICE-1)/PreviewPolicy.SLICE,local=0;
    while(stream.index<count&&slices<8&&local<4){int from=stream.index*PreviewPolicy.SLICE;byte[] data=Arrays.copyOfRange(stream.data,from,Math.min(stream.data.length,from+PreviewPolicy.SLICE));var c=stream.cell;try{PreviewNetwork.part(s.player,new PreviewNetwork.Part(s.id,s.epoch,stream.id,c.canonicalX(),c.z(),c.aliasX(),stream.revision,stream.index,count,stream.data.length,data));}catch(RuntimeException error){s.failed=true;s.failure="NETWORK_SEND_FAILED";s.stream=null;break;}stream.index++;slices++;local++;}
   }
   if(tick%100==0){int ready=0,bad=0;for(var c:s.cells){var entry=pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(entry==null||!entry.failure.isEmpty())bad++;else if(entry.ready())ready++;}s.player.displayClientMessage(Component.literal("HJ seam preview: "+ready+"/"+s.cells.size()+" ready; "+bad+" rejected; cached="+(s.report==null?0:s.report.cached())+". VISUAL ONLY / boundary held."),true);}
  }
  last="VISUAL_ONLY_BOUNDARY_HELD";
 }
 private static void stopViews(){for(var id:List.copyOf(sessions.keySet()))remove(id);if(pool!=null){pool.close();pool=null;}}
 public static void close(){stopViews();server=null;pending=null;exclusive=false;tick=serial=0;policy=new Policy(false,"");last="OFF";}
 public static String diagnostics(){
  var details=new ArrayList<String>();
  for(var s:sessions.values()){long ready=0,bad=0,latency=0;var problems=new ArrayList<String>();for(var c:s.cells){var e=pool==null?null:pool.get(new PreviewPool.Key(c.canonicalX(),c.z()));if(e==null){bad++;continue;}if(e.ready())ready++;if(!e.failure.isEmpty()){bad++;if(problems.size()<4)problems.add(e.key+":"+e.failure);}latency=Math.max(latency,e.readyMillis);}details.add("canonicalXZ="+s.player.getX()+","+s.player.getZ()+" epoch="+s.epoch+" footprint="+s.cells.size()+" radius="+s.radius+" ready="+ready+" rejected="+bad+" max_prepare_ms="+latency+" failure="+s.failure+" client="+s.report+" problems="+problems);}
  return "visual_elements=terrain+water entities=unsupported block_entities=unsupported snapshots=budgeted-full-refresh preview="+last+" exclusive="+exclusive+" jvm_opt_in="+PreviewPolicy.jvmOptIn()+" sessions="+sessions.size()+" canonical_leases="+(pool==null?0:pool.size())+" storage_reads="+PreviewBackend.activeReads()+" loading_only_tickets="+(pool==null?0:pool.tickets())+" serialized_cache_bytes="+(pool==null?0:pool.bytes())+" "+details;
 }
 private PreviewServer(){}
}
