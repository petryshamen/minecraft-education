package org.humanjourney.core.wrap;
import java.util.*;import java.util.function.*;import net.minecraft.server.level.ServerPlayer;import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.world.phys.Vec3;import net.minecraftforge.network.*;
/** No client class references; one active per-player nonce, maximum sixteen observed entities. */
public final class WrapProofNetwork {
 public record Probe(UUID nonce){}
 private static Consumer<Probe> receiver=p->{};private static SimpleChannel channel;private static BiConsumer<ServerPlayer,Probe> fixture;
 public static void receiver(Consumer<Probe> r){receiver=Objects.requireNonNull(r);}
 public static void fixture(BiConsumer<ServerPlayer,Probe> r){if(!Boolean.getBoolean("humanjourney.safetyServer"))throw new IllegalStateException("isolated fixture only");fixture=r;}
 public static final StreamCodec<RegistryFriendlyByteBuf,Probe> PROBE=new StreamCodec<>(){public void encode(RegistryFriendlyByteBuf b,Probe p){b.writeUUID(p.nonce);}public Probe decode(RegistryFriendlyByteBuf b){return new Probe(b.readUUID());}};
 private static void vec(RegistryFriendlyByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}private static Vec3 vec(RegistryFriendlyByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
 public static final StreamCodec<RegistryFriendlyByteBuf,WrapProof.Report> REPORT=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,WrapProof.Report p){b.writeUUID(p.nonce());b.writeUtf(p.dimension(),128);b.writeUUID(p.player());b.writeUUID(p.root());vec(b,p.playerPosition());vec(b,p.rootPosition());b.writeBoolean(p.terrain());b.writeVarInt(p.graph().size());for(var n:p.graph()){b.writeUUID(n.id());b.writeUUID(n.parent());}}
  public WrapProof.Report decode(RegistryFriendlyByteBuf b){UUID nonce=b.readUUID();String dim=b.readUtf(128);UUID player=b.readUUID(),root=b.readUUID();Vec3 pp=vec(b),rp=vec(b);boolean terrain=b.readBoolean();int count=b.readVarInt();if(count<0||count>WrapProof.MAX)throw new IllegalArgumentException("wrap proof entity count");var graph=new ArrayList<WrapProof.Node>();for(int i=0;i<count;i++)graph.add(new WrapProof.Node(b.readUUID(),b.readUUID()));return new WrapProof.Report(nonce,dim,player,root,pp,rp,terrain,graph);}
 };
 public static void register(){channel=ChannelBuilder.named("human_journey_core:wrap_transfer").networkProtocolVersion(1).simpleChannel().play().clientbound().addMain(Probe.class,PROBE,(p,c)->receiver.accept(p)).serverbound().addMain(WrapProof.Report.class,REPORT,(p,c)->{if(c.getSender()!=null)org.humanjourney.core.wrap.safety.WrapSync.accept(c.getSender(),p);}).build();}
 public static boolean available(ServerPlayer p){return fixture!=null||(channel!=null&&channel.isRemotePresent(p.connection.getConnection()));}
 public static void probe(ServerPlayer p,Probe probe){if(fixture!=null){fixture.accept(p,probe);return;}channel.send(probe,PacketDistributor.PLAYER.with(p));}
 public static void reply(WrapProof.Report proof){channel.send(proof,PacketDistributor.SERVER.noArg());}
 private WrapProofNetwork(){}
}
