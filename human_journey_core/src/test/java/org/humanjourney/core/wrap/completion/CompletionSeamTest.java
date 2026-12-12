package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;import net.minecraft.world.level.ChunkPos;
class CompletionSeamTest{
 @BeforeAll static void bootstrap(){try(var l=mockStatic(net.minecraftforge.fml.ModLoader.class)){l.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}}
 @Test void negativeEdgeMapsToPositive(){assertEquals(767,CompletionPlan.canonicalX(-769));assertEquals(-768,CompletionPlan.canonicalX(768));}
 @Test void westFootprintIsCanonicalAndUnique(){var p=CompletionPlan.footprint(new ChunkPos(-768,100));assertEquals(529,p.size());assertEquals(529,new java.util.HashSet<>(p).size());assertTrue(p.contains(new ChunkPos(767,100)));assertTrue(p.contains(new ChunkPos(-757,100)));assertTrue(p.stream().allMatch(c->c.x>=-768&&c.x<768&&c.z>=89&&c.z<=111));}
 @Test void eastFootprintIsCanonicalAndUnique(){var p=CompletionPlan.footprint(new ChunkPos(767,-100));assertEquals(529,p.size());assertTrue(p.contains(new ChunkPos(-768,-100)));assertTrue(p.stream().allMatch(c->c.x>=-768&&c.x<768&&c.z>=-111&&c.z<=-89));}
 @Test void nativeFrameCanAddressCanonicalHolderOnOppositeSide(){assertEquals(-769,CompletionPlan.frameX(767,-768));assertEquals(768,CompletionPlan.frameX(-768,767));assertEquals(-768,CompletionPlan.frameX(768,-768));assertEquals(767,CompletionPlan.frameX(-769,767));}
 @Test void unwrappedFramePreservesLocalOffsets(){for(int center:new int[]{-768,767})for(int d=-11;d<=11;d++)assertEquals(center+d,CompletionPlan.frameX(CompletionPlan.canonicalX(center+d),center));}
 @Test void dependencyLeaseDoesNotPromoteAnotherFullTarget(){var p=new ChunkPos(-768,0);assertEquals(0,CompletionPlan.leaseRadius(p,p));assertEquals(-1,CompletionPlan.leaseRadius(p,new ChunkPos(767,0)));}
 @Test void nativePromotedNeighbourCachesFitTheProvedHalo(){int r=net.minecraft.world.level.chunk.status.ChunkPyramid.GENERATION_PYRAMID.getStepTo(net.minecraft.server.level.ChunkLevel.getStatusAroundFullChunk(1)).getAccumulatedRadiusOf(net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);assertTrue(r<CompletionPlan.radius());}
 @Test void onlyXWraps(){assertEquals(37,CompletionPlan.canonical(-769,37).z);assertThrows(IllegalArgumentException.class,()->CompletionPlan.footprint(new ChunkPos(767,383)));}
 @Test void leasesAreOneForInteriorAndTwoForSeam(){assertEquals(1,CompletionPlan.anchors(new ChunkPos(-740,0)).size());assertEquals(2,CompletionPlan.anchors(new ChunkPos(-768,0)).size());assertTrue(CompletionPlan.anchors(new ChunkPos(-768,0)).stream().allMatch(p->p.x>=-768&&p.x<768));}
}
