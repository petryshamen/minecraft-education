package org.humanjourney.core.wrap.safety;
import java.util.*;import net.minecraft.server.level.*;import net.minecraft.world.entity.*;import net.minecraft.network.protocol.game.*;import net.minecraft.network.chat.Component;import org.humanjourney.core.wrap.*;
/** Native teleport ACK + FIFO chunk-batch fence. Never clears vanilla validation flags. */
public final class WrapSync {
 public static final class Session {final Entity root;final List<Entity> group;final List<ServerPlayer> players;final Map<ServerPlayer,Long> fences=new IdentityHashMap<>();Session(Entity root,List<Entity> group){this.root=root;this.group=group;players=group.stream().filter(e->e instanceof ServerPlayer).map(e->(ServerPlayer)e).toList();}}
 private static final Map<Entity,Session> ACTIVE=new IdentityHashMap<>();
 public static Session begin(Entity root,List<Entity> group){var s=new Session(root,group);ACTIVE.put(root,s);return s;}
 public static boolean retain(Entity entity,ServerPlayer player){return ACTIVE.values().stream().anyMatch(s->s.group.contains(entity)&&s.players.contains(player)&&player.getRootVehicle()==s.root&&entity.level()==player.level());}
 public static boolean active(ServerPlayer player){return ACTIVE.values().stream().anyMatch(s->s.players.contains(player));}
 public static long fence(long acknowledged,int outstanding){if(acknowledged<0||outstanding<0)throw new IllegalArgumentException("invalid batch state");return Math.addExact(acknowledged,outstanding);}
 public static boolean ready(Session s){
  boolean ready=true;for(var p:s.players){p.level().getChunkSource().move(p);var access=(EarthAccess)p.level().getChunkSource().chunkMap;
   boolean sent=true;for(var e:p.getRootVehicle()==s.root?s.group:List.of(p,p.getRootVehicle())){var b=e.getBoundingBox();for(int x=((int)Math.floor(b.minX))>>4;x<=((int)Math.floor(b.maxX))>>4;x++)for(int z=((int)Math.floor(b.minZ))>>4;z<=((int)Math.floor(b.maxZ))>>4;z++)sent&=access.hjEarth$tracked(p,x,z);}
   var sender=(WrapChunkSender)p.connection.chunkSender;
   if(sent&&!s.fences.containsKey(p))s.fences.put(p,fence(sender.hjWrap$ackedBatches(),sender.hjWrap$unackedBatches()));
   ready&=sent&&s.fences.containsKey(p)&&sender.hjWrap$ackedBatches()>=s.fences.get(p)&&!((WrapConnection)p.connection).hjWrap$pending()&&p.hasClientLoaded();
  }return ready;
 }
 public static void finish(Session s){
  ACTIVE.remove(s.root);for(var p:s.players){p.level().getChunkSource().move(p);
   for(var e:p.getRootVehicle()==s.root?s.group:List.<Entity>of())if(!(e instanceof ServerPlayer))p.connection.send(ClientboundTeleportEntityPacket.teleport(e.getId(),new PositionMoveRotation(e.position(),e.getDeltaMovement(),e.getYRot(),e.getXRot()),Set.of(),e.onGround()));
   for(var e:p.getRootVehicle()==s.root?s.group:List.<Entity>of())if(!e.getPassengers().isEmpty())p.connection.send(new ClientboundSetPassengersPacket(e));
   p.connection.send(new ClientboundPlayerRotationPacket(p.getYRot(),p.getXRot()));p.connection.resetPosition();if(p.getRootVehicle()!=p)((WrapConnection)p.connection).hjWrap$resetVehicle(p.getRootVehicle());
  }
 }
 public static String details(Session s){return s.players.stream().map(p->p.getUUID()+" teleport_pending="+((WrapConnection)p.connection).hjWrap$pending()+" client_loaded="+p.hasClientLoaded()+" batch_ack="+((WrapChunkSender)p.connection.chunkSender).hjWrap$ackedBatches()+" required_ack="+s.fences.get(p)+" vehicle="+(p.getVehicle()==null?"none":p.getVehicle().getUUID())).toList().toString();}
 public static void cancel(Session s,boolean disconnect){ACTIVE.remove(s.root);if(disconnect)for(var p:s.players)if(p.connection!=null)p.connection.disconnect(Component.literal("Human Journey wrap synchronization timed out. Please reconnect; server position and inventory were retained."));}
 public static void clear(){ACTIVE.clear();}
 private WrapSync(){}
}
