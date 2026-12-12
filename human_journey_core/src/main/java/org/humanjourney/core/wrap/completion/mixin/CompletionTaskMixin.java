package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;
import net.minecraft.server.level.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.ChunkStatus;import net.minecraft.util.StaticCache2D;
@Mixin(ChunkGenerationTask.class)
public abstract class CompletionTaskMixin implements CompletionHooks.Task{
 @Redirect(method="create",at=@At(value="INVOKE",target="Lnet/minecraft/util/StaticCache2D;create(IIILnet/minecraft/util/StaticCache2D$Initializer;)Lnet/minecraft/util/StaticCache2D;"))
 private static StaticCache2D<GenerationChunkHolder> hjCompletion$cache(int x,int z,int radius,StaticCache2D.Initializer<GenerationChunkHolder> original,GeneratingChunkMap map,ChunkStatus status,ChunkPos target){
  return CompletionServer.generationCache(x,z,radius,original,map,status,target);
 }
}
