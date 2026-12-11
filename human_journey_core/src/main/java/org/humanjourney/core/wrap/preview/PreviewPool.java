package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.concurrent.*;
/** Shared canonical leases, no player identity or aliases in the backend. Tick-thread owned. */
public final class PreviewPool implements AutoCloseable{
 public record Key(int x,int z){}
 public interface Backend{CompletableFuture<String> prove(Key k);void acquire(Key k);boolean ready(Key k);byte[] snapshot(Key k);void release(Key k);default boolean preparing(Key key){return false;}default boolean equivalent(byte[] a,byte[] b){return Arrays.equals(a,b);}}
 public static final class Entry{
  public final Key key;public int references;public String failure="";public byte[] data;public long revision,readyMillis,refreshFailures;public String refreshError="",lastRefreshFailure="";public long staleSince;private int consecutiveFailures;private long nextSnapshot;private long began,started,lastSnapshot=-1000000;private CompletableFuture<String> proof;private boolean ticket;
  Entry(Key k,long now){key=k;began=now;started=System.nanoTime();}
  public boolean ready(){return ticket&&failure.isEmpty()&&data!=null;}
 }
 private final Backend backend;private final Map<Key,Entry> entries=new LinkedHashMap<>();private long bytes;private long sequence;
 public PreviewPool(Backend backend){this.backend=backend;}
 public Entry get(Key k){return entries.get(k);}public int size(){return entries.size();}public long bytes(){return bytes;}public int tickets(){return (int)entries.values().stream().filter(e->e.ticket).count();}
 public void reconcile(Collection<Set<Key>> owners,long now){
  var refs=new HashMap<Key,Integer>();for(var keys:owners)for(var k:keys)refs.merge(k,1,Integer::sum);
  for(var key:List.copyOf(entries.keySet()))if(!refs.containsKey(key))remove(key);
  for(var pair:refs.entrySet()){var e=entries.get(pair.getKey());if(e==null&&entries.size()<PreviewPolicy.MAX_POOL){e=new Entry(pair.getKey(),now);entries.put(pair.getKey(),e);}if(e!=null)e.references=pair.getValue();}
 }
 public void tick(long now){
  int proving=(int)entries.values().stream().filter(e->e.proof!=null&&!e.proof.isDone()).count();
  for(var e:entries.values()){
   if(!e.failure.isEmpty())continue;
   try{
    if(e.proof==null&&proving<PreviewPolicy.MAX_PROOFS){e.proof=backend.prove(e.key);proving++;}
    if(e.proof!=null&&e.proof.isDone()&&!e.ticket){String error=e.proof.join();if(!error.isEmpty()){fail(e,error);continue;}backend.acquire(e.key);e.ticket=true;}
    if(e.ticket&&backend.ready(e.key)){if(e.readyMillis==0)e.readyMillis=Math.max(1,(System.nanoTime()-e.started)/1000000);}
    else if(e.data==null&&now-e.began>=200&&!backend.preparing(e.key))fail(e,"PREPARATION_TIMEOUT");
    else if(e.data!=null&&e.refreshError.isEmpty()){e.refreshError="SOURCE_NOT_READY_RETAINED";e.lastRefreshFailure=e.refreshError;e.refreshFailures++;e.staleSince=now;}
   }catch(Exception error){refreshFailure(e,"PREPARATION_FAILED:"+error.getClass().getSimpleName(),now);}
  }
  int serialized=0;
  var order=entries.values().stream().filter(e->e.ticket&&e.failure.isEmpty()&&now>=e.nextSnapshot).sorted(Comparator.comparingLong(e->e.lastSnapshot)).toList();
  for(var e:order){
   if(serialized>=2)break;
   try{
    if(!backend.ready(e.key))continue;
    serialized++;e.lastSnapshot=now;e.nextSnapshot=now+40;byte[] data=backend.snapshot(e.key);
    if(data.length>PreviewPolicy.MAX_PACKET||data.length==0){refreshFailure(e,"NATIVE_PACKET_BUDGET",now);continue;}
    if(e.data!=null&&backend.equivalent(data,e.data)){e.refreshError="";e.consecutiveFailures=0;continue;}
    long next=bytes-(e.data==null?0:e.data.length)+data.length;
    if(next>PreviewPolicy.SERVER_BYTES){refreshFailure(e,"SERVER_CACHE_BUDGET",now);continue;}
    bytes=next;e.data=data;e.revision=++sequence;e.refreshError="";e.consecutiveFailures=0;
   }catch(Exception error){refreshFailure(e,"SNAPSHOT_FAILED:"+error.getClass().getSimpleName(),now);}
  }
 }
 private void refreshFailure(Entry e,String reason,long now){if(e.data==null){fail(e,reason);return;}if(e.refreshError.isEmpty())e.staleSince=now;e.refreshError=reason+"_RETAINED";e.lastRefreshFailure=e.refreshError;e.refreshFailures++;e.consecutiveFailures++;e.nextSnapshot=now+Math.min(200,40L<<Math.min(3,e.consecutiveFailures-1));}
 private void fail(Entry e,String reason){e.failure=reason;if(e.ticket){backend.release(e.key);e.ticket=false;}if(e.data!=null){bytes-=e.data.length;e.data=null;}}
 private void remove(Key key){var e=entries.remove(key);if(e.proof!=null)e.proof.cancel(false);if(e.ticket)backend.release(key);if(e.data!=null)bytes-=e.data.length;}
 public void close(){for(var key:List.copyOf(entries.keySet()))remove(key);}
}
