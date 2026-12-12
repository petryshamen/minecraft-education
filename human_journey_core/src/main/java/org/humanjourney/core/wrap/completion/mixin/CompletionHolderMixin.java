package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;import net.minecraft.server.level.*;import java.util.concurrent.atomic.AtomicReference;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Accessor;import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(GenerationChunkHolder.class)
public interface CompletionHolderMixin extends CompletionHooks.Holder{
 @Invoker("getTicketLevel") int hjCompletion$ticketLevel();
 @Accessor("task") AtomicReference<ChunkGenerationTask> hjCompletion$task();
 default boolean hjCompletion$idle(){return hjCompletion$task().get()==null;}
}
