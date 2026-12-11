package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.CompletionServer;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.*;import net.minecraft.core.BlockPos;import net.minecraft.world.level.block.state.BlockState;
@Mixin(ProtoChunk.class)
public abstract class CompletionProtoChunkMixin{
 @Inject(method="setBlockState",at=@At("RETURN"))
 private void audit(BlockPos pos,BlockState state,int flags,CallbackInfoReturnable<BlockState> ci){CompletionServer.observeStateChange((ChunkAccess)(Object)this,pos,ci.getReturnValue(),state);}
}
