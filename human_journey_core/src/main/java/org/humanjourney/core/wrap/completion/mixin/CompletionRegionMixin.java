package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.level.WorldGenRegion;import net.minecraft.core.BlockPos;import net.minecraft.world.level.block.state.BlockState;
@Mixin(WorldGenRegion.class)
public abstract class CompletionRegionMixin implements CompletionHooks.Region{
 @Inject(method="setBlock",at=@At("HEAD"))
 private void audit(BlockPos pos,BlockState state,int flags,int depth,CallbackInfoReturnable<Boolean> ci){CompletionServer.worldgenWrite(((WorldGenRegion)(Object)this).getLevel(),pos);}
}
