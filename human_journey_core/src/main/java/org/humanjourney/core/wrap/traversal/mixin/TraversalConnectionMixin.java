package org.humanjourney.core.wrap.traversal.mixin;
import net.minecraft.network.Connection;import net.minecraft.network.protocol.*;import io.netty.channel.ChannelFutureListener;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.traversal.client.TraversalClient;
@Mixin(Connection.class)
public abstract class TraversalConnectionMixin implements TraversalHooks.Outgoing{
 @Unique private boolean hjTraversal$sending;
 @Inject(method="send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",at=@At("HEAD"),cancellable=true)
 private void hjTraversal$send(Packet<?> packet,ChannelFutureListener listener,boolean flush,CallbackInfo ci){
  var self=(Connection)(Object)this;if(hjTraversal$sending||self.getReceiving()!=PacketFlow.CLIENTBOUND||!TraversalClient.active())return;
  Packet<?> projected=TraversalClient.outbound(packet);if(projected==null){ci.cancel();return;}if(projected==packet)return;
  hjTraversal$sending=true;try{self.send(projected,listener,flush);}finally{hjTraversal$sending=false;}ci.cancel();
 }
}
