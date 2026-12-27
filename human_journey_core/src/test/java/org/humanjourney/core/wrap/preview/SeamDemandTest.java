package org.humanjourney.core.wrap.preview;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import java.util.*;
class SeamDemandTest{
 @Test void eastPreparesOppositeBeforeAliasIsVisible(){assertTrue(PreviewPolicy.footprint(750,16,4).isEmpty());var p=SeamDemand.plan(12040,264,0.3,0,4,Set.of(),true);assertTrue(p.containsKey(new PreviewPool.Key(-768,16)));}
 @Test void westApproachIsSymmetricAndPreservesZ(){var p=SeamDemand.plan(-12040,264,-0.3,0,4,Set.of(),true);assertTrue(p.containsKey(new PreviewPool.Key(767,16)));}
 @Test void movementAlongZPrioritizesAhead(){var p=SeamDemand.plan(12270,264,0,0.8,4,Set.of(),true);assertTrue(p.get(new PreviewPool.Key(-768,20))<p.get(new PreviewPool.Key(-768,16)));}
 @Test void reversingZReversesPriority(){var p=SeamDemand.plan(12270,264,0,-0.8,4,Set.of(),true);assertTrue(p.get(new PreviewPool.Key(-768,12))<p.get(new PreviewPool.Key(-768,16)));}
 @Test void retreatCancelsSpeculationButRetainsVisible(){var visible=PreviewPolicy.footprint(767,16,4);assertTrue(SeamDemand.plan(12040,264,-0.4,0,4,Set.of(),true).isEmpty());assertFalse(SeamDemand.plan(12270,264,-0.4,0,4,visible,true).isEmpty());}
 @Test void distantPlayersDoNotPrepareEarth(){assertTrue(SeamDemand.plan(0,264,1,0,8,Set.of(),true).isEmpty());}
 @Test void disabledExperimentHasNoSpeculativeWork(){assertTrue(SeamDemand.plan(12270,264,1,0,4,Set.of(),false).isEmpty());}
 @Test void footprintAndLookaheadStayBounded(){var p=SeamDemand.plan(12270,6000,5,500,8,Set.of(),true);assertTrue(p.size()<=PreviewPolicy.MAX_CHUNKS);assertTrue(p.keySet().stream().allMatch(k->k.x()>=-768&&k.x()<768&&k.z()>=-384&&k.z()<384));assertEquals(192,SeamDemand.MAX_AHEAD_BLOCKS);}
}
