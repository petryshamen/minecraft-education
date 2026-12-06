package org.humanjourney.core.wrap.preview.mixin;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.multiplayer.ClientChunkCache.class)
public abstract class PreviewEmptyMixin implements PreviewHooks.EmptySections{
 @Inject(method="getLoadedEmptySections",at=@At("RETURN"),cancellable=true)
 private void hjPreview$empty(CallbackInfoReturnable<LongOpenHashSet> ci){ci.setReturnValue(PreviewClient.emptySections(ci.getReturnValue()));}
}
