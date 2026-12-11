package org.humanjourney.core.wrap.completion;
import java.util.concurrent.*;import net.minecraft.server.level.ChunkResult;import net.minecraft.world.level.chunk.ChunkAccess;import net.minecraft.world.level.chunk.status.ChunkStatus;
public interface CompletionSource{
 CompletableFuture<ChunkResult<ChunkAccess>> hjCompletion$request(int x,int z,ChunkStatus status,boolean create);
}
