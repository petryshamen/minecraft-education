package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;
/** Shared canonical leases, no player identity or aliases in the backend. Tick-thread owned. */
public final class PreviewPool implements AutoCloseable{
 public record Key(int x,int z){}
 public interface Backend{CompletableFuture<String> prove(Key k);void acquire(Key k);boolean ready(Key k);byte[] snapshot(Key k);void release(Key k);default boolean preparing(Key key){return false;}default boolean failureCurrent(Key key,String error){return true;}default boolean equivalent(byte[] a,byte[] b){return Arrays.equals(a,b);}}
 public static final class Entry{
  public final Key key;public int references;public String failure="";public byte[] data;public long revision,readyMillis,refreshFailures;public String refreshError="",lastRefreshFailure="",delayReason="";public boolean visible=true,prepared;public int priority;private Set<Integer> owners=Set.of();private long nextProof,proofAt,nextFailureCheck;private int delays;public long staleSince;private int consecutiveFailures;private long nextSnapshot;private long proofStarted;private long began,started,lastSnapshot=-1000000;private CompletableFuture<String> proof;private boolean ticket;
  Entry(Key k,long now){key=k;began=now;started=System.nanoTime();}
  public boolean deferred(){return failure.isEmpty()&&!ready()&&!prepared&&proof==null;}
  public boolean temporary(){return !delayReason.isEmpty();}
  public boolean ready(){return ticket&&failure.isEmpty()&&data!=null;}
 }
 private final Backend backend;private final Map<Key,Entry> entries=new LinkedHashMap<>();private long bytes;private long sequence;private int turn,snapshotTurn,ownerCount=1;private int demanded;private long resourceUntil;
 public PreviewPool(Backend backend){this.backend=backend;}
 public void refreshSoon(Key key){var e=entries.get(key);if(e!=null)e.nextSnapshot=0;}
 public boolean currentSnapshot(Key key){var e=entries.get(key);if(e==null||!e.ready()||!backend.ready(key))return false;try{if(backend.equivalent(backend.snapshot(key),e.data))return true;e.nextSnapshot=0;return false;}catch(RuntimeException error){return false;}}
 public Entry get(Key k){return entries.get(k);}public int size(){return entries.size();}public long bytes(){return bytes;}public int tickets(){return (int)entries.values().stream().filter(e->e.ticket).count();}
 public int prefetchedCount(){return (int)entries.values().stream().filter(e->e.prepared&&!e.visible).count();}
 public int deferredCount(){return (int)entries.values().stream().filter(Entry::deferred).count()+Math.max(0,demanded-entries.size());}
 public int temporaryCount(){return (int)entries.values().stream().filter(Entry::temporary).count();}
 public int blockedCount(){return (int)entries.values().stream().filter(e->!e.failure.isEmpty()).count();}
 public void reconcile(Collection<Set<Key>> owners,long now){
  var plans=new ArrayList<Map<Key,Integer>>();var visible=new HashSet<Key>();for(var keys:owners){var plan=new HashMap<Key,Integer>();for(var k:keys){plan.put(k,10000);visible.add(k);}plans.add(plan);}reconcilePrioritized(plans,visible,now);
 }
 public void reconcilePrioritized(List<Map<Key,Integer>> plans,Set<Key> visible,long now){
  ownerCount=Math.max(1,plans.size());var refs=new HashMap<Key,Set<Integer>>();var priorities=new HashMap<Key,Integer>();
  for(int i=0;i<Math.min(PreviewPolicy.MAX_PLAYERS,plans.size());i++){
   final int owner=i;plans.get(i).entrySet().stream().sorted(Map.Entry.comparingByValue()).limit(PreviewPolicy.MAX_CHUNKS).forEach(e->{refs.computeIfAbsent(e.getKey(),k->new HashSet<>()).add(owner);priorities.merge(e.getKey(),e.getValue(),Math::min);});
  }
  demanded=refs.size();
  for(var key:List.copyOf(entries.keySet()))if(!refs.containsKey(key))remove(key);
  var order=refs.keySet().stream().sorted(Comparator.comparingInt((Key k)->visible.contains(k)?0:1).thenComparingInt(priorities::get).thenComparingInt(Key::x).thenComparingInt(Key::z)).toList();
  for(var k:order){
   var e=entries.get(k);
   if(e==null&&entries.size()>=PreviewPolicy.MAX_POOL&&visible.contains(k)){
    var victim=entries.values().stream().filter(v->!visible.contains(v.key)&&!backend.preparing(v.key)).max(Comparator.comparingInt(v->v.priority)).orElse(null);if(victim!=null)remove(victim.key);
   }
   if(e==null&&entries.size()<PreviewPolicy.MAX_POOL){e=new Entry(k,now);entries.put(k,e);}
   if(e!=null){
    boolean was=e.visible;e.visible=visible.contains(k);e.references=refs.get(k).size();e.owners=Set.copyOf(refs.get(k));e.priority=priorities.get(k);
    if(!was&&e.visible&&e.prepared){e.prepared=false;e.proof=null;e.nextProof=now;}
    if(was&&!e.visible&&e.ticket){backend.release(k);e.ticket=false;if(e.data!=null){bytes-=e.data.length;e.data=null;}}
   }
  }
 }
 private Entry next(long now){
  if(now<resourceUntil)return null;
  var candidates=entries.values().stream().filter(e->e.failure.isEmpty()&&e.proof==null&&!e.prepared&&now>=e.nextProof).toList();
  if(candidates.isEmpty())return null;
  for(int d=0;d<ownerCount;d++){int owner=(turn+d)%ownerCount;var chosen=candidates.stream().filter(e->e.owners.contains(owner)).min(Comparator.comparingInt((Entry e)->e.priority).thenComparingInt(e->e.key.x()).thenComparingInt(e->e.key.z()));if(chosen.isPresent()){turn=(owner+1)%ownerCount;return chosen.get();}}
  return candidates.getFirst();
 }
 public void tick(long now){
  int proving=(int)entries.values().stream().filter(e->e.proof!=null&&!e.proof.isDone()).count();
  while(proving<PreviewPolicy.MAX_PROOFS){var e=next(now);if(e==null)break;try{e.delayReason="";final long attemptAt=System.nanoTime();e.proofStarted=attemptAt;PreviewMetrics.elapsed(PreviewMetrics.Phase.PREVIEW_QUEUE,e.started);e.proof=backend.prove(e.key);e.proof.whenComplete((v,x)->PreviewMetrics.elapsed(PreviewMetrics.Phase.PROOF,attemptAt));e.proofAt=now;proving++;}catch(Exception error){defer(e,"PROOF_SUBMISSION_FAILED",now);break;}}
  for(var e:entries.values()){
   if(!e.failure.isEmpty()){if(now>=e.nextFailureCheck){e.nextFailureCheck=now+200;if(!backend.failureCurrent(e.key,e.failure)){e.failure="";e.proof=null;e.prepared=false;e.nextProof=now;}}continue;}
   try{
    if(e.proof!=null&&e.proof.isDone()&&!e.ticket){String error=e.proof.join();if(!error.isEmpty()){if(PreviewPreparation.temporary(error))defer(e,error,now);else fail(e,error);continue;}e.prepared=true;e.delayReason="";if(e.visible){backend.acquire(e.key);e.ticket=true;}}
    if(e.ticket&&backend.ready(e.key)){if(e.readyMillis==0)e.readyMillis=Math.max(1,(System.nanoTime()-e.started)/1000000);}
    else if(e.visible&&e.ticket&&e.data==null&&now-e.proofAt>=200&&!backend.preparing(e.key)){backend.release(e.key);e.ticket=false;defer(e,"PREPARATION_TIMEOUT",now);}
    else if(e.proof!=null&&!e.proof.isDone()&&now-e.proofAt>=1200&&!backend.preparing(e.key)){e.proof.cancel(false);defer(e,"PREPARATION_TIMEOUT",now);}
    else if(e.data!=null&&e.refreshError.isEmpty()){e.refreshError="SOURCE_NOT_READY_RETAINED";e.lastRefreshFailure=e.refreshError;e.refreshFailures++;e.staleSince=now;}
   }catch(Exception error){refreshFailure(e,"PREPARATION_FAILED:"+error.getClass().getSimpleName(),now);}
  }
  int serialized=0;long snapshotBudgetAt=System.nanoTime();
  var order=new ArrayList<>(entries.values().stream().filter(e->e.visible&&e.ticket&&e.failure.isEmpty()&&now>=e.nextSnapshot).sorted(Comparator.comparingInt((Entry e)->e.data==null?0:1).thenComparingInt(e->e.data==null?e.priority:0).thenComparingLong(e->e.lastSnapshot)).toList());
  while(!order.isEmpty()){
   Entry e=null;for(int d=0;d<ownerCount&&e==null;d++){int owner=(snapshotTurn+d)%ownerCount;e=order.stream().filter(v->v.owners.contains(owner)).findFirst().orElse(null);if(e!=null)snapshotTurn=(owner+1)%ownerCount;}if(e==null)e=order.getFirst();order.remove(e);
   if(serialized>=4||(serialized>0&&System.nanoTime()-snapshotBudgetAt>=2_000_000L))break;
   try{
    if(!backend.ready(e.key))continue;
    serialized++;e.lastSnapshot=now;e.nextSnapshot=now+40;long snapshotAt=System.nanoTime();byte[] data=backend.snapshot(e.key);PreviewMetrics.elapsed(PreviewMetrics.Phase.SNAPSHOT,snapshotAt);
    if(data.length>PreviewPolicy.MAX_PACKET||data.length==0){refreshFailure(e,"NATIVE_PACKET_BUDGET",now);continue;}
    if(e.data!=null&&backend.equivalent(data,e.data)){e.refreshError="";e.consecutiveFailures=0;continue;}
    long next=bytes-(e.data==null?0:e.data.length)+data.length;
    if(next>PreviewPolicy.SERVER_BYTES){refreshFailure(e,"SERVER_CACHE_BUDGET",now);continue;}
    bytes=next;e.data=data;e.revision=++sequence;e.refreshError="";e.consecutiveFailures=0;
   }catch(Exception error){refreshFailure(e,"SNAPSHOT_FAILED:"+error.getClass().getSimpleName(),now);}
  }
 }
 private void defer(Entry e,String reason,long now){if(reason.startsWith("COMPLETION_HEAP_HEADROOM"))resourceUntil=Math.max(resourceUntil,now+100);e.delayReason=reason;e.delays++;e.nextProof=now+Math.min(200,20L<<Math.min(3,e.delays-1));e.proof=null;e.prepared=false;}
 private void refreshFailure(Entry e,String reason,long now){if(e.data==null){if(PreviewPreparation.temporary(reason)){if(e.ticket){backend.release(e.key);e.ticket=false;}defer(e,reason,now);}else fail(e,reason);return;}if(e.refreshError.isEmpty())e.staleSince=now;e.refreshError=reason+"_RETAINED";e.lastRefreshFailure=e.refreshError;e.refreshFailures++;e.consecutiveFailures++;e.nextSnapshot=now+Math.min(200,40L<<Math.min(3,e.consecutiveFailures-1));}
 private void fail(Entry e,String reason){e.failure=reason;e.delayReason="";if(e.ticket){backend.release(e.key);e.ticket=false;}if(e.data!=null){bytes-=e.data.length;e.data=null;}}
 private void remove(Key key){var e=entries.remove(key);if(e.proof!=null)e.proof.cancel(false);if(e.ticket)backend.release(key);if(e.data!=null)bytes-=e.data.length;}
 public void close(){for(var key:List.copyOf(entries.keySet()))remove(key);demanded=0;}
}
