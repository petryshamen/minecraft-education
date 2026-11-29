package org.humanjourney.core.wrap.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.humanjourney.core.wrap.safety.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Canonical reads are wholly native. Only writes outside approved Earth are refused. */
@Mixin(Level.class)
public abstract class EarthLevelMixin implements BoundaryHooks.LevelReads {
 @Inject(method="setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",at=@At("HEAD"),cancellable=true)
 private void hjEarth$writeBlock(BlockPos pos,BlockState state,int flags,int depth,CallbackInfoReturnable<Boolean> ci){if((Object)this instanceof ServerLevel level&&EarthProtection.active(level)&&!SafetyPolicy.chunkInside(pos.getX()>>4,pos.getZ()>>4)){ExtentDiagnostics.blockedWrite(pos);ci.setReturnValue(false);}}
}
