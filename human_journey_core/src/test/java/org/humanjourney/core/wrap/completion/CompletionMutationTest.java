package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import net.minecraft.core.BlockPos;import net.minecraft.world.level.ChunkPos;import java.util.List;
class CompletionMutationTest{
 @Test void outsidePresentationCoordinateDoesNotNameAnOutsideSavedBlock(){assertEquals(new BlockPos(-12265,30,263),CompletionMutation.canonical(new ChunkPos(-767,16),new BlockPos(12311,30,263)));}
 @Test void oppositeDirectionMapsToOwningCanonicalChunk(){assertEquals(new BlockPos(12283,40,263),CompletionMutation.canonical(new ChunkPos(767,16),new BlockPos(-12293,40,263)));}
 @Test void mutableCallerPositionCanBeCapturedBeforeLaterMutation(){var p=new BlockPos.MutableBlockPos(12311,30,263);var captured=p.immutable();p.set(0,0,0);assertEquals(12311,captured.getX());assertEquals(-12265,CompletionMutation.canonical(new ChunkPos(-767,16),captured).getX());}
 @Test void nativeTickingPostProcessIsNotGenerationOwnership(){assertEquals("RUNTIME_POSTPROCESS",CompletionMutation.origin(List.of("net.minecraft.world.level.chunk.LevelChunk.postProcessGeneration","net.minecraft.world.level.material.FluidState.tick")));}
 @Test void ordinaryFluidWritesRemainVisibleAsFluid(){assertEquals("RUNTIME_FLUID",CompletionMutation.origin(List.of("net.minecraft.world.level.material.FlowingFluid.spreadTo")));}
 @Test void ordinaryGameplayIsNotInferredToBeNativeFromLocation(){assertEquals("CONCURRENT_RUNTIME",CompletionMutation.origin(List.of("net.minecraft.server.level.ServerPlayer.gameMode")));}
}
