package org.humanjourney.core.wrap.safety;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;
public interface EarthAccess {
 java.util.concurrent.CompletableFuture<net.minecraft.server.level.ChunkResult<net.minecraft.world.level.chunk.LevelChunk>> hjCompletion$promote(net.minecraft.server.level.ChunkHolder holder);
 boolean hjCompletion$idle(java.util.Collection<ChunkPos> positions);
 boolean hjCompletion$holdersReady(java.util.Collection<ChunkPos> positions);
 net.minecraft.world.level.chunk.ChunkAccess hjCompletion$present(ChunkPos p,net.minecraft.world.level.chunk.status.ChunkStatus status);
 ServerLevel hjEarth$level();
 boolean hjEarth$flush(net.minecraft.world.entity.Entity entity);
 boolean hjEarth$paired(net.minecraft.world.entity.Entity entity,net.minecraft.server.level.ServerPlayer player);
 boolean hjEarth$tracked(net.minecraft.server.level.ServerPlayer player,int x,int z);
 java.util.concurrent.Executor hjEarth$executor();
 CompletableFuture<Optional<CompoundTag>> hjEarth$read(ChunkPos pos);
}
