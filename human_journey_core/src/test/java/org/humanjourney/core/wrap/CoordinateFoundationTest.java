package org.humanjourney.core.wrap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.humanjourney.core.wrap.virtual.*;
class CoordinateFoundationTest {
 final CoordinateSpace s=CoordinateSpace.EARTH;
 @Test void bothBoundaries(){assertEquals(-12288,s.canonical(12288));assertEquals(-12288,s.canonical(-12288));assertEquals(12287.75,s.canonical(-12288.25));assertEquals(-12287.75,s.canonical(12288.25));}
 @Test void positiveNegativeFractionalRoundTrips(){for(int k=-100;k<=100;k++)for(double c:new double[]{-12288,-12287.75,-.125,0,1.25,12287.875})assertEquals(c,s.canonical(s.alias(c,k)),1e-8);}
 @Test void canonicalIsIdempotentAndBounded(){var rng=new Random(19);for(int i=0;i<20000;i++){double x=(rng.nextDouble()-.5)*1e9;double c=s.canonical(x);assertTrue(c>=s.west()&&c<s.east());assertEquals(c,s.canonical(c));}}
 @Test void blockChunkFlooring(){for(long i=-10000;i<10000;i++)assertEquals(Math.floorDiv(s.block(i*16+15),16),s.chunk(i));assertEquals(-768,s.chunk(768));assertEquals(767,s.chunk(-769));}
 @Test void invalidCoordinatesAndIntervalsRejected(){assertThrows(IllegalArgumentException.class,()->s.canonical(Double.NaN));assertThrows(IllegalArgumentException.class,()->s.canonical(Double.POSITIVE_INFINITY));assertThrows(IllegalArgumentException.class,()->new CoordinateSpace(0,1));assertThrows(IllegalArgumentException.class,()->new CoordinateSpace(16,0));assertThrows(ArithmeticException.class,()->s.block(Long.MAX_VALUE));}
 @Test void nearestAlias(){assertEquals(12288.25,s.nearest(-12287.75,12287));assertEquals(-12288.25,s.nearest(12287.75,-12287));assertEquals(24576,s.nearest(0,12288));}
 @Test void yzAndIdentitiesUnchanged(){var p=s.canonical(new CoordinateSpace.Position(12288.5,63.125,-200.75));assertEquals(63.125,p.y());assertEquals(-200.75,p.z());assertEquals(s.identity("minecraft:overworld",12288,3,5),s.identity("minecraft:overworld",-12288,3,5));UUID id=UUID.randomUUID();assertSame(id,s.entityIdentity(id));}
 @Test void sessionAndEpochAreExplicit(){UUID id=UUID.randomUUID();var f=CoordinateFrame.begin(id);assertThrows(IllegalArgumentException.class,()->f.requirePacket(id,0));var ready=f.acknowledge(id,0);assertEquals(-12287.75,ready.decode(s,id,0,12288.25));assertThrows(IllegalArgumentException.class,()->ready.requirePacket(UUID.randomUUID(),0));assertThrows(IllegalArgumentException.class,()->ready.requirePacket(id,1));}
 @Test void rebaseRequiresAcknowledgementAndPreservesCanonicalIdentity(){UUID id=UUID.randomUUID();var old=new CoordinateFrame(id,2,1000,true);assertTrue(old.needsRebase(s));double before=old.present(s,12.25);var r=old.rebase(s,0);assertEquals(3,r.next().epoch());assertEquals(12.25,before+r.presentationDelta());assertEquals(s.canonical(before),s.canonical(before+r.presentationDelta()));assertThrows(IllegalArgumentException.class,()->r.next().requirePacket(id,2));assertThrows(IllegalArgumentException.class,()->r.next().requirePacket(id,3));assertDoesNotThrow(()->r.next().acknowledge(id,3).requirePacket(id,3));assertThrows(IllegalStateException.class,()->r.next().rebase(s,1));}
 @Test void futurePortsCannotActivate(){assertFalse(SeamlessPorts.ready());assertEquals(6,SeamlessPorts.missing().size());}
 @Test void boundedCanonicalPreparationPlan(){var budget=new SeamlessPorts.Budget(1024,16,1000000,100);var cells=SeamlessPorts.plan(s,"minecraft:overworld",767,6,4,1,budget);assertEquals(121,cells.size());assertTrue(cells.stream().allMatch(c->c.x()>=-768&&c.x()<768));assertTrue(cells.stream().anyMatch(c->c.x()==-768));assertThrows(IllegalArgumentException.class,()->SeamlessPorts.plan(s,"minecraft:overworld",0,0,32,8,budget));}
}
