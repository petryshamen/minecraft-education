package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;import java.nio.file.*;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class PreviewPerformanceTest{
 static class Backend implements PreviewPool.Backend{
  int acquired,released,snapshots;Set<PreviewPool.Key> held=new HashSet<>();
  public CompletableFuture<String> prove(PreviewPool.Key k){return CompletableFuture.completedFuture("");}
  public void acquire(PreviewPool.Key k){assertTrue(held.add(k));acquired++;}
  public boolean ready(PreviewPool.Key k){return true;}
  public byte[] snapshot(PreviewPool.Key k){snapshots++;return new byte[8192];}
  public void release(PreviewPool.Key k){assertTrue(held.remove(k));released++;}
 }
 static Set<PreviewPool.Key> keys(int cx,int r){var out=new HashSet<PreviewPool.Key>();for(var c:PreviewPolicy.footprint(cx,6,r))out.add(new PreviewPool.Key(c.canonicalX(),c.z()));return out;}
 @Test void distancesAndTwoDisjointViewEightFitBoundedPool(){for(int r:List.of(4,6,8)){var a=keys(767,r);var z=keys(-768,r);assertEquals(r==4?55:r==6?105:171,a.size());var b=new Backend();var p=new PreviewPool(b);p.reconcile(List.of(a,z),0);for(int t=0;t<500;t++)p.tick(t);assertEquals(a.size()+z.size(),p.size());assertTrue(a.stream().allMatch(k->p.get(k).ready()));assertTrue(z.stream().allMatch(k->p.get(k).ready()));assertTrue(p.bytes()<=PreviewPolicy.SERVER_BYTES);p.close();assertTrue(b.held.isEmpty());}}
 @Test void adaptiveLeadFollowsMeasuredLatencyAndSpeedWithoutLosingVisibleCells(){
  assertEquals(80,SeamDemand.leadTicks(1,1));assertEquals(240,SeamDemand.leadTicks(50000,50000));
  assertTrue(SeamDemand.approachChunks(8,1,240)>SeamDemand.approachChunks(8));
  var visible=PreviewPolicy.footprint(767,6,8);var plan=SeamDemand.plan(12284,100,0,3,8,visible,true,240);
  assertTrue(plan.size()<=256);for(var cell:visible)assertTrue(plan.containsKey(new PreviewPool.Key(cell.canonicalX(),cell.z())));
  assertTrue(plan.keySet().stream().allMatch(k->k.x()>=-768&&k.x()<768&&k.z()>=-384&&k.z()<384));
 }
 @Test void metricsAreFiniteBoundedPhaseCounters(){PreviewMetrics.clear();PreviewMetrics.add(PreviewMetrics.Phase.NATIVE,2000000);PreviewMetrics.add(PreviewMetrics.Phase.NATIVE,4000000);var x=PreviewMetrics.snapshot().get("native");assertEquals(2,x.count());assertEquals(3,x.mean_ms());assertEquals(4,x.max_ms());assertTrue(PreviewMetrics.snapshot().size()<=PreviewMetrics.Phase.values().length);}
 @Test void unchangedInvalidSourceDoesNotRetryAndReadyAliasIsRetained(){var bad=new PreviewPool.Key(-768,5);var good=new PreviewPool.Key(-768,6);var calls=new HashMap<PreviewPool.Key,Integer>();var b=new Backend(){public CompletableFuture<String> prove(PreviewPool.Key k){calls.merge(k,1,Integer::sum);return CompletableFuture.completedFuture(k.equals(bad)?"DISK_UNREADABLE_RECORD":"");}};var p=new PreviewPool(b);p.reconcile(List.of(Set.of(bad,good)),0);for(int t=0;t<500;t++)p.tick(t);assertEquals(1,calls.get(bad));assertTrue(p.get(good).ready());p.close();}
 @Test void controlledBeforeAfterSnapshotThroughput()throws Exception{
  var keys=keys(767,8);var b=new Backend();var p=new PreviewPool(b);p.reconcile(List.of(keys),0);int after=0;for(;after<500;after++){p.tick(after);if(keys.stream().allMatch(k->p.get(k).ready()))break;}
  var beforeBackend=new PreviewBaselinePool.Backend(){public CompletableFuture<String> prove(PreviewBaselinePool.Key k){return CompletableFuture.completedFuture("");}public void acquire(PreviewBaselinePool.Key k){}public boolean ready(PreviewBaselinePool.Key k){return true;}public byte[] snapshot(PreviewBaselinePool.Key k){return new byte[8192];}public void release(PreviewBaselinePool.Key k){}};
  var base=new PreviewBaselinePool(beforeBackend);var oldKeys=new HashSet<PreviewBaselinePool.Key>();for(var k:keys)oldKeys.add(new PreviewBaselinePool.Key(k.x(),k.z()));base.reconcile(List.of(oldKeys),0);
  int before=0;for(;before<500;before++){base.tick(before);if(oldKeys.stream().allMatch(k->base.get(k).ready()))break;}
  assertTrue(after<before,"bounded new snapshots should not be starved by refresh work");
  var root=Path.of(System.getProperty("humanjourney.projectDir")).resolve("build/reports");Files.createDirectories(root);
  Files.writeString(root.resolve("preview-scheduler-before-after.json"),"{\"scenario\":\"171 immutable 8KiB FULL snapshots, immediate fake I/O\",\"baseline_ticks\":"+before+",\"candidate_ticks\":"+after+",\"actual_native_timing\":false}");
  p.close();base.close();
 }
}
