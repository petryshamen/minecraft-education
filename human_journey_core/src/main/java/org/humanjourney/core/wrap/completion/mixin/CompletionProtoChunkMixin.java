package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.*;import net.minecraft.core.BlockPos;import net.minecraft.world.level.block.state.BlockState;
@Mixin(ProtoChunk.class)
public abstract class CompletionProtoChunkMixin{
 @Inject(method="setBlockState",at=@At("HEAD"),cancellable=true)
 private void guard(BlockPos pos,BlockState state,int flags,CallbackInfoReturnable<BlockState> ci){if(CompletionServer.refuseNativeWrite((ChunkAccess)(Object)this,pos,state))ci.setReturnValue(null);}
 @Redirect(method="setBlockState",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
 private BlockState audit(LevelChunkSection section,int x,int y,int z,BlockState state,BlockPos requested,BlockState input,int flags){
  var c=(ChunkAccess)(Object)this;var raw=requested.immutable();var canonical=new BlockPos(c.getPos().getMinBlockX()+x,raw.getY(),c.getPos().getMinBlockZ()+z);
  var old=section.setBlockState(x,y,z,state);CompletionServer.observeStorageChange(c,raw,canonical,old,section.getBlockState(x,y,z));return old;
 }
}
