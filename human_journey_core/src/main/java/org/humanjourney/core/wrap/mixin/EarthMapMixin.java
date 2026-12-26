package org.humanjourney.core.wrap.mixin;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.humanjourney.core.wrap.safety.*;
import org.spongepowered.asm.mixin.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.chunk.status.*;
import net.minecraft.util.StaticCache2D;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ChunkMap.class)
public abstract class EarthMapMixin implements EarthAccess {
 @Shadow @Final private ServerLevel level;
 @Shadow protected abstract ChunkHolder getUpdatingChunkIfPresent(long key);
 public boolean hjCompletion$idle(java.util.Collection<ChunkPos> positions){for(var p:positions){var h=getUpdatingChunkIfPresent(p.toLong());if(h!=null&&!((org.humanjourney.core.wrap.completion.CompletionHooks.Holder)h).hjCompletion$idle())return false;}return true;}
 public boolean hjCompletion$holdersReady(java.util.Collection<ChunkPos> positions){for(var p:positions)if(getUpdatingChunkIfPresent(p.toLong())==null)return false;return true;}
 @Shadow protected abstract ChunkHolder getVisibleChunkIfPresent(long key);
 public ChunkAccess hjCompletion$present(ChunkPos p,ChunkStatus status){var h=getVisibleChunkIfPresent(p.toLong());return h==null?null:h.getChunkIfPresentUnchecked(status);}
 @org.spongepowered.asm.mixin.gen.Invoker("prepareAccessibleChunk") public abstract java.util.concurrent.CompletableFuture<ChunkResult<LevelChunk>> hjCompletion$promote(ChunkHolder holder);
 @Inject(method="prepareAccessibleChunk",at=@At("HEAD"),cancellable=true)
 private void hjCompletion$deferPromotion(ChunkHolder holder,CallbackInfoReturnable<java.util.concurrent.CompletableFuture<ChunkResult<LevelChunk>>> ci){
  var deferred=org.humanjourney.core.wrap.completion.CompletionServer.deferPromotion(level,holder);
  if(deferred!=null)ci.setReturnValue(deferred);
 }
 @Redirect(method="getChunkRangeFuture",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ChunkMap;getUpdatingChunkIfPresent(J)Lnet/minecraft/server/level/ChunkHolder;"))
 private ChunkHolder hjCompletion$range(ChunkMap self,long key,ChunkHolder center,int radius,java.util.function.IntFunction<ChunkStatus> status){
  var pos=new ChunkPos(key);
  if(org.humanjourney.core.wrap.completion.CompletionServer.wrapRange(level,center.getPos(),radius))pos=org.humanjourney.core.wrap.completion.CompletionPlan.canonical(pos.x,pos.z);
  return getUpdatingChunkIfPresent(pos.toLong());
 }
 @Shadow @Final private it.unimi.dsi.fastutil.ints.Int2ObjectMap<?> entityMap;
 public boolean hjEarth$flush(net.minecraft.world.entity.Entity entity){Object entry=entityMap.get(entity.getId());if(entry instanceof BoundaryHooks.Tracker tracker){tracker.hjWrap$flush();return true;}return false;}
 public boolean hjEarth$paired(net.minecraft.world.entity.Entity entity,ServerPlayer player){Object entry=entityMap.get(entity.getId());return entry instanceof BoundaryHooks.Tracker tracker&&tracker.hjWrap$paired(player);}
 @Shadow @Final private net.minecraft.util.thread.BlockableEventLoop<Runnable> mainThreadExecutor;
 @Shadow private CompletableFuture<Optional<CompoundTag>> readChunk(ChunkPos pos){throw new AssertionError();}
 @org.spongepowered.asm.mixin.gen.Invoker("isChunkTracked") public abstract boolean hjEarth$tracked(ServerPlayer player,int x,int z);
 public ServerLevel hjEarth$level(){return level;}
 public java.util.concurrent.Executor hjEarth$executor(){return mainThreadExecutor;}
 public CompletableFuture<Optional<CompoundTag>> hjEarth$read(ChunkPos pos){return readChunk(pos);}
 @Inject(method="applyStep",at=@At("HEAD"),cancellable=true)
 private void hjEarth$padding(GenerationChunkHolder holder,ChunkStep step,StaticCache2D<GenerationChunkHolder> cache,CallbackInfoReturnable<CompletableFuture<ChunkAccess>> ci){
  if(!EarthProtection.active(level))return;
  var pos=holder.getPos();
  if(SafetyPolicy.chunkInside(pos.x,pos.z)){ExtentDiagnostics.nativeStep(pos,step);return;}
  org.humanjourney.core.wrap.completion.CompletionProofs.outsideStep(step.targetStatus()!=ChunkStatus.EMPTY);
  if(step.targetStatus()==ChunkStatus.EMPTY){
   ExtentDiagnostics.padding(pos,step);
   var empty=new EmptyLevelChunk(level,pos,level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).getOrThrow(net.minecraft.world.level.biome.Biomes.THE_VOID));
   ci.setReturnValue(CompletableFuture.completedFuture(new ImposterProtoChunk(empty,false)));
  }
 }
 @Inject(method="readChunk",at=@At("RETURN"))
 private void hjEarth$observeDisk(ChunkPos pos,CallbackInfoReturnable<CompletableFuture<Optional<CompoundTag>>> ci){if(EarthProtection.active(level))ci.getReturnValue().whenComplete((tag,error)->ExtentDiagnostics.disk(pos,tag,error));}
 @Inject(method="save",at=@At("HEAD"),cancellable=true)
 private void hjEarth$noPlaceholderWrites(ChunkAccess chunk,CallbackInfoReturnable<Boolean> ci){if(EarthProtection.active(level)&&!SafetyPolicy.chunkInside(chunk.getPos().x,chunk.getPos().z)){if(chunk instanceof EmptyLevelChunk||(chunk instanceof ImposterProtoChunk proxy&&proxy.getWrapped() instanceof EmptyLevelChunk))chunk.tryMarkSaved();ExtentDiagnostics.blockedSave(chunk.getPos());ci.setReturnValue(false);}}
}
