package org.humanjourney.core.wrap.traversal.client;
import java.util.*;import net.minecraft.client.Minecraft;import net.minecraft.client.multiplayer.ClientLevel;import net.minecraft.core.*;import net.minecraft.world.level.*;import net.minecraft.world.entity.*;import net.minecraft.world.phys.*;import net.minecraft.network.protocol.Packet;import net.minecraft.network.protocol.game.*;import net.minecraftforge.event.TickEvent;
import org.humanjourney.core.wrap.preview.client.PreviewClient;import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.preview.*;
/** Experimental native client projection. Never serializes chunks or changes server persistence. */
public final class TraversalClient{
 private static final class Column{final int canonicalX,z,bytes;final long revision;long appliedAt=-1;Column(int x,int z,long rev,int bytes){canonicalX=x;this.z=z;revision=rev;this.bytes=bytes;}int bytes(){return bytes;}long revision(){return revision;}}
 private static UUID session,previewSession;private static long epoch,chart,ticks,sequence,requestAt,deadline,lastAck,previewEpoch,generation;private static ClientLevel owner;private static boolean enabled,pending,nativeSeen,replaying,recovering;private static String reason="OFF";private static TraversalMath.Pose target,predictionAnchor;
 private static final Map<Long,Column> aliases=new LinkedHashMap<>();private static final PreviewAssembly assembly=new PreviewAssembly();private static Set<PreviewPolicy.Cell> allowed=Set.of();private static long bytes,receiving,pendingAck,pendingKey,pendingAckEpoch;private static UUID pendingAckSession;private static int fragments,previewRadius=4;private static long crossings,holds,projected,commits,meshes;
 public static boolean active(){return enabled&&owner!=null&&owner==Minecraft.getInstance().level&&Minecraft.getInstance().player!=null;}
 public static long chart(){return chart;}
 public static double canonicalX(double x){return active()?TraversalMath.canonical(x):x;}
 public static boolean replaying(){return replaying;}
 public static void replay(Runnable action){boolean before=replaying;replaying=true;try{action.run();}finally{replaying=before;}}
 private static TraversalMath.Pose pose(){var p=Minecraft.getInstance().player;return new TraversalMath.Pose(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());}
 private static void answer(int kind,String error){if(kind==2&&Boolean.getBoolean("humanjourney.traversalClientSmoke")&&TraversalClientSmoke.suppressFrameAck(epoch))return;if(session!=null&&Minecraft.getInstance().getConnection()!=null)TraversalNetwork.response(new TraversalNetwork.Response(session,epoch,sequence,kind,pose(),error.length()>160?error.substring(0,160):error));}
 private static String support(){
  for(String mod:List.of("xaeroworldmap","xaerominimap","sodium","embeddium","rubidium","oculus","iris","optifine"))if(net.minecraftforge.fml.ModList.get().isLoaded(mod))return "ISOLATED_NATIVE_CLIENT_REQUIRED_"+mod;
  try{for(var hook:Map.of("net.minecraft.network.Connection",TraversalHooks.Outgoing.class,"net.minecraft.client.multiplayer.ClientPacketListener",TraversalHooks.Incoming.class,"net.minecraft.world.entity.Entity",TraversalHooks.Motion.class,"net.minecraft.client.multiplayer.MultiPlayerGameMode",TraversalHooks.Interactions.class,"toughasnails.network.DrinkInWorldPacket",TraversalHooks.Drink.class).entrySet())if(!hook.getValue().isAssignableFrom(Class.forName(hook.getKey())))return "TRAVERSAL_HOOK_MISSING";}catch(ClassNotFoundException e){return "TRAVERSAL_CLASS_MISSING";}
  return "";
 }
 public static void register(){
  TraversalNetwork.receiver(TraversalClient::control);TickEvent.ClientTickEvent.Post.BUS.addListener(e->tick());
  if(Boolean.getBoolean("humanjourney.traversalClientSmoke"))TickEvent.RenderTickEvent.Post.BUS.addListener(e->TraversalClientSmoke.tick());
 }
 private static void control(TraversalNetwork.Control p){
  var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.level.dimension()!=Level.OVERWORLD)return;
  if(p.kind()==TraversalNetwork.HELLO){
   if(session!=null&&session.equals(p.session())){answer(0,"");return;}
   clear(owner==mc.level);session=p.session();epoch=p.epoch();chart=p.chart();owner=mc.level;String error=support();
   if(!error.isEmpty()){reason=error;answer(3,error);session=null;owner=null;return;}
   enabled=true;reason="ACTIVE_NATIVE_PROJECTION";PreviewClient.clear();answer(0,"");return;
  }
  if(!active()||!Objects.equals(session,p.session())||p.epoch()<epoch)return;
  if(p.kind()==TraversalNetwork.OFF){reason=p.reason();if(chart!=0){fail("RECONNECT_REQUIRED_ON_MODE_CHANGE");return;}clear(true);return;}
  if(p.kind()==TraversalNetwork.HELD){reason=p.reason();pending=false;nativeSeen=false;target=null;holds++;holdAtEdge();return;}
  if(p.kind()==TraversalNetwork.COMMIT){
   if(p.epoch()<=epoch)return;epoch=p.epoch();chart=p.chart();target=p.pose();predictionAnchor=new TraversalMath.Pose(target.x()+p.chart()*24576.0,target.y(),target.z(),target.yaw(),target.pitch());recovering=p.reason().startsWith("ROLLBACK");pending=true;nativeSeen=false;deadline=ticks+300;reason=p.reason();commits++;
   // Chunks which are now ordinary canonical columns transfer to vanilla ownership.
   for(var key:List.copyOf(aliases.keySet()))if(inCurrentCanonical(ChunkPos.getX(key))){bytes-=aliases.remove(key).bytes();}
   retainFormerNativeColumns();return;
  }
  if(p.kind()==TraversalNetwork.RELEASE&&p.epoch()==epoch){pending=false;nativeSeen=false;target=null;reason=p.reason();if(reason.equals("CROSSED"))crossings++;}
 }
 private static void retainFormerNativeColumns(){
  if(owner==null)return;var player=Minecraft.getInstance().player;int r=Math.min(8,previewRadius)+1;
  for(int x=player.chunkPosition().x-r;x<=player.chunkPosition().x+r;x++)for(int z=player.chunkPosition().z-r;z<=player.chunkPosition().z+r;z++){
   long key=ChunkPos.asLong(x,z);if(inCurrentCanonical(x)||aliases.containsKey(key)||aliases.size()>=PreviewPolicy.MAX_CHUNKS)continue;
   var value=owner.getChunkSource().getChunk(x,z,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);if(value!=null){var retained=new Column((int)org.humanjourney.core.wrap.virtual.CoordinateSpace.EARTH.chunk(x),z,0,0);retained.appliedAt=ticks-1;aliases.put(key,retained);}
  }
 }
 private static boolean inCurrentCanonical(int x){return TraversalMath.inChart(x*16.0,chart);}
 private static void holdAtEdge(){
  var p=Minecraft.getInstance().player;if(p==null)return;double local=p.getX()-chart*24576.0;double x=Math.max(-12287.699,Math.min(12287.699,local))+chart*24576.0;
  if(x!=p.getX()){p.setPos(x,p.getY(),p.getZ());p.setDeltaMovement(0,p.getDeltaMovement().y,p.getDeltaMovement().z);}
 }
 public static boolean canInteract(BlockPos pos){return !active()||(!pending&&TraversalMath.inChart(pos.getX(),chart));}
 /** Prediction is bounded while awaiting a frame; no blanket input reset or camera rebase. */
 public static Vec3 limit(Vec3 motion){
  if(!active())return motion;var p=Minecraft.getInstance().player;
  if(p.isPassenger()||p.isVehicle()){holdAtEdge();return new Vec3(0,motion.y,0);}
  double local=p.getX()-chart*24576.0,next=local+motion.x;
  if(pending&&recovering)return Vec3.ZERO;
  if(pending){double anchor=target==null?(local>=12288?12288:-12288):target.x();double presentedAnchor=target==null?anchor+chart*24576.0:target.x()+chart*24576.0;double x=Math.max(presentedAnchor-1.5,Math.min(presentedAnchor+1.5,p.getX()+motion.x));double y=predictionAnchor==null?p.getY()+motion.y:Math.max(predictionAnchor.y()-1.5,Math.min(predictionAnchor.y()+1.5,p.getY()+motion.y));double z=predictionAnchor==null?p.getZ()+motion.z:Math.max(predictionAnchor.z()-1.5,Math.min(predictionAnchor.z()+1.5,p.getZ()+motion.z));return new Vec3(x-p.getX(),y-p.getY(),z-p.getZ());}
  if(next>=12288||next< -12288){int direction=next>=12288?1:-1;if(!localReady(direction)){reason="HELD_CLIENT_CHUNKS_OR_LIGHT_NOT_READY";holds++;double x=Math.max(-12287.699,Math.min(12287.699,next));return new Vec3(x-local,motion.y,motion.z);}}
  return motion;
 }
 private static boolean localReady(int direction){
  if(owner==null)return false;var p=Minecraft.getInstance().player;int cx=direction>0?(int)(768+chart*1536):(int)(-769+chart*1536),cz=p.chunkPosition().z;
  for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++){var column=aliases.get(ChunkPos.asLong(x,z));if(column!=null&&(column.appliedAt<0||ticks<=column.appliedAt))return false;var c=owner.getChunkSource().getChunk(x,z,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);if(c==null||!owner.getLightEngine().lightOnInColumn(SectionPos.getZeroNode(SectionPos.asLong(x,0,z))))return false;}
  return true;
 }
 public static void request(ServerboundMovePlayerPacket packet){
  if(!active())return;var p=Minecraft.getInstance().player;if(pending)return;if(ticks-requestAt<10){holdAtEdge();return;}
  int direction=packet.getX(p.getX())-chart*24576.0>=12288?1:-1;
  if(!localReady(direction)){holdAtEdge();return;}
  requestAt=ticks;sequence++;pending=true;nativeSeen=false;target=null;deadline=ticks+300;reason="REQUESTED";
  var q=new TraversalMath.Pose(packet.getX(p.getX()),packet.getY(p.getY()),packet.getZ(p.getZ()),packet.getYRot(p.getYRot()),packet.getXRot(p.getXRot()));
  predictionAnchor=q;TraversalNetwork.response(new TraversalNetwork.Response(session,epoch,sequence,1,q,""));
 }
 public static boolean transactionPosition(ClientboundPlayerPositionPacket p){return active()&&pending&&target!=null&&p.relatives().isEmpty()&&p.change().position().distanceToSqr(new Vec3(target.x(),target.y(),target.z()))<1.0e-8;}
 public static boolean recovering(){return recovering;}
 public static void nativeCommitSeen(){nativeSeen=true;}
 public static boolean receive(Packet<?> packet,Runnable normal){
  if(!active()||replaying)return false;
  try{
   if(packet instanceof ClientboundLevelChunkWithLightPacket q&&!canonicalChunk(q.getX()))return true;
   if(packet instanceof ClientboundLightUpdatePacket q&&!canonicalChunk(q.getX()))return true;
   if(packet instanceof ClientboundBlockUpdatePacket q&&!canonicalBlock(q.getPos().getX()))return true;
   if(packet instanceof ClientboundBlockEntityDataPacket q&&!canonicalBlock(q.getPos().getX()))return true;
   if(packet instanceof ClientboundSectionBlocksUpdatePacket q&&!TraversalPackets.canonicalSection(q))return true;
   if(packet instanceof ClientboundForgetLevelChunkPacket q){
    if(!canonicalChunk(q.pos().x))return true;
    int x=TraversalMath.chunkAlias(q.pos().x,Minecraft.getInstance().player.getX());if(aliases.containsKey(ChunkPos.asLong(x,q.pos().z)))return true;
   }
   Packet<?> p=TraversalPackets.incoming(packet);projected++;
   replay(()->{((Packet)p).handle(Minecraft.getInstance().getConnection());});return true;
  }catch(RuntimeException e){fail("NATIVE_PACKET_PROJECTION_FAILED_"+e.getClass().getSimpleName());return true;}
 }
 private static boolean canonicalBlock(int x){return x>=-12288&&x<12288;}
 private static boolean canonicalChunk(int x){return x>=-768&&x<768;}
 public static Packet<?> outbound(Packet<?> p){if(!active())return p;try{return TraversalPackets.outgoing(p);}catch(RuntimeException e){fail("OUTBOUND_PROJECTION_FAILED");return null;}}
 public static boolean previewPlan(PreviewNetwork.Plan p){
  if(!active())return false;
  if(!p.enabled()){if(Objects.equals(previewSession,p.session())&&p.epoch()>=previewEpoch)clearAliases();return true;}
  if(Objects.equals(previewSession,p.session())&&p.epoch()<previewEpoch)return true;
  if(!Objects.equals(previewSession,p.session())){clearAliases();previewSession=p.session();generation++;}
  if(previewEpoch!=p.epoch()){assembly.clear();lastAck=receiving=pendingAck=0;pendingAckSession=null;fragments=0;}previewEpoch=p.epoch();previewRadius=p.radius();allowed=Set.copyOf(p.cells());
  var keep=new HashSet<Long>();for(var cell:allowed)keep.add(ChunkPos.asLong(TraversalMath.chunkAlias(cell.canonicalX(),Minecraft.getInstance().player.getX()),cell.z()));
  for(var key:List.copyOf(aliases.keySet()))if(!keep.contains(key))removeAlias(key);
  report("");return true;
 }
 public static boolean previewPart(PreviewNetwork.Part p){
  if(!active())return false;if(!Objects.equals(previewSession,p.session())||previewEpoch!=p.epoch())return true;
  try{
   var cell=new PreviewPolicy.Cell(p.canonicalX(),p.z(),p.aliasX());if(!allowed.contains(cell))throw new IllegalArgumentException("unrequested native alias");
   receiving=p.transfer();fragments=p.index()+1;byte[] data=assembly.accept(p.transfer(),p.index(),p.count(),p.length(),p.data());if(data==null)return true;
   int x=TraversalMath.chunkAlias(p.canonicalX(),Minecraft.getInstance().player.getX());long key=ChunkPos.asLong(x,p.z());
   // An old preview transfer may arrive after COMMIT: current canonical columns belong to vanilla.
   if(inCurrentCanonical(x)){lastAck=p.transfer();report("");return true;}
   var prior=aliases.get(key);
   if(prior!=null&&prior.revision()>=p.revision()){if(prior.appliedAt>=0&&ticks>prior.appliedAt){lastAck=p.transfer();report("");}return true;}
   long count=bytes-(prior==null?0:prior.bytes())+data.length;if(count>PreviewPolicy.CLIENT_BYTES||aliases.size()>=PreviewPolicy.MAX_CHUNKS&&prior==null)throw new IllegalArgumentException("native alias budget");
   var nativePacket=TraversalPackets.snapshot(data,x);if(nativePacket.getZ()!=p.z())throw new IllegalArgumentException("snapshot Z mismatch");
   var installed=new Column(p.canonicalX(),p.z(),p.revision(),data.length);
   replay(()->Minecraft.getInstance().getConnection().handleLevelChunkWithLight(nativePacket));
   if(owner.getChunkSource().getChunk(x,p.z(),net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false)==null)throw new IllegalArgumentException("native cache rejected alias");
   aliases.put(key,installed);bytes=count;
   var level=owner;level.queueLightUpdate(()->{if(level==owner&&aliases.get(key)==installed){installed.appliedAt=ticks;for(int sy=level.getMinSectionY();sy<=level.getMaxSectionY();sy++)Minecraft.getInstance().levelRenderer.onSectionBecomingNonEmpty(SectionPos.asLong(x,sy,p.z()));if(Minecraft.getInstance().levelRenderer instanceof PreviewHooks.Visibility visibility)visibility.hjPreview$changed();}});
   pendingAck=p.transfer();pendingKey=key;pendingAckEpoch=previewEpoch;pendingAckSession=previewSession;
  }catch(RuntimeException e){assembly.clear();String detail=String.valueOf(e.getMessage());reason="SNAPSHOT_REJECTED:"+e.getClass().getSimpleName()+":"+detail.substring(0,Math.min(100,detail.length()));report(reason);}
  return true;
 }
 private static void report(String error){if(previewSession!=null)PreviewNetwork.report(new PreviewNetwork.Report(previewSession,previewEpoch,true,lastAck,aliases.size(),bytes,projected,meshes,error,generation,receiving,fragments,0,0,0,0,"NATIVE_TRAVERSAL_PROJECTION",0));}
 private static void removeAlias(long key){var removed=aliases.remove(key);if(removed==null)return;bytes-=removed.bytes();if(!inCurrentCanonical(ChunkPos.getX(key))&&owner==Minecraft.getInstance().level&&Minecraft.getInstance().getConnection()!=null)replay(()->Minecraft.getInstance().getConnection().handleForgetLevelChunk(new ClientboundForgetLevelChunkPacket(new ChunkPos(key))));}
 private static void clearAliases(){for(var key:List.copyOf(aliases.keySet()))removeAlias(key);assembly.clear();allowed=Set.of();previewSession=null;previewEpoch=lastAck=receiving=bytes=0;fragments=0;pendingAck=0;pendingAckSession=null;}
 private static void tick(){
  ticks++;var mc=Minecraft.getInstance();if(owner!=null&&(mc.level!=owner||mc.player==null||mc.getConnection()==null)){clear(false);return;}if(!active())return;
  if(pendingAck>0&&pendingAckEpoch==previewEpoch&&Objects.equals(pendingAckSession,previewSession)){var col=aliases.get(pendingKey);if(col!=null&&col.appliedAt>=0&&ticks>col.appliedAt&&owner.getLightEngine().lightOnInColumn(SectionPos.getZeroNode(SectionPos.asLong(ChunkPos.getX(pendingKey),0,ChunkPos.getZ(pendingKey))))){lastAck=pendingAck;pendingAck=0;report("");}}
  if(pending&&ticks>=deadline){fail("FRAME_ACK_TIMEOUT");return;}
  if(pending&&nativeSeen){answer(2,"");}
  if(ticks%40==0&&previewSession!=null)report("");
 }
 public static void respawn(){clear(false);}
 public static void clear(boolean unload){if(unload)clearAliases();else{aliases.clear();assembly.clear();}enabled=pending=nativeSeen=recovering=false;owner=null;session=previewSession=null;chart=epoch=previewEpoch=lastAck=receiving=bytes=sequence=pendingAck=0;pendingAckSession=null;allowed=Set.of();target=predictionAnchor=null;reason="OFF";}
 public static void fail(String error){reason=error;if(active()){answer(3,error);Minecraft.getInstance().getConnection().getConnection().disconnect(net.minecraft.network.chat.Component.literal("HJ experimental traversal: "+error+". Reconnect at canonical coordinates."));}}
 public static void mesh(long node){if(active()&&aliases.containsKey(ChunkPos.asLong(SectionPos.x(node),SectionPos.z(node))))meshes++;}
 public static Map<String,Object> observations(){return Map.of("active",active(),"chart",chart,"epoch",epoch,"crossings",crossings,"commits",commits,"holds",holds,"pending",pending,"aliases",aliases.size(),"encoded_bytes",bytes,"state",reason);}
 private TraversalClient(){}
}
