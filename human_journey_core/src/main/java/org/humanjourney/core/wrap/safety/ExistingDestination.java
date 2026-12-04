package org.humanjourney.core.wrap.safety;
import java.util.*;import java.util.concurrent.*;import net.minecraft.server.level.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.phys.AABB;
/** Fresh per-attempt disk proofs. Only the native minimum status is required of dependencies. */
public final class ExistingDestination implements AutoCloseable {
 private record Key(ServerLevel level,ChunkPos pos){}
 private static final Map<Key,Integer> TICKETS=new HashMap<>();
 private static final net.minecraftforge.registries.DeferredRegister<TicketType> TYPES=net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TICKET_TYPE,"human_journey_core");
 private static final net.minecraftforge.registries.RegistryObject<TicketType> TYPE=TYPES.register("earth_wrap",()->new TicketType(441,false,TicketType.TicketUse.LOADING));
 public static void register(net.minecraftforge.eventbus.api.bus.BusGroup group){TYPES.register(group);}
 private final ServerLevel level;private final List<ChunkPos> targets;private final CompletableFuture<Boolean> proof;private boolean held;private volatile boolean closed;private final List<String> audit=new ArrayList<>();
 public String failure="";
 public ExistingDestination(ServerLevel level,List<AABB> boxes){this(level,boxes,false);}
 public static ExistingDestination source(ServerLevel level,List<AABB> boxes){return new ExistingDestination(level,boxes,true);}
 public static Map<ChunkPos,ChunkStatus> requirements(List<AABB> boxes,boolean source){
  var result=new TreeMap<ChunkPos,ChunkStatus>(Comparator.comparingInt((ChunkPos p)->p.x).thenComparingInt(p->p.z));var core=new HashSet<ChunkPos>();
  for(var b:boxes){int margin=source?0:1;for(int x=((int)Math.floor(b.minX-margin))>>4;x<=((int)Math.floor(b.maxX+margin))>>4;x++)for(int z=((int)Math.floor(b.minZ-margin))>>4;z<=((int)Math.floor(b.maxZ+margin))>>4;z++)core.add(new ChunkPos(x,z));}
  var dependencies=ChunkPyramid.LOADING_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies();
  for(var pos:core){result.put(pos,ChunkStatus.FULL);if(source)continue;int radius=dependencies.getRadius();for(int x=pos.x-radius;x<=pos.x+radius;x++)for(int z=pos.z-radius;z<=pos.z+radius;z++){var p=new ChunkPos(x,z);var need=dependencies.get(Math.max(Math.abs(x-pos.x),Math.abs(z-pos.z)));result.merge(p,need,(a,b)->a.isAfter(b)?a:b);}}
  return result;
 }
 private ExistingDestination(ServerLevel level,List<AABB> boxes,boolean source){
  this.level=level;var all=requirements(boxes,source);targets=all.entrySet().stream().filter(e->e.getValue()==ChunkStatus.FULL).map(Map.Entry::getKey).toList();
  if(boxes.isEmpty()||boxes.stream().anyMatch(b->!SafetyPolicy.readable(b.minX,b.minZ)||!SafetyPolicy.readable(b.maxX,b.maxZ))||all.size()>81||targets.size()>25||all.keySet().stream().anyMatch(p->!SafetyPolicy.chunkInside(p.x,p.z))){failure="OUTSIDE_OR_BUDGET: footprint / dependency extent not supported";proof=CompletableFuture.completedFuture(false);return;}
  if(source){boolean loaded=targets.stream().allMatch(p->level.getChunkSource().getChunkNow(p.x,p.z)!=null);if(!loaded)failure="SOURCE_NOT_RESIDENT";proof=CompletableFuture.completedFuture(loaded);return;}
  if(!(level.getChunkSource().chunkMap instanceof EarthAccess map)){failure="STORAGE_BRIDGE_MISSING";proof=CompletableFuture.completedFuture(false);return;}
  CompletableFuture<Boolean> chain=CompletableFuture.completedFuture(true);
  for(var e:all.entrySet())chain=chain.thenCompose(ok->ok&&!closed?EarthProtection.inspect(map,e.getKey(),e.getValue()).thenApply(p->{synchronized(audit){if(audit.size()<24)audit.add(e.getKey()+" "+p);}if(!p.valid())failure="chunk="+e.getKey()+" role="+(e.getValue()==ChunkStatus.FULL?"collision-target":"native-dependency")+" "+p;return p.valid();}):CompletableFuture.completedFuture(false));proof=chain;
 }
 public boolean ready(){if(closed||!proof.isDone()||!proof.getNow(false))return false;if(!held){for(var pos:targets){var key=new Key(level,pos);int n=TICKETS.getOrDefault(key,0);if(n==0)level.getChunkSource().addTicketWithRadius(TYPE.get(),pos,0);TICKETS.put(key,n+1);}held=true;}return targets.stream().allMatch(p->level.getChunkSource().getChunkNow(p.x,p.z)!=null);}
 public boolean failed(){return proof.isDone()&&!proof.getNow(false);}
 public String details(){synchronized(audit){return "resident-targets="+targets.stream().filter(p->level.getChunkSource().getChunkNow(p.x,p.z)!=null).count()+"/"+targets.size()+" targets="+targets+" failure="+failure+" probes="+audit;}}
 public void close(){if(closed)return;closed=true;if(held)for(var pos:targets){var key=new Key(level,pos);int n=TICKETS.getOrDefault(key,0);if(n<=1){TICKETS.remove(key);level.getChunkSource().removeTicketWithRadius(TYPE.get(),pos,0);}else TICKETS.put(key,n-1);}}
 public static int ticketCount(){return TICKETS.size();}public static int leaseCount(){return TICKETS.values().stream().mapToInt(Integer::intValue).sum();}
 public static void clear(){for(var key:List.copyOf(TICKETS.keySet()))key.level.getChunkSource().removeTicketWithRadius(TYPE.get(),key.pos,0);TICKETS.clear();}
}
