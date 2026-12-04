package org.humanjourney.core.wrap.safety;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.status.*;
/** Bounded observations, no synchronous I/O, no logging or rejected native futures. */
public final class ExtentDiagnostics {
 private static final LongAdder terrainGeneration=new LongAdder();
 private static final LongAdder nativeLoads=new LongAdder(),nativeGenerationSteps=new LongAdder(),padding=new LongAdder(),reads=new LongAdder(),failures=new LongAdder(),proofFailures=new LongAdder();
 private static final Map<String,Long> generationKinds=new LinkedHashMap<>();
 private static final LinkedHashMap<String,Long> samples=new LinkedHashMap<>();
 private static synchronized void event(String value){samples.merge(value,1L,Long::sum);while(samples.size()>32)samples.remove(samples.keySet().iterator().next());}
 public static void nativeStep(ChunkPos pos,ChunkStep step){boolean generation=step==ChunkPyramid.GENERATION_PYRAMID.getStepTo(step.targetStatus());if(generation){nativeGenerationSteps.increment();recordGeneration(step.targetStatus());if(step.targetStatus()!=ChunkStatus.EMPTY&&step.targetStatus().isBefore(ChunkStatus.INITIALIZE_LIGHT))terrainGeneration.increment();}if(step.targetStatus()==ChunkStatus.EMPTY)nativeLoads.increment();if(step.targetStatus()==ChunkStatus.EMPTY||generation){event("chunk="+pos+" inside=true status="+step.targetStatus()+" generation_requested="+(step==ChunkPyramid.GENERATION_PYRAMID.getStepTo(step.targetStatus()))+" native-load");}}
 public static void padding(ChunkPos pos,ChunkStep step){padding.increment();event("chunk="+pos+" inside=false disk=unread status="+step.targetStatus()+" generation_requested=false reason=volatile-boundary-padding");}
 public static void disk(ChunkPos pos,Optional<CompoundTag> tag,Throwable error){reads.increment();if(error!=null)failures.increment();event("chunk="+pos+" inside="+SafetyPolicy.chunkInside(pos.x,pos.z)+" disk="+(error!=null?"ERROR":tag!=null&&tag.isPresent()?"present":"absent")+" persisted_status="+(tag!=null&&tag.isPresent()?tag.get().getString("Status").orElse("unknown"):"none")+(error!=null?" failed_native_read="+error.getClass().getSimpleName():""));}
 public static void proofFailure(ChunkPos pos){proofFailures.increment();event("chunk="+pos+" destination-FULL-proof-failed; NOT a denied world load");}
 public static void blockedSave(ChunkPos pos){EarthProtection.denied.incrementAndGet();event("chunk="+pos+" inside=false reason=outside-save-refused");}
 public static void blockedWrite(BlockPos pos){EarthProtection.denied.incrementAndGet();event("block="+pos+" inside=false reason=outside-write-refused");}
 private static synchronized void recordGeneration(ChunkStatus status){generationKinds.merge(status.toString(),1L,Long::sum);}
 public static synchronized Map<String,Long> generationKinds(){return Map.copyOf(generationKinds);}
 public static long terrainGenerationSteps(){return terrainGeneration.sum();}
 public static long generationSteps(){return nativeGenerationSteps.sum();}
 public static String summary(){return "native_loads="+nativeLoads.sum()+" native_completion_or_generation_steps="+nativeGenerationSteps.sum()+" native_terrain_generation_steps="+terrainGeneration.sum()+" padding_loads="+padding.sum()+" disk_reads="+reads.sum()+" failed_native_reads="+failures.sum()+" destination_proof_failures="+proofFailures.sum();}
 public static synchronized int sampleCount(){return samples.size();}
 public static synchronized String details(){return summary()+" | "+samples;}
 public static synchronized void clear(){terrainGeneration.reset();nativeLoads.reset();nativeGenerationSteps.reset();padding.reset();reads.reset();failures.reset();proofFailures.reset();samples.clear();generationKinds.clear();}
 private ExtentDiagnostics(){}
}
