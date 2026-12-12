package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Invoker;import net.minecraft.server.level.ServerChunkCache;
@Mixin(ServerChunkCache.class)
public interface CompletionChunkMixin extends CompletionSource{
 @Invoker("runDistanceManagerUpdates") boolean hjCompletion$refreshHolders();
 @Invoker("getChunkFutureMainThread") java.util.concurrent.CompletableFuture<net.minecraft.server.level.ChunkResult<net.minecraft.world.level.chunk.ChunkAccess>> hjCompletion$request(int x,int z,net.minecraft.world.level.chunk.status.ChunkStatus status,boolean create);
}
