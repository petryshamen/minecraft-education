package org.humanjourney.core.wrap.traversal.client;
import java.util.*;import java.util.function.Consumer;
import io.netty.buffer.Unpooled;import net.minecraft.network.*;import net.minecraft.network.codec.StreamCodec;import net.minecraft.network.protocol.Packet;import net.minecraft.network.protocol.game.*;import net.minecraft.world.entity.*;import net.minecraft.world.phys.*;import net.minecraft.core.*;
import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.traversal.*;
/** Native codec projection, pinned to 1.21.8. Canonical server objects are never mutated. */
public final class TraversalPackets{
 private static int chunk(int x){return TraversalMath.chunkAlias(x,net.minecraft.client.Minecraft.getInstance().player.getX());}
 private static BlockPos position(BlockPos p){return new BlockPos(TraversalMath.blockAlias(p.getX(),net.minecraft.client.Minecraft.getInstance().player.getX()),p.getY(),p.getZ());}
 private static <T> T edit(T packet,StreamCodec<? super RegistryFriendlyByteBuf,T> codec,Consumer<RegistryFriendlyByteBuf> edit){
  var level=net.minecraft.client.Minecraft.getInstance().level;var b=new RegistryFriendlyByteBuf(Unpooled.buffer(8192,PreviewPolicy.MAX_PACKET+1),level.registryAccess());
  try{codec.encode(b,packet);edit.accept(b);b.readerIndex(0);T result=codec.decode(b);if(b.isReadable())throw new IllegalArgumentException("projected packet trailing data");return result;}finally{b.release();}
 }
 public static boolean canonicalSection(ClientboundSectionBlocksUpdatePacket packet){
  var b=new RegistryFriendlyByteBuf(Unpooled.buffer(),net.minecraft.client.Minecraft.getInstance().level.registryAccess());
  try{ClientboundSectionBlocksUpdatePacket.STREAM_CODEC.encode(b,packet);int x=SectionPos.x(b.getLong(0));return x>=-768&&x<768;}finally{b.release();}
 }
 public static ClientboundLevelChunkWithLightPacket snapshot(byte[] data,int x){
  var level=net.minecraft.client.Minecraft.getInstance().level;byte[] copy=data.clone();io.netty.buffer.ByteBuf b=Unpooled.wrappedBuffer(copy);try{b.setInt(0,x);}finally{b.release();}return PreviewPackets.decode(copy,level.registryAccess());
 }
 public static Packet<?> incoming(Packet<?> p){
  if(p instanceof ClientboundLevelChunkWithLightPacket q)return edit(q,ClientboundLevelChunkWithLightPacket.STREAM_CODEC,b->b.setInt(0,chunk(q.getX())));
  if(p instanceof ClientboundSetChunkCacheCenterPacket q)return new ClientboundSetChunkCacheCenterPacket(chunk(q.getX()),q.getZ());
  if(p instanceof ClientboundForgetLevelChunkPacket q)return new ClientboundForgetLevelChunkPacket(new net.minecraft.world.level.ChunkPos(chunk(q.pos().x),q.pos().z));
  if(p instanceof ClientboundBlockUpdatePacket q)return new ClientboundBlockUpdatePacket(position(q.getPos()),q.getBlockState());
  if(p instanceof ClientboundBlockEntityDataPacket q)return edit(q,ClientboundBlockEntityDataPacket.STREAM_CODEC,b->b.setLong(0,position(q.getPos()).asLong()));
  if(p instanceof ClientboundSectionBlocksUpdatePacket q)return edit(q,ClientboundSectionBlocksUpdatePacket.STREAM_CODEC,b->{long value=b.getLong(0);b.setLong(0,SectionPos.asLong(chunk(SectionPos.x(value)),SectionPos.y(value),SectionPos.z(value)));});
  if(p instanceof ClientboundLightUpdatePacket q){
   var a=new RegistryFriendlyByteBuf(Unpooled.buffer(),net.minecraft.client.Minecraft.getInstance().level.registryAccess());var b=new RegistryFriendlyByteBuf(Unpooled.buffer(),net.minecraft.client.Minecraft.getInstance().level.registryAccess());
   try{ClientboundLightUpdatePacket.STREAM_CODEC.encode(a,q);a.readVarInt();int z=a.readVarInt();b.writeVarInt(chunk(q.getX()));b.writeVarInt(z);b.writeBytes(a);return ClientboundLightUpdatePacket.STREAM_CODEC.decode(b);}finally{a.release();b.release();}
  }
  if(p instanceof ClientboundSoundPacket q)return new ClientboundSoundPacket(q.getSound(),q.getSource(),org.humanjourney.core.wrap.virtual.CoordinateSpace.EARTH.nearest(TraversalMath.canonical(q.getX()),net.minecraft.client.Minecraft.getInstance().player.getX()),q.getY(),q.getZ(),q.getVolume(),q.getPitch(),q.getSeed());
  if(p instanceof ClientboundLevelEventPacket q)return new ClientboundLevelEventPacket(q.getType(),position(q.getPos()),q.getData(),q.isGlobalEvent());
  if(p instanceof ClientboundBlockEventPacket q)return new ClientboundBlockEventPacket(position(q.getPos()),q.getBlock(),q.getB0(),q.getB1());
  if(p instanceof ClientboundBlockDestructionPacket q)return new ClientboundBlockDestructionPacket(q.getId(),position(q.getPos()),q.getProgress());
  if(p instanceof ClientboundPlayerPositionPacket q){
   var v=q.change();double x=q.relatives().contains(Relative.X)?v.position().x:TraversalMath.canonical(v.position().x)+TraversalClient.chart()*24576.0;
   Vec3 pos=new Vec3(x,v.position().y,v.position().z);float yaw=v.yRot(),pitch=v.xRot();Vec3 motion=v.deltaMovement();
   if(TraversalClient.transactionPosition(q)){var player=net.minecraft.client.Minecraft.getInstance().player;
    if(!TraversalClient.recovering()&&player.position().distanceToSqr(pos)<=4){pos=player.position();yaw=player.getYRot();pitch=player.getXRot();motion=player.getDeltaMovement();}
    TraversalClient.nativeCommitSeen();
   }
   return new ClientboundPlayerPositionPacket(q.id(),new PositionMoveRotation(pos,motion,yaw,pitch),q.relatives());
  }
  return p;
 }
 public static Packet<?> outgoing(Packet<?> p){
  var mc=net.minecraft.client.Minecraft.getInstance();var player=mc.player;if(player==null)return p;
  if(p instanceof ServerboundMovePlayerPacket q){
   if(!q.hasPosition())return p;
   double x=q.getX(player.getX());if(!TraversalMath.inChart(x,TraversalClient.chart())){TraversalClient.request(q);return null;}
   if(TraversalClient.chart()==0)return p;
   return new ServerboundMovePlayerPacket.PosRot(x-TraversalClient.chart()*24576.0,q.getY(player.getY()),q.getZ(player.getZ()),q.getYRot(player.getYRot()),q.getXRot(player.getXRot()),q.isOnGround(),q.horizontalCollision());
  }
  if(p instanceof ServerboundPlayerActionPacket q){
   if(q.getAction()!=ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK&&q.getAction()!=ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK&&q.getAction()!=ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK)return p;
   if(!TraversalClient.canInteract(q.getPos()))return null;
   return new ServerboundPlayerActionPacket(q.getAction(),new BlockPos(TraversalMath.canonicalBlock(q.getPos().getX()),q.getPos().getY(),q.getPos().getZ()),q.getDirection(),q.getSequence());
  }
  if(p instanceof ServerboundUseItemOnPacket q){
   var hit=q.getHitResult();if(!TraversalClient.canInteract(hit.getBlockPos()))return null;
   var at=hit.getLocation();double dx=TraversalClient.chart()*24576.0;var original=hit.getBlockPos();
   return new ServerboundUseItemOnPacket(q.getHand(),new BlockHitResult(new Vec3(at.x-dx,at.y,at.z),hit.getDirection(),new BlockPos(TraversalMath.canonicalBlock(original.getX()),original.getY(),original.getZ()),hit.isInside(),hit.isWorldBorderHit()),q.getSequence());
  }
  if(p instanceof ServerboundInteractPacket||p instanceof ServerboundMoveVehiclePacket)return null;
  return p;
 }
 private TraversalPackets(){}
}
