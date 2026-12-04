package org.humanjourney.core.wrap.mixin;
import net.minecraft.server.network.PlayerChunkSender;import org.humanjourney.core.wrap.WrapChunkSender;import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerChunkSender.class)
public abstract class WrapChunkSenderMixin implements WrapChunkSender {
 @Shadow private int unacknowledgedBatches;@Unique private long hjWrap$acked;
 public long hjWrap$ackedBatches(){return hjWrap$acked;}public int hjWrap$unackedBatches(){return Math.max(0,unacknowledgedBatches);}
 @Inject(method="onChunkBatchReceivedByClient",at=@At("HEAD")) private void hjWrap$ack(float rate,CallbackInfo ci){if(unacknowledgedBatches>0)hjWrap$acked++;}
}
