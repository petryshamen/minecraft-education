package org.humanjourney.core.wrap;
import java.util.*;import net.minecraft.world.phys.Vec3;
/** Bounded observations, not authority to move or mount any entity. */
public final class WrapProof {
 public static final UUID NONE=new UUID(0,0);public static final int MAX=16;
 public record Node(UUID id,UUID parent){public Node{Objects.requireNonNull(id);Objects.requireNonNull(parent);}}
 public record Report(UUID nonce,String dimension,UUID player,UUID root,Vec3 playerPosition,Vec3 rootPosition,boolean terrain,List<Node> graph){public Report{Objects.requireNonNull(nonce);Objects.requireNonNull(player);Objects.requireNonNull(root);if(dimension==null||dimension.length()>128||graph==null||graph.size()>MAX||!finite(playerPosition)||!finite(rootPosition))throw new IllegalArgumentException("invalid wrap proof");graph=List.copyOf(graph);if(graph.stream().map(Node::id).distinct().count()!=graph.size())throw new IllegalArgumentException("duplicate proof entity");}}
 public static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z)&&Math.abs(p.x)<=30000000&&Math.abs(p.y)<=30000000&&Math.abs(p.z)<=30000000;}
 public static String validate(Report p,String dimension,UUID player,UUID root,List<Node> graph,Vec3 playerPosition,Vec3 rootPosition){if(!p.dimension.equals(dimension))return "DIMENSION_MISMATCH";if(!p.player.equals(player))return "PLAYER_IDENTITY_MISMATCH";if(!p.root.equals(root))return "CLIENT_MOUNT_MISMATCH";if(!new HashSet<>(p.graph).equals(new HashSet<>(graph)))return "CLIENT_PASSENGER_GRAPH_MISMATCH";if(!p.terrain)return "CLIENT_DESTINATION_CHUNKS_MISSING";if(!near(p.rootPosition,rootPosition)||!near(p.playerPosition,playerPosition))return "CLIENT_POSITION_MISMATCH";return "OK";}
 public static boolean watchMatches(Report p,String dimension,UUID player,UUID root,List<Node> graph){return p.dimension.equals(dimension)&&p.player.equals(player)&&p.root.equals(root)&&new HashSet<>(p.graph).equals(new HashSet<>(graph))&&p.terrain&&org.humanjourney.core.wrap.safety.SafetyPolicy.readable(p.playerPosition.x,p.playerPosition.z)&&org.humanjourney.core.wrap.safety.SafetyPolicy.readable(p.rootPosition.x,p.rootPosition.z);}
 public static boolean near(Vec3 a,Vec3 b){return Math.abs(a.x-b.x)<=.75&&Math.abs(a.z-b.z)<=.75&&Math.abs(a.y-b.y)<=1.5;}
 private WrapProof(){}
}
