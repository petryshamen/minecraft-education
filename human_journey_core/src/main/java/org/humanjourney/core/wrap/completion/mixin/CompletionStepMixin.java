package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.chunk.ChunkAccess;import net.minecraft.util.StaticCache2D;import java.util.concurrent.CompletableFuture;
@Mixin(ChunkStep.class)
public abstract class CompletionStepMixin implements CompletionHooks.Step{
 @Inject(method="apply",at=@At("HEAD"),cancellable=true)
 private void enter(WorldGenContext ctx,StaticCache2D<?> cache,ChunkAccess chunk,CallbackInfoReturnable<CompletableFuture<ChunkAccess>> ci){String error=CompletionServer.guard(ctx,(ChunkStep)(Object)this,cache,chunk);if(!error.isEmpty())ci.setReturnValue(CompletableFuture.failedFuture(new IllegalStateException(error)));}
 @Inject(method="apply",at=@At("RETURN"))
 private void leave(WorldGenContext ctx,StaticCache2D<?> cache,ChunkAccess chunk,CallbackInfoReturnable<CompletableFuture<ChunkAccess>> ci){CompletionServer.leaveStep();}
}
