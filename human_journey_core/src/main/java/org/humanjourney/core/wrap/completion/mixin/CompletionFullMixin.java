package org.humanjourney.core.wrap.completion.mixin;
import java.util.concurrent.*;import java.util.function.Supplier;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import net.minecraft.world.level.chunk.status.ChunkStatusTasks;import org.humanjourney.core.wrap.completion.CompletionServer;
@Mixin(ChunkStatusTasks.class)
public abstract class CompletionFullMixin implements org.humanjourney.core.wrap.completion.CompletionHooks.Full{
 @Redirect(method="full",at=@At(value="INVOKE",target="Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
 private static <T>CompletableFuture<T> owned(Supplier<T> action,Executor executor){Object token=CompletionServer.nativeToken();return CompletableFuture.supplyAsync(()->CompletionServer.inNativeScope(token,action),executor);}
}
