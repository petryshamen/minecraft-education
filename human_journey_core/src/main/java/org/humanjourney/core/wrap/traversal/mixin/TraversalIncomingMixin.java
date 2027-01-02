package org.humanjourney.core.wrap.traversal.mixin;
import net.minecraft.client.multiplayer.ClientPacketListener;import net.minecraft.network.protocol.game.*;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.traversal.client.TraversalClient;
@Mixin(ClientPacketListener.class)
public abstract class TraversalIncomingMixin implements TraversalHooks.Incoming{
 @Inject(method="handleLevelChunkWithLight",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleLevelChunkWithLight(ClientboundLevelChunkWithLightPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleLightUpdatePacket",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleLightUpdatePacket(ClientboundLightUpdatePacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleSetChunkCacheCenter",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleSetChunkCacheCenter(ClientboundSetChunkCacheCenterPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleForgetLevelChunk",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleForgetLevelChunk(ClientboundForgetLevelChunkPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleBlockUpdate",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleBlockUpdate(ClientboundBlockUpdatePacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleChunkBlocksUpdate",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleChunkBlocksUpdate(ClientboundSectionBlocksUpdatePacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleBlockEntityData",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleBlockEntityData(ClientboundBlockEntityDataPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleMovePlayer",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleMovePlayer(ClientboundPlayerPositionPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}
 @Inject(method="handleRespawn",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER))
 private void hjTraversal$respawn(ClientboundRespawnPacket packet,CallbackInfo ci){TraversalClient.respawn();}
 @Inject(method="handleSoundEvent",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleSoundEvent(ClientboundSoundPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}

 @Inject(method="handleLevelEvent",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleLevelEvent(ClientboundLevelEventPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}

 @Inject(method="handleBlockEvent",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleBlockEvent(ClientboundBlockEventPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}

 @Inject(method="handleBlockDestruction",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjTraversal$handleBlockDestruction(ClientboundBlockDestructionPacket packet,CallbackInfo ci){if(TraversalClient.receive(packet,()->{}))ci.cancel();}

}
