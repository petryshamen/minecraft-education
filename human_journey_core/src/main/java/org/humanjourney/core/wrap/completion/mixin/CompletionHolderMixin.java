package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;import net.minecraft.server.level.*;import java.util.concurrent.atomic.AtomicReference;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Accessor;import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(GenerationChunkHolder.class)
public abstract class CompletionHolderMixin implements CompletionHooks.Holder{
 @Invoker("getTicketLevel") public abstract int hjCompletion$ticketLevel();
 @Accessor("task") public abstract AtomicReference<ChunkGenerationTask> hjCompletion$task();
 public boolean hjCompletion$idle(){return hjCompletion$task().get()==null;}
}
