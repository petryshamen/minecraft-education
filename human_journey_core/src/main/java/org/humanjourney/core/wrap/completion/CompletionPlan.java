package org.humanjourney.core.wrap.completion;
import java.util.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.*;import org.humanjourney.core.wrap.safety.SafetyPolicy;
/** Full unmodified native dependency closure. No padding or dependency translation. */
public final class CompletionPlan{
 public static ChunkPos approachSeed(int currentX,int z){if(z< -373||z>372||currentX< -768||currentX>=768)throw new IllegalArgumentException("APPROACH_OUTSIDE_SUPPORTED_LATITUDE");if(currentX>=757)return new ChunkPos(-757,z);if(currentX<=-758)return new ChunkPos(756,z);throw new IllegalArgumentException("NOT_NEAR_SEAM");}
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
