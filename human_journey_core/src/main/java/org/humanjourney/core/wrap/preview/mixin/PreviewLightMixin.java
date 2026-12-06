package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.network.protocol.game.*;import net.minecraft.world.level.chunk.LevelChunk;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Invoker;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
public abstract class PreviewLightMixin implements PreviewHooks.Listener,PreviewLightAccess{
 @Invoker("applyLightData") public abstract void hjPreview$light(int x,int z,ClientboundLightUpdatePacketData data,boolean dirty);
 @Invoker("enableChunkLight") public abstract void hjPreview$enable(LevelChunk chunk,int x,int z);
 @Inject(method="handleLevelChunkWithLight",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjPreview$ignorePadding(ClientboundLevelChunkWithLightPacket p,CallbackInfo ci){if(PreviewClient.owns(p.getX(),p.getZ()))ci.cancel();}
 @Inject(method="handleLightUpdatePacket",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjPreview$ignorePaddingLight(ClientboundLightUpdatePacket p,CallbackInfo ci){if(PreviewClient.owns(p.getX(),p.getZ()))ci.cancel();}
 @Inject(method="handleForgetLevelChunk",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hjPreview$keepAlias(ClientboundForgetLevelChunkPacket p,CallbackInfo ci){if(PreviewClient.owns(p.pos().x,p.pos().z))ci.cancel();}
}
