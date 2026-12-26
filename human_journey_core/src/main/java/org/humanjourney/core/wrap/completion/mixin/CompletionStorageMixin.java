package org.humanjourney.core.wrap.completion.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.level.chunk.storage.ChunkStorage;import net.minecraft.world.level.ChunkPos;import net.minecraft.nbt.CompoundTag;import java.util.function.Supplier;import java.util.concurrent.CompletableFuture;import org.humanjourney.core.wrap.completion.*;
@Mixin(ChunkStorage.class)
public abstract class CompletionStorageMixin implements CompletionHooks.Storage{
 @Inject(method="write",at=@At("HEAD"))
 private void invalidate(ChunkPos p,Supplier<CompoundTag> tag,CallbackInfoReturnable<CompletableFuture<Void>> ci){CompletionProofs.invalidate(p);}
 @Inject(method="write",at=@At("RETURN"))
 private void submitted(ChunkPos p,Supplier<CompoundTag> tag,CallbackInfoReturnable<CompletableFuture<Void>> ci){CompletionProofs.invalidate(p);var pending=ci.getReturnValue();if(pending!=null)pending.whenComplete((v,error)->CompletionProofs.invalidate(p));}
}
