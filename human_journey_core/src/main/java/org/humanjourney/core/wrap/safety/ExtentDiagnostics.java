package org.humanjourney.core.wrap.safety;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.status.*;
/** Bounded observations, no synchronous I/O, no logging or rejected native futures. */
public final class ExtentDiagnostics {
 private static final LongAdder nativeLoads=new LongAdder(),padding=new LongAdder(),reads=new LongAdder(),failures=new LongAdder(),proofFailures=new LongAdder();
 private static final LinkedHashMap<String,Long> samples=new LinkedHashMap<>();
 private static synchronized void event(String value){samples.merge(value,1L,Long::sum);while(samples.size()>32)samples.remove(samples.keySet().iterator().next());}
 public static void nativeStep(ChunkPos pos,ChunkStep step){if(step.targetStatus()==ChunkStatus.EMPTY){nativeLoads.increment();event("chunk="+pos+" inside=true status=EMPTY generation_requested="+(step==ChunkPyramid.GENERATION_PYRAMID.getStepTo(step.targetStatus()))+" native-load");}}
 public static void padding(ChunkPos pos,ChunkStep step){padding.increment();event("chunk="+pos+" inside=false disk=unread status="+step.targetStatus()+" generation_requested=false reason=volatile-boundary-padding");}
 public static void disk(ChunkPos pos,Optional<CompoundTag> tag,Throwable error){reads.increment();if(error!=null)failures.increment();event("chunk="+pos+" inside="+SafetyPolicy.chunkInside(pos.x,pos.z)+" disk="+(error!=null?"ERROR":tag!=null&&tag.isPresent()?"present":"absent")+" persisted_status="+(tag!=null&&tag.isPresent()?tag.get().getString("Status").orElse("unknown"):"none")+(error!=null?" failed_native_read="+error.getClass().getSimpleName():""));}
 public static void proofFailure(ChunkPos pos){proofFailures.increment();event("chunk="+pos+" destination-FULL-proof-failed; NOT a denied world load");}
 public static void blockedSave(ChunkPos pos){EarthProtection.denied.incrementAndGet();event("chunk="+pos+" inside=false reason=outside-save-refused");}
 public static void blockedWrite(BlockPos pos){EarthProtection.denied.incrementAndGet();event("block="+pos+" inside=false reason=outside-write-refused");}
 public static String summary(){return "native_loads="+nativeLoads.sum()+" padding_loads="+padding.sum()+" disk_reads="+reads.sum()+" failed_native_reads="+failures.sum()+" destination_proof_failures="+proofFailures.sum();}
 public static synchronized String details(){return summary()+" | "+samples;}
 public static synchronized void clear(){nativeLoads.reset();padding.reset();reads.reset();failures.reset();proofFailures.reset();samples.clear();}
 private ExtentDiagnostics(){}
}
