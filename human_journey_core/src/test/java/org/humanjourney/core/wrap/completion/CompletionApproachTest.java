package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class CompletionApproachTest{
 @BeforeAll static void nativeBootstrap(){
  try(var loader=org.mockito.Mockito.mockStatic(net.minecraftforge.fml.ModLoader.class)){
   loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(org.mockito.Mockito.mock(net.minecraftforge.fml.ModLoader.class));
   net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
  }
 }
 @Test void eastApproachUsesOppositeInterior(){var p=CompletionPlan.approachSeed(767,100);assertEquals(-757,p.x);assertEquals(100,p.z);}
 @Test void westApproachUsesOppositeInterior(){var p=CompletionPlan.approachSeed(-768,-100);assertEquals(756,p.x);assertEquals(-100,p.z);}
 @Test void ordinaryInteriorDoesNotPrepare(){assertThrows(IllegalArgumentException.class,()->CompletionPlan.approachSeed(0,100));}
 @Test void latitudeNotClamped(){assertThrows(IllegalArgumentException.class,()->CompletionPlan.approachSeed(767,373));}
 @Test void presentationCoordinatesNotAccepted(){assertThrows(IllegalArgumentException.class,()->CompletionPlan.approachSeed(768,100));}
}
