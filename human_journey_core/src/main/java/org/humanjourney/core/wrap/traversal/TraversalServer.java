package org.humanjourney.core.wrap.traversal;
import java.util.*;import java.util.concurrent.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.server.level.*;import net.minecraft.world.entity.*;import net.minecraft.world.level.*;import net.minecraft.world.level.chunk.status.ChunkStatus;import net.minecraft.world.phys.*;import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;import net.minecraft.server.packs.resources.*;import net.minecraft.network.chat.Component;
import org.humanjourney.core.wrap.*;import org.humanjourney.core.wrap.safety.*;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.activation.*;import org.humanjourney.core.wrap.virtual.*;
/** One unmounted player. Native teleport ACK + HJ frame ACK fence each canonical transition. */
public final class TraversalServer{
 private static final ResourceLocation ID=ResourceLocation.parse("human_journey:core/wrap_traversal.json");
 private static MinecraftServer server;private static TraversalPolicy policy=TraversalPolicy.off(),pending;private static Session session;private static long ticks,crossed,held,failed,recovered;private static String last="OFF";
 private static final class Session{
  final ServerPlayer player;final UUID id=UUID.randomUUID();CoordinateFrame frame=CoordinateFrame.begin(id);boolean active,unsupported;String reason="WAITING_CLIENT";long sentAt,lastRequest=-1000,sequence,deadline;TraversalMath.Crossing crossing;TraversalMath.Pose source;Vec3 motion=Vec3.ZERO;ExistingDestination a,b;int zChunk;long leasesAt;boolean recovering;
  Session(ServerPlayer p){player=p;}
  void closeLeases(){if(a!=null)a.close();if(b!=null)b.close();a=b=null;}
 }
 private static TraversalPolicy read(ResourceManager m){try{var r=m.getResource(ID);if(r.isEmpty())return TraversalPolicy.off();try(var reader=r.get().openAsReader()){char[] b=new char[2049];int n=0,k;while(n<b.length&&(k=reader.read(b,n,b.length-n))>0)n+=k;if(n>2048)throw new IllegalArgumentException("policy cap");return TraversalPolicy.parse(StrictJson.parse(new String(b,0,n)));}}catch(Exception e){return new TraversalPolicy(false,"TRAVERSAL_POLICY_REJECTED");}}
 public static final class Reload implements PreparableReloadListener{
  public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager m,Executor background,Executor game){var owner=server;return CompletableFuture.supplyAsync(()->read(m),background).thenCompose(barrier::wait).thenAcceptAsync(p->{if(owner!=null&&owner==server)pending=p;},game);}
 }
 public static void start(MinecraftServer s){close();server=s;policy=read(s.getResourceManager());last=policy.enabled()?"WAITING_PREVIEW":"OFF";}
 public static boolean active(){return session!=null&&owns(session.player);}
 public static boolean busy(){return session!=null&&session.crossing!=null;}
 public static boolean blocksPhysical(){return policy.enabled()||!policy.error().isEmpty()||pending!=null;}
 private static boolean eligible(){return server!=null&&policy.enabled()&&policy.error().isEmpty()&&(PreviewServer.enabledForCompletion()||busy())&&EarthProtection.ready()&&WrapActivation.physicalSelected();}
 public static boolean owns(Entity e){return eligible()&&session!=null&&session.player==e&&session.active&&!session.unsupported&&e.isAlive()&&e.level()==server.overworld()&&!e.isPassenger()&&!e.isVehicle();}
 private static boolean supported(ServerPlayer p){return p.isAlive()&&!p.isPassenger()&&!p.isVehicle()&&!p.isSleeping()&&!p.isFallFlying()&&!p.isSwimming()&&!p.isSpectator()&&p.getBbWidth()<=1&&p.getBbHeight()<=3;}
 private static TraversalMath.Pose pose(ServerPlayer p){return new TraversalMath.Pose(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());}
 private static void send(Session s,int kind,TraversalMath.Pose p,String reason){String text=reason.length()>160?reason.substring(0,160):reason;TraversalNetwork.control(s.player,new TraversalNetwork.Control(s.id,s.frame.epoch(),s.frame.chart(),kind,p,text));s.sentAt=ticks;}
 private static void note(Session s,String reason){s.reason=reason;last=reason;}
 private static boolean centre(double x,double z){return Double.isFinite(x)&&Double.isFinite(z)&&x>=-12288&&x<12288&&z>=-6143.5&&z<6143.5;}
 /** Only canonical centre movement is admitted; ordinary vanilla collision/reach validation still executes. */
 public static Vec3 limit(Entity e,Vec3 v){if(!owns(e))return null;double x=Math.max(-12287.999999,Math.min(12287.999999,e.getX()+v.x)),z=Math.max(-6143.5,Math.min(6143.5,e.getZ()+v.z));return new Vec3(x-e.getX(),v.y,z-e.getZ());}
 public static boolean canonicalPosition(Entity e,double x,double z){return owns(e)&&centre(x,z);}
 public static boolean rejectPrediction(ServerPlayer p,double x,double y,double z){if(!owns(p)||session.crossing==null)return false;if(((WrapConnection)p.connection).hjWrap$pending())return true;var at=session.recovering?session.source:session.crossing.canonical();return Math.abs(x-at.x())>2||Math.abs(y-at.y())>2||Math.abs(z-at.z())>2;}
 public static boolean packet(ServerPlayer p,double x,double z){if(!owns(p))return false;if(!centre(x,z))return true;return busy()&&((WrapConnection)p.connection).hjWrap$pending();}
 private static AABB clipped(AABB b){return new AABB(Math.max(-12288,b.minX),b.minY,b.minZ,Math.min(Math.nextDown(12288.0),b.maxX),b.maxY,b.maxZ);}
 public static List<AABB> split(AABB b){var out=new ArrayList<AABB>();if(b.minX< -12288){out.add(new AABB(b.minX+24576,b.minY,b.minZ,12288,b.maxY,b.maxZ));out.add(new AABB(-12288,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ));}else if(b.maxX>=12288){out.add(new AABB(b.minX,b.minY,b.minZ,Math.nextDown(12288.0),b.maxY,b.maxZ));out.add(new AABB(-12288,b.minY,b.minZ,b.maxX-24576,b.maxY,b.maxZ));}else out.add(b);return out;}
 private static boolean halo(ServerLevel l,ChunkPos centre){for(int x=centre.x-2;x<=centre.x+2;x++)for(int z=centre.z-2;z<=centre.z+2;z++)if(SafetyPolicy.chunkInside(x,z)){var c=l.getChunkSource().getChunkNow(x,z);if(c==null||c.getPersistedStatus()!=ChunkStatus.FULL||!c.isLightCorrect()||!ExistingDestination.hasTerrain(c))return false;}return true;}
 private static boolean ready(Session s){
  var p=s.player;if(Math.abs(p.getX())<12280){s.closeLeases();return false;}
  var opposite=new ChunkPos(p.getX()>0?-768:767,p.chunkPosition().z);
  if(s.a!=null&&(s.zChunk!=opposite.z||ticks-s.leasesAt>=200))s.closeLeases();
  if(!halo(p.level(),p.chunkPosition())||!halo(p.level(),opposite)){note(s,"HELD_FULL_LIFECYCLE_HALO_NOT_READY");return false;}
  if(s.a==null){double target=p.getX()>0?-12287.999:12287.999;var source=clipped(p.getBoundingBox());var dest=clipped(p.getBoundingBox().move(target-p.getX(),0,0));s.a=ExistingDestination.source(p.level(),List.of(source));s.b=new ExistingDestination(p.level(),List.of(dest));s.zChunk=opposite.z;s.leasesAt=ticks;}
  if(s.a.failed()||s.b.failed()){note(s,"HELD_LIFECYCLE_PROOF "+s.a.failure+" "+s.b.failure);if(ticks%40==0)s.closeLeases();return false;}
  if(!s.a.ready()||!s.b.ready()){note(s,"HELD_NATIVE_ENTITY_LIFECYCLE_LOADING");return false;}
  return true;
 }
 private static boolean collision(Session s,TraversalMath.Pose target){
  var p=s.player;var box=p.getBoundingBox().move(target.x()-p.getX(),target.y()-p.getY(),target.z()-p.getZ());
  if(!p.level().getWorldBorder().isWithinBounds(BlockPos.containing(target.x(),target.y(),target.z())))return false;
  for(var b:split(box)){if(!p.level().hasChunksAt(BlockPos.containing(b.minX,b.minY,b.minZ),BlockPos.containing(Math.nextDown(b.maxX),Math.nextDown(b.maxY),Math.nextDown(b.maxZ)))||!p.level().noCollision(p,b.deflate(.001)))return false;}
  return true;
 }
 private static boolean snapshot(Session s,TraversalMath.Pose target){
  var p=s.player;int cx=(int)Math.floor(target.x()/16),cz=(int)Math.floor(target.z()/16);
  for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++)if(SafetyPolicy.chunkInside(x,z)&&!PreviewServer.traversalSnapshotCurrent(p.getUUID(),new PreviewPool.Key(x,z),p.getBoundingBox().move(target.x()-p.getX(),target.y()-p.getY(),target.z()-p.getZ()).inflate(2)))return false;
  return true;
 }
 public static void response(ServerPlayer p,TraversalNetwork.Response r){
  var s=session;if(s==null||s.player!=p||!s.id.equals(r.session())||s.unsupported)return;
  if(r.kind()==3||!r.error().isEmpty()){if(busy())recover(s,"CLIENT_ERROR "+r.error());else terminate(s,"CLIENT_UNSUPPORTED "+r.error(),s.frame.chart()!=0);return;}
  if(r.kind()==0){if(s.active||r.epoch()!=0||r.sequence()!=0||!eligible()||!supported(p))return;s.active=true;s.frame=s.frame.acknowledge(s.id,0);note(s,"ACTIVE_CANONICAL_FRAME");PreviewServer.resetClient(p.getUUID());return;}
  if(!owns(p)||r.epoch()!=s.frame.epoch())return;
  if(r.kind()==2){
   if(s.crossing==null||((WrapConnection)p.connection).hjWrap$pending())return;
   double expected=r.pose().x()-s.frame.chart()*24576.0;
   if(!centre(expected,r.pose().z())||Math.abs(expected-p.getX())>2||Math.abs(r.pose().y()-p.getY())>2||Math.abs(r.pose().z()-p.getZ())>2){recover(s,"FRAME_ACK_POSITION_MISMATCH");return;}
   if(!p.level().isPositionEntityTicking(p.blockPosition()))return;
   s.frame=s.frame.acknowledge(s.id,s.frame.epoch());boolean rollback=s.recovering;s.crossing=null;s.recovering=false;
   if(!rollback)crossed++;else recovered++;note(s,rollback?"RECOVERED_SOURCE":"CROSSED");send(s,TraversalNetwork.RELEASE,pose(p),s.reason);return;
  }
  if(r.kind()!=1||pending!=null||s.crossing!=null||r.sequence()<=s.sequence||ticks-s.lastRequest<2)return;
  s.sequence=r.sequence();s.lastRequest=ticks;TraversalMath.Crossing move;
  try{move=TraversalMath.crossing(s.frame,pose(p),r.pose());}catch(IllegalArgumentException e){hold(s,"HELD_INVALID_REQUEST "+e.getMessage());return;}
  if(!ready(s)){hold(s,s.reason);return;}
  if(!snapshot(s,move.canonical())){hold(s,"HELD_FRESH_CLIENT_SNAPSHOT_REQUIRED");return;}
  if(!collision(s,move.canonical())){hold(s,"HELD_DESTINATION_COLLISION");return;}
  s.source=pose(p);s.motion=p.getKnownMovement();s.crossing=move;s.frame=move.frame();s.deadline=ticks+100;note(s,"COMMIT_WAIT_NATIVE_AND_FRAME_ACK");
  try{
   send(s,TraversalNetwork.COMMIT,move.canonical(),s.reason);
   p.connection.teleport(new PositionMoveRotation(new Vec3(move.canonical().x(),move.canonical().y(),move.canonical().z()),s.motion,move.canonical().yaw(),move.canonical().pitch()),Set.of());p.connection.resetPosition();p.setDeltaMovement(s.motion);
   if(!centre(p.getX(),p.getZ()))throw new IllegalStateException("canonical write refused");
  }catch(RuntimeException e){recover(s,"COMMIT_FAILURE "+e.getClass().getSimpleName());}
 }
 private static void hold(Session s,String reason){held++;note(s,reason);send(s,TraversalNetwork.HELD,pose(s.player),reason);}
 private static void recover(Session s,String reason){
  failed++;if(s.recovering){terminate(s,"RECOVERY_FAILED "+reason,true);return;}
  if(s.source==null||s.a==null||s.b==null||!s.a.ready()||!s.b.ready()||!collision(s,s.source)){terminate(s,"RECOVERY_UNAVAILABLE "+reason,true);return;}
  long oldChart=s.frame.chart()-s.crossing.direction();s.frame=new CoordinateFrame(s.id,s.frame.epoch()+1,oldChart,false);s.recovering=true;s.deadline=ticks+100;note(s,"ROLLBACK "+reason);
  try{send(s,TraversalNetwork.COMMIT,s.source,s.reason);s.player.connection.teleport(new PositionMoveRotation(new Vec3(s.source.x(),s.source.y(),s.source.z()),Vec3.ZERO,s.source.yaw(),s.source.pitch()),Set.of());s.player.connection.resetPosition();s.player.setDeltaMovement(Vec3.ZERO);}catch(RuntimeException e){terminate(s,"ROLLBACK_PUBLICATION_FAILED",true);}
 }
 private static void terminate(Session s,String reason,boolean disconnect){s.closeLeases();s.active=false;s.unsupported=true;note(s,reason);if(s.player.connection.isAcceptingMessages()){if(disconnect)s.player.connection.disconnect(Component.literal("HJ traversal stopped safely: "+reason+". Reconnect at canonical server coordinates."));else send(s,TraversalNetwork.OFF,pose(s.player),reason);}PreviewServer.resetClient(s.player.getUUID());}
 public static void tick(MinecraftServer current){
  if(server!=current)return;ticks++;
  if(pending!=null&&!busy()){if(session!=null)terminate(session,"TRAVERSAL_POLICY_RELOAD",session.frame.chart()!=0);session=null;policy=pending;pending=null;}
  if(!eligible()){if(session!=null&&!busy()){terminate(session,"TRAVERSAL_DISABLED",session.frame.chart()!=0);session=null;}if(!busy())last=policy.error().isEmpty()?"OFF_OR_PREVIEW_NOT_READY":policy.error();return;}
  if(current.getPlayerList().getPlayerCount()!=1){if(session!=null){terminate(session,"SINGLE_PLAYER_ONLY",session.frame.chart()!=0||busy());session=null;}last="HELD_SINGLE_PLAYER_ONLY";return;}
  if(current.overworld().getWorldBorder().getMinX()>-12290||current.overworld().getWorldBorder().getMaxX()<12290){if(session!=null)terminate(session,"RESTRICTIVE_VANILLA_WORLD_BORDER",session.frame.chart()!=0);last="HELD_RESTRICTIVE_VANILLA_WORLD_BORDER";return;}
  var p=current.getPlayerList().getPlayers().getFirst();
  if(!p.isAlive()||p.level()!=current.overworld()||!p.connection.isAcceptingMessages()){
   if(session!=null){session.closeLeases();session=null;}last="CLEANED_DEATH_DIMENSION_OR_DISCONNECT";return;
  }
  if(session==null||session.player!=p){if(!supported(p)||!centre(p.getX(),p.getZ())){last="HELD_UNSUPPORTED_STATE";return;}session=new Session(p);}
  var s=session;if(s.unsupported)return;
  if(!supported(p)){terminate(s,"UNSUPPORTED_MOUNT_SWIM_SLEEP_ELYTRA_OR_SPECTATOR",s.frame.chart()!=0||busy());return;}
  if(!TraversalNetwork.available(p)){note(s,"CLIENT_CHANNEL_UNAVAILABLE");return;}
  if(!s.active){if(ticks-s.sentAt>=20||s.sentAt==0)send(s,TraversalNetwork.HELLO,pose(p),"EXPERIMENTAL_SINGLE_UNMOUNTED");return;}
  if(s.crossing!=null){if(ticks>=s.deadline)recover(s,"FRAME_ACK_TIMEOUT");return;}
  if(Math.abs(p.getX())>=12280)ready(s);else{s.closeLeases();if(!s.reason.equals("CROSSED"))note(s,"ACTIVE_CANONICAL_FRAME");}
 }
 public static String status(){var s=session;return "Traversal: requested="+policy.enabled()+" active="+(s!=null&&s.active)+" exclusive="+blocksPhysical()+" crossed="+crossed+" held="+held+" failed="+failed+" recovered="+recovered+" state="+last+(s==null?"":" epoch="+s.frame.epoch()+" chart="+s.frame.chart()+" canonical="+s.player.position()+" source_leases="+(s.a==null?"none":s.a.details())+" destination_leases="+(s.b==null?"none":s.b.details()));}
 public static void close(){if(session!=null)session.closeLeases();session=null;server=null;policy=TraversalPolicy.off();pending=null;ticks=crossed=held=failed=recovered=0;last="OFF";}
 private TraversalServer(){}
}
