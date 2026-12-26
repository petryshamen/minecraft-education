package org.humanjourney.core.wrap.completion;
import java.util.List;import net.minecraft.core.BlockPos;import net.minecraft.world.level.ChunkPos;
/** Separate storage identity from caller presentation coordinates and mutation provenance. */
public final class CompletionMutation{
 public static BlockPos canonical(ChunkPos owner,BlockPos requested){return new BlockPos(owner.getMinBlockX()+(requested.getX()&15),requested.getY(),owner.getMinBlockZ()+(requested.getZ()&15));}
 public static String origin(List<String> frames){
  if(frames.stream().anyMatch(s->s.contains("LevelChunk.postProcessGeneration")||s.contains("UpgradeData.upgrade")))return "RUNTIME_POSTPROCESS";
  if(frames.stream().anyMatch(s->s.contains("FlowingFluid.")||s.contains("FluidState.tick")))return "RUNTIME_FLUID";
  return "CONCURRENT_RUNTIME";
 }
 private CompletionMutation(){}
}
