package org.humanjourney.core.wrap.client;
import java.util.*;import net.minecraft.client.Minecraft;import net.minecraft.world.entity.Entity;import net.minecraft.world.phys.Vec3;import org.humanjourney.core.wrap.*;
/** Read-only main-thread observation of real client entities and received chunks. No GUI or position reset. */
public final class WrapProofClient {
 public static void register(){WrapProofNetwork.receiver(p->{var mc=Minecraft.getInstance();var player=mc.player;var level=mc.level;if(player==null||level==null){WrapProofNetwork.reply(new WrapProof.Report(p.nonce(),"none",WrapProof.NONE,WrapProof.NONE,Vec3.ZERO,Vec3.ZERO,false,List.of()));return;}
  var root=player.getRootVehicle();var graph=new ArrayList<WrapProof.Node>();var pending=new ArrayDeque<Entity>();var seen=new HashSet<UUID>();pending.add(root);boolean valid=true,terrain=true;
  while(!pending.isEmpty()){var e=pending.remove();if(graph.size()>=WrapProof.MAX||!seen.add(e.getUUID())||level.getEntity(e.getId())!=e){valid=false;break;}graph.add(new WrapProof.Node(e.getUUID(),e.getVehicle()==null?WrapProof.NONE:e.getVehicle().getUUID()));pending.addAll(e.getPassengers());var b=e.getBoundingBox();for(int x=((int)Math.floor(b.minX))>>4;x<=((int)Math.floor(b.maxX))>>4;x++)for(int z=((int)Math.floor(b.minZ))>>4;z<=((int)Math.floor(b.maxZ))>>4;z++)terrain&=level.getChunkSource().hasChunk(x,z)&&java.util.Arrays.stream(level.getChunk(x,z).getSections()).anyMatch(section->!section.hasOnlyAir());}
  if(!valid)graph.clear();WrapProofNetwork.reply(new WrapProof.Report(p.nonce(),level.dimension().location().toString(),player.getUUID(),root.getUUID(),player.position(),root.position(),valid&&terrain,graph));
 });}
 private WrapProofClient(){}
}
