package org.humanjourney.core.wrap.completion;
import java.util.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.*;import org.humanjourney.core.wrap.safety.SafetyPolicy;
/** Canonical storage footprint; a separate logical cache retains native local distances. */
public final class CompletionPlan{
 public static int canonicalX(int x){return (int)Math.floorMod((long)x+768,1536)-768;}
 public static int frameX(int x,int center){return Math.toIntExact((long)x+Math.floorDiv((long)center-x+768,1536)*1536);}
 public static ChunkPos canonical(int x,int z){return new ChunkPos(canonicalX(x),z);}
 public static ChunkPos approachSeed(int currentX,int z){if(z< -373||z>372||currentX< -768||currentX>=768)throw new IllegalArgumentException("APPROACH_OUTSIDE_SUPPORTED_LATITUDE");if(currentX>=757)return new ChunkPos(-768,z);if(currentX<=-758)return new ChunkPos(767,z);throw new IllegalArgumentException("NOT_NEAR_SEAM");}
 public static ChunkStatus required(ChunkPos root,ChunkPos target){
  if(root.equals(target))return ChunkStatus.FULL;
  int distance=Math.max(Math.abs(frameX(target.x,root.x)-root.x),Math.abs(target.z-root.z));
  var deps=ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies();return distance>deps.getRadius()?null:deps.get(distance);
 }
 public static int radius(){return ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies().getRadius();}
 public static boolean crosses(ChunkPos target){return target.x-radius()< -768||target.x+radius()>=768;}
 public static List<ChunkPos> anchors(ChunkPos target){return crosses(target)?List.of(target,new ChunkPos(target.x<0?767:-768,target.z)):List.of(target);}
 public static List<ChunkPos> footprint(ChunkPos target){
  if(!SafetyPolicy.chunkInside(target.x,target.z))throw new IllegalArgumentException("NONCANONICAL_COMPLETION_TARGET");
  int radius=radius();var out=new LinkedHashSet<ChunkPos>();out.add(target);
  for(int x=target.x-radius;x<=target.x+radius;x++)for(int z=target.z-radius;z<=target.z+radius;z++)out.add(canonical(x,z));
  if(out.size()>CompletionPolicy.MAX_RECORDS)throw new IllegalArgumentException("NATIVE_FOOTPRINT_BUDGET");
  if(out.stream().anyMatch(p->!SafetyPolicy.chunkInside(p.x,p.z)))throw new IllegalArgumentException("Z_DEPENDENCY_OUTSIDE_EARTH: north/south completion is not wrapped");
  return List.copyOf(out);
 }
 private CompletionPlan(){}
}
