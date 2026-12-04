package org.humanjourney.core.wrap;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;import org.mockito.MockedStatic;import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.nbt.*;import net.minecraft.world.phys.AABB;import org.humanjourney.core.wrap.safety.*;import java.util.*;
class WrapTransferTest {
 static MockedStatic<net.minecraftforge.fml.ModLoader> loader;
 @BeforeAll static void init(){loader=mockStatic(net.minecraftforge.fml.ModLoader.class);loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
 @AfterAll static void close(){loader.close();}
 CompoundTag tag(ChunkPos p,ChunkStatus s){var t=new CompoundTag();t.putInt("xPos",p.x);t.putInt("zPos",p.z);t.putString("Status",s.toString());t.put("sections",new ListTag());return t;}
 @Test void dependencyUsesNativeMinimumInsteadOfFull(){var plan=ExistingDestination.requirements(List.of(new AABB(12255.7,63,-1968.3,12256.3,65,-1967.7)),false);var p=new ChunkPos(764,-124);assertTrue(plan.containsKey(p));assertTrue(plan.get(p).isBefore(ChunkStatus.FULL));assertTrue(EarthProtection.validate(tag(p,plan.get(p)),p,plan.get(p)).valid());assertFalse(EarthProtection.validate(tag(p,plan.get(p)),p,ChunkStatus.FULL).valid());}
 @Test void targetAlwaysRequiresFull(){var m=ExistingDestination.requirements(List.of(new AABB(12255.7,63,0,12256.3,65,1)),false);assertEquals(ChunkStatus.FULL,m.get(new ChunkPos(766,0)));assertEquals(ChunkStatus.FULL,m.get(new ChunkPos(765,0)));}
 @Test void insufficientDependencyRejected(){var p=new ChunkPos(1,2);assertFalse(EarthProtection.validate(tag(p,ChunkStatus.CARVERS),p,ChunkStatus.FULL).valid());}
 @Test void unknownStatusNeverFallsBackToDefault(){var p=new ChunkPos(1,2);var t=tag(p,ChunkStatus.FULL);t.putString("Status","invalid:no_such_status");assertEquals("UNKNOWN_STATUS",EarthProtection.validate(t,p,ChunkStatus.EMPTY).reason());}
 @Test void coordinatesAndSectionsRequired(){var p=new ChunkPos(1,2);assertFalse(EarthProtection.validate(tag(p,ChunkStatus.FULL),new ChunkPos(2,1),ChunkStatus.FULL).valid());var t=tag(p,ChunkStatus.FULL);t.remove("sections");assertEquals("INVALID_SECTIONS",EarthProtection.validate(t,p,ChunkStatus.FULL).reason());}
 @Test void planDeterministicAcrossInputOrder(){var a=new AABB(100,64,100,101,66,101);var b=new AABB(101,64,101,102,66,102);assertEquals(ExistingDestination.requirements(List.of(a,b),false),ExistingDestination.requirements(List.of(b,a),false));}
 @Test void sourceLeaseDoesNotExpandDependencyArea(){var m=ExistingDestination.requirements(List.of(new AABB(100,64,100,101,66,101)),true);assertEquals(Map.of(new ChunkPos(6,6),ChunkStatus.FULL),m);}
 @Test void acknowledgementFenceIncludesOutstandingBatches(){assertEquals(12,WrapSync.fence(9,3));assertEquals(9,WrapSync.fence(9,0));assertThrows(IllegalArgumentException.class,()->WrapSync.fence(9,-1));}
 @Test void bothDirectionsPreserveFraction(){assertEquals(-12287.75,WrapMath.canonical(12288.25));assertEquals(12287.75,WrapMath.canonical(-12288.25));}
}
