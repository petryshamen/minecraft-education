package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.chunk.ChunkAccess;import net.minecraft.util.StaticCache2D;import java.util.concurrent.CompletableFuture;
@Mixin(ChunkStep.class)
public abstract class StepMixin{
 @Inject(method="apply",at=@At("HEAD"))
 private void guard(WorldGenContext context,StaticCache2D<?> cache,ChunkAccess chunk,CallbackInfoReturnable<CompletableFuture<ChunkAccess>> ci){org.humanjourney.lab.Lab.guard(context,(ChunkStep)(Object)this,chunk);}
}
