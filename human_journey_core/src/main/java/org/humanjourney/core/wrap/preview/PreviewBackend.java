package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;
import net.minecraft.server.level.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.chunk.LevelChunk;import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.humanjourney.core.wrap.safety.*;
/** Loading-only tickets. Every native dependency is proven before any ticket is added. */
public final class PreviewBackend implements PreviewPool.Backend{
 private static final net.minecraftforge.registries.DeferredRegister<TicketType> TYPES=net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TICKET_TYPE,"human_journey_core");
 private static final net.minecraftforge.registries.RegistryObject<TicketType> TYPE=TYPES.register("seam_preview",()->new TicketType(0,false,TicketType.TicketUse.LOADING));
 public static void register(net.minecraftforge.eventbus.api.bus.BusGroup group){TYPES.register(group);}
 private static final java.util.concurrent.Semaphore READS=new java.util.concurrent.Semaphore(PreviewPolicy.MAX_PROOFS);
 private static final class EmptySourceColumn extends IllegalStateException{}
 private final ServerLevel level;private final Set<PreviewPool.Key> held=new HashSet<>();
 public PreviewBackend(ServerLevel level){this.level=level;}
 public static Map<ChunkPos,ChunkStatus> requirements(ChunkPos target){
  var result=new LinkedHashMap<ChunkPos,ChunkStatus>();var deps=ChunkPyramid.LOADING_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies();
  if(!SafetyPolicy.chunkInside(target.x,target.z))throw new IllegalArgumentException("noncanonical preview target");
  result.put(target,ChunkStatus.FULL);
  for(int x=target.x-deps.getRadius();x<=target.x+deps.getRadius();x++)for(int z=target.z-deps.getRadius();z<=target.z+deps.getRadius();z++)if(SafetyPolicy.chunkInside(x,z)){var need=deps.get(Math.max(Math.abs(x-target.x),Math.abs(z-target.z)));result.merge(new ChunkPos(x,z),need,(a,b)->a.isAfter(b)?a:b);}
  return result;
 }
 public CompletableFuture<String> prove(PreviewPool.Key key){
  String unsafe=org.humanjourney.core.wrap.completion.CompletionServer.previewFailure(new ChunkPos(key.x(),key.z()));if(!unsafe.isEmpty())return CompletableFuture.completedFuture(unsafe);
  String blocked=org.humanjourney.core.wrap.completion.CompletionProofs.failure(level,new ChunkPos(key.x(),key.z()));if(!blocked.isEmpty())return CompletableFuture.completedFuture(blocked);
  var result=new CompletableFuture<String>();
  var first=proveExisting(key);result.whenComplete((v,e)->{if(result.isCancelled())first.cancel(false);});
  first.whenComplete((error,failure)->{
   if(result.isDone())return;if(failure!=null){result.completeExceptionally(failure);return;}
   if(!error.contains("INCOMPLETE")||!org.humanjourney.core.wrap.completion.CompletionServer.accepts(level)){result.complete(error);return;}
   var prep=org.humanjourney.core.wrap.completion.CompletionServer.request(level,new ChunkPos(key.x(),key.z()));
   result.whenComplete((v,e)->{if(result.isCancelled())prep.cancel(false);});
   prep.whenComplete((answer,e)->{if(result.isDone())return;if(e!=null){result.completeExceptionally(e);return;}if(!answer.isEmpty()){result.complete(answer);return;}var fresh=proveExisting(key);result.whenComplete((v,x)->{if(result.isCancelled())fresh.cancel(false);});fresh.whenComplete((v,x)->{if(x!=null)result.completeExceptionally(x);else result.complete(v);});});
  });result.thenAccept(error->{if(!error.isEmpty())org.humanjourney.core.wrap.completion.CompletionProofs.remember(level,new ChunkPos(key.x(),key.z()),error);});return result;
 }
 public boolean failureCurrent(PreviewPool.Key key,String error){if(error.contains("UNSAFE")||error.contains("NATIVE_WRITE_REFUSED"))return true;return !org.humanjourney.core.wrap.completion.CompletionProofs.failure(level,new ChunkPos(key.x(),key.z())).isEmpty();}
 public boolean preparing(PreviewPool.Key key){return org.humanjourney.core.wrap.completion.CompletionServer.waiting(new ChunkPos(key.x(),key.z()));}
 private CompletableFuture<String> proveExisting(PreviewPool.Key key){
  if(!EarthProtection.active(level)||!EarthProtection.ready())return CompletableFuture.completedFuture("PROTECTION_NOT_READY");
  if(!(level.getChunkSource().chunkMap instanceof EarthAccess access))return CompletableFuture.completedFuture("NATIVE_STORAGE_BRIDGE_MISSING");
  CompletableFuture<String> result=new CompletableFuture<>();
  CompletableFuture<String> chain=CompletableFuture.completedFuture("");
  for(var r:requirements(new ChunkPos(key.x(),key.z())).entrySet())chain=chain.thenCompose(error->{
   if(result.isDone())return CompletableFuture.completedFuture("PROOF_CANCELLED");
   if(!error.isEmpty())return CompletableFuture.completedFuture(error);
   if(org.humanjourney.core.wrap.completion.CompletionServer.accepts(level)&&access.hjCompletion$present(r.getKey(),r.getValue())!=null)return CompletableFuture.completedFuture("");
   if(!READS.tryAcquire())return CompletableFuture.completedFuture("GLOBAL_STORAGE_READ_BUDGET");
   try{return EarthProtection.inspect(access,r.getKey(),r.getValue()).whenComplete((proof,failure)->READS.release()).thenApply(p->p.valid()?"":r.getKey()+" "+p.reason()+" stored="+p.stored()+" required="+p.required());}
   catch(Throwable failure){READS.release();return CompletableFuture.failedFuture(failure);}
  });
  chain.whenComplete((answer,failure)->{if(failure!=null)result.completeExceptionally(failure);else result.complete(answer);});
  return result;
 }
 public static int activeReads(){return PreviewPolicy.MAX_PROOFS-READS.availablePermits();}
 public void acquire(PreviewPool.Key key){if(held.add(key))level.getChunkSource().addTicketWithRadius(TYPE.get(),new ChunkPos(key.x(),key.z()),0);}
 public boolean ready(PreviewPool.Key key){var chunk=level.getChunkSource().getChunkNow(key.x(),key.z());return chunk!=null&&chunk.getPersistedStatus()==ChunkStatus.FULL&&chunk.isLightCorrect();}
 public byte[] snapshot(PreviewPool.Key key){String unsafe=org.humanjourney.core.wrap.completion.CompletionServer.previewFailure(new ChunkPos(key.x(),key.z()));if(!unsafe.isEmpty())throw new IllegalStateException(unsafe);LevelChunk chunk=level.getChunkSource().getChunkNow(key.x(),key.z());if(chunk==null||chunk.getPersistedStatus()!=ChunkStatus.FULL)throw new IllegalStateException("native FULL residency lost");if(!ExistingDestination.hasTerrain(chunk))throw new EmptySourceColumn();return PreviewPackets.encode(new ClientboundLevelChunkWithLightPacket(chunk,level.getChunkSource().getLightEngine(),null,null),level.registryAccess());}
 public boolean equivalent(byte[] a,byte[] b){long at=System.nanoTime();try{return PreviewPackets.visualEquivalent(a,b,level.registryAccess());}finally{PreviewMetrics.elapsed(PreviewMetrics.Phase.EQUIVALENCE,at);}}
 public void release(PreviewPool.Key key){if(held.remove(key))level.getChunkSource().removeTicketWithRadius(TYPE.get(),new ChunkPos(key.x(),key.z()),0);}
}
