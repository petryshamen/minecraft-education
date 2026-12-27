package org.humanjourney.core.wrap.preview;
import java.util.*;import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.server.level.ServerPlayer;import net.minecraftforge.network.*;
/** Optional channel, exact version if present. Reports are observations, never world authority. */
public final class PreviewNetwork{
 public record Plan(UUID session,long epoch,boolean enabled,int radius,List<PreviewPolicy.Cell> cells,String reason){
  public Plan{Objects.requireNonNull(session);if(epoch<0||radius<0||radius>PreviewPolicy.MAX_VIEW||cells.size()>PreviewPolicy.MAX_CHUNKS||new HashSet<>(cells).size()!=cells.size()||reason.length()>160)throw new IllegalArgumentException("invalid preview plan");cells=List.copyOf(cells);}
 }
 public record Part(UUID session,long epoch,long transfer,int canonicalX,int z,int aliasX,long revision,int index,int count,int length,byte[] data,long decodedAtNanos){
  public Part(UUID session,long epoch,long transfer,int canonicalX,int z,int aliasX,long revision,int index,int count,int length,byte[] data){this(session,epoch,transfer,canonicalX,z,aliasX,revision,index,count,length,data,System.nanoTime());}
  public Part{Objects.requireNonNull(session);new PreviewPolicy.Cell(canonicalX,z,aliasX);if(epoch<0||transfer<1||revision<1||data.length>PreviewPolicy.SLICE||length<1||length>PreviewPolicy.MAX_PACKET||count!=(length+PreviewPolicy.SLICE-1)/PreviewPolicy.SLICE||index<0||index>=count||data.length!=Math.min(PreviewPolicy.SLICE,length-index*PreviewPolicy.SLICE))throw new IllegalArgumentException("invalid preview part");}
 }
 public record Report(UUID session,long epoch,boolean supported,long acknowledgedTransfer,int cached,long bytes,long lookups,long meshes,String error,long cacheGeneration,long receivingTransfer,int receivedFragments,long removals,long resets,long invalidations,long refreshFailures,String event,long clientQueueMillis,String timings){
  public Report(UUID session,long epoch,boolean supported,long acknowledgedTransfer,int cached,long bytes,long lookups,long meshes,String error,long cacheGeneration,long receivingTransfer,int receivedFragments,long removals,long resets,long invalidations,long refreshFailures,String event,long clientQueueMillis){this(session,epoch,supported,acknowledgedTransfer,cached,bytes,lookups,meshes,error,cacheGeneration,receivingTransfer,receivedFragments,removals,resets,invalidations,refreshFailures,event,clientQueueMillis,"");}
  public Report(UUID session,long epoch,boolean supported,long acknowledgedTransfer,int cached,long bytes,long lookups,long meshes,String error){this(session,epoch,supported,acknowledgedTransfer,cached,bytes,lookups,meshes,error,0,0,0,0,0,0,0,"",0);}
  public Report{Objects.requireNonNull(session);if(epoch<0||acknowledgedTransfer<0||cached<0||cached>PreviewPolicy.MAX_CHUNKS||bytes<0||bytes>PreviewPolicy.CLIENT_BYTES||lookups<0||meshes<0||error.length()>160||cacheGeneration<0||receivingTransfer<0||receivedFragments<0||receivedFragments>44||removals<0||resets<0||invalidations<0||refreshFailures<0||event.length()>160||timings.length()>320||clientQueueMillis<0||clientQueueMillis>600000)throw new IllegalArgumentException("invalid preview report");}
 }
 private static SimpleChannel channel;private static Consumer<Plan> planReceiver=p->{};private static Consumer<Part> partReceiver=p->{};
 public static void receiver(Consumer<Plan> plan,Consumer<Part> part){planReceiver=plan;partReceiver=part;}
 public static final StreamCodec<RegistryFriendlyByteBuf,Plan> PLAN=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,Plan p){b.writeUUID(p.session);b.writeLong(p.epoch);b.writeBoolean(p.enabled);b.writeVarInt(p.radius);b.writeUtf(p.reason,160);b.writeVarInt(p.cells.size());for(var c:p.cells){b.writeInt(c.canonicalX());b.writeInt(c.z());b.writeInt(c.aliasX());}}
  public Plan decode(RegistryFriendlyByteBuf b){UUID id=b.readUUID();long epoch=b.readLong();boolean enabled=b.readBoolean();int radius=b.readVarInt();String reason=b.readUtf(160);int n=b.readVarInt();if(n<0||n>PreviewPolicy.MAX_CHUNKS)throw new IllegalArgumentException("preview plan count");var cells=new ArrayList<PreviewPolicy.Cell>();for(int i=0;i<n;i++)cells.add(new PreviewPolicy.Cell(b.readInt(),b.readInt(),b.readInt()));return new Plan(id,epoch,enabled,radius,cells,reason);}
 };
 public static final StreamCodec<RegistryFriendlyByteBuf,Part> PART=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,Part p){b.writeUUID(p.session);b.writeLong(p.epoch);b.writeLong(p.transfer);b.writeInt(p.canonicalX);b.writeInt(p.z);b.writeInt(p.aliasX);b.writeLong(p.revision);b.writeVarInt(p.index);b.writeVarInt(p.count);b.writeVarInt(p.length);b.writeByteArray(p.data);}
  public Part decode(RegistryFriendlyByteBuf b){return new Part(b.readUUID(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readByteArray(PreviewPolicy.SLICE));}
 };
 public static final StreamCodec<RegistryFriendlyByteBuf,Report> REPORT=new StreamCodec<>(){
  public void encode(RegistryFriendlyByteBuf b,Report p){b.writeUUID(p.session);b.writeLong(p.epoch);b.writeBoolean(p.supported);b.writeLong(p.acknowledgedTransfer);b.writeVarInt(p.cached);b.writeLong(p.bytes);b.writeLong(p.lookups);b.writeLong(p.meshes);b.writeUtf(p.error,160);b.writeLong(p.cacheGeneration);b.writeLong(p.receivingTransfer);b.writeVarInt(p.receivedFragments);b.writeLong(p.removals);b.writeLong(p.resets);b.writeLong(p.invalidations);b.writeLong(p.refreshFailures);b.writeUtf(p.event,160);b.writeLong(p.clientQueueMillis);b.writeUtf(p.timings,320);}
  public Report decode(RegistryFriendlyByteBuf b){return new Report(b.readUUID(),b.readLong(),b.readBoolean(),b.readLong(),b.readVarInt(),b.readLong(),b.readLong(),b.readLong(),b.readUtf(160),b.readLong(),b.readLong(),b.readVarInt(),b.readLong(),b.readLong(),b.readLong(),b.readLong(),b.readUtf(160),b.readLong(),b.readUtf(320));}
 };
 public static void register(){channel=ChannelBuilder.named("human_journey_core:seam_preview").networkProtocolVersion(3).optional().simpleChannel().play().clientbound().addMain(Plan.class,PLAN,(p,c)->planReceiver.accept(p)).addMain(Part.class,PART,(p,c)->partReceiver.accept(p)).serverbound().addMain(Report.class,REPORT,(p,c)->{if(c.getSender()!=null)PreviewServer.report(c.getSender(),p);}).build();}
 public static boolean available(ServerPlayer player){return channel!=null&&channel.isRemotePresent(player.connection.getConnection());}
 public static void plan(ServerPlayer p,Plan packet){channel.send(packet,PacketDistributor.PLAYER.with(p));}
 public static void part(ServerPlayer p,Part packet){channel.send(packet,PacketDistributor.PLAYER.with(p));}
 public static void report(Report packet){channel.send(packet,PacketDistributor.SERVER.noArg());}
 private PreviewNetwork(){}
}
