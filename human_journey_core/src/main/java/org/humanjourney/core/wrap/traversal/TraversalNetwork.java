package org.humanjourney.core.wrap.traversal;
import java.util.*;import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.server.level.ServerPlayer;import net.minecraftforge.network.*;
/** Optional exact-version protocol. All movement decisions remain server authoritative. */
public final class TraversalNetwork{
 public static final int HELLO=0,COMMIT=1,RELEASE=2,HELD=3,OFF=4;
 public record Control(UUID session,long epoch,long chart,int kind,TraversalMath.Pose pose,String reason){public Control{Objects.requireNonNull(session);Objects.requireNonNull(pose);if(epoch<0||(chart< -TraversalMath.MAX_CHART||chart>TraversalMath.MAX_CHART)||kind<0||kind>4||reason.length()>160)throw new IllegalArgumentException("invalid traversal control");}}
 public record Response(UUID session,long epoch,long sequence,int kind,TraversalMath.Pose pose,String error){public Response{Objects.requireNonNull(session);Objects.requireNonNull(pose);if(epoch<0||sequence<0||kind<0||kind>3||error.length()>160)throw new IllegalArgumentException("invalid traversal response");}}
 private static SimpleChannel channel;private static Consumer<Control> receiver=p->{};
 public static void receiver(Consumer<Control> value){receiver=value;}
 private static void pose(RegistryFriendlyByteBuf b,TraversalMath.Pose p){b.writeDouble(p.x());b.writeDouble(p.y());b.writeDouble(p.z());b.writeFloat(p.yaw());b.writeFloat(p.pitch());}
 private static TraversalMath.Pose pose(RegistryFriendlyByteBuf b){return new TraversalMath.Pose(b.readDouble(),b.readDouble(),b.readDouble(),b.readFloat(),b.readFloat());}
 public static final StreamCodec<RegistryFriendlyByteBuf,Control> CONTROL=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,Control p){b.writeUUID(p.session);b.writeLong(p.epoch);b.writeLong(p.chart);b.writeVarInt(p.kind);pose(b,p.pose);b.writeUtf(p.reason,160);}
  public Control decode(RegistryFriendlyByteBuf b){return new Control(b.readUUID(),b.readLong(),b.readLong(),b.readVarInt(),pose(b),b.readUtf(160));}
 };
 public static final StreamCodec<RegistryFriendlyByteBuf,Response> RESPONSE=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,Response p){b.writeUUID(p.session);b.writeLong(p.epoch);b.writeLong(p.sequence);b.writeVarInt(p.kind);pose(b,p.pose);b.writeUtf(p.error,160);}
  public Response decode(RegistryFriendlyByteBuf b){return new Response(b.readUUID(),b.readLong(),b.readLong(),b.readVarInt(),pose(b),b.readUtf(160));}
 };
 public static void register(){channel=ChannelBuilder.named("human_journey_core:seam_traversal").networkProtocolVersion(1).optional().simpleChannel().play().clientbound().addMain(Control.class,CONTROL,(p,c)->receiver.accept(p)).serverbound().addMain(Response.class,RESPONSE,(p,c)->{if(c.getSender()!=null)TraversalServer.response(c.getSender(),p);}).build();}
 public static boolean available(ServerPlayer p){return channel!=null&&channel.isRemotePresent(p.connection.getConnection());}
 public static void control(ServerPlayer p,Control q){channel.send(q,PacketDistributor.PLAYER.with(p));}
 public static void response(Response q){channel.send(q,PacketDistributor.SERVER.noArg());}
 private TraversalNetwork(){}
}
