package org.humanjourney.core.wrap.completion;
import java.util.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.*;import org.humanjourney.core.wrap.safety.SafetyPolicy;
/** Full unmodified native dependency closure. No padding or dependency translation. */
public final class CompletionPlan{
 public static List<ChunkPos> footprint(ChunkPos target){
  var deps=ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies();int radius=deps.getRadius();
  var out=new ArrayList<ChunkPos>();out.add(target);
  for(int x=target.x-radius;x<=target.x+radius;x++)for(int z=target.z-radius;z<=target.z+radius;z++)if(x!=target.x||z!=target.z)out.add(new ChunkPos(x,z));
  if(out.size()>CompletionPolicy.MAX_RECORDS)throw new IllegalArgumentException("NATIVE_FOOTPRINT_BUDGET");
  if(out.stream().anyMatch(p->!SafetyPolicy.chunkInside(p.x,p.z)))throw new IllegalArgumentException("SEAM_DEPENDENCY_UNSUPPORTED: native radius="+radius+" requires noncanonical neighbours; no padding/translation");
  return List.copyOf(out);
 }
 private CompletionPlan(){}
}
