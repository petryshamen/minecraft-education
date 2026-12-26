package org.humanjourney.core.wrap.completion;
import java.util.*;
/** Bounded immutable accounting summaries; never stores chunk NBT or a terrain-ready claim. */
public final class RecordProofCache{
 public record Value(boolean accounted,long bytes,long estimated,String error){}
 private record Entry(String stamp,long expires,Value value){}
 private final int capacity;private final long ttl;private final LinkedHashMap<Long,Entry> entries=new LinkedHashMap<>(16,0.75f,true);
 private long epoch,hits,misses;
 public RecordProofCache(int capacity,long ttl){if(capacity<1||ttl<1)throw new IllegalArgumentException();this.capacity=capacity;this.ttl=ttl;}
 public synchronized Value get(long key,String stamp,long now){var e=entries.get(key);if(e!=null&&e.expires>=now&&e.stamp.equals(stamp)){hits++;return e.value;}entries.remove(key);misses++;return null;}
 public synchronized long epoch(){return epoch;}
 public synchronized void put(long key,String stamp,long now,long observedEpoch,Value value){if(observedEpoch!=epoch||!value.error.isEmpty())return;entries.put(key,new Entry(stamp,now+ttl,value));while(entries.size()>capacity)entries.remove(entries.keySet().iterator().next());}
 public synchronized void invalidate(long key){epoch++;entries.remove(key);}
 public synchronized void clear(){entries.clear();epoch++;hits=misses=0;}
 public synchronized int size(){return entries.size();}public synchronized long hits(){return hits;}public synchronized long misses(){return misses;}
}
