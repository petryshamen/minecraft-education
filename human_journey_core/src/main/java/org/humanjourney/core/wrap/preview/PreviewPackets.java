package org.humanjourney.core.wrap.preview;
import io.netty.buffer.Unpooled;import net.minecraft.network.*;import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;import net.minecraft.core.RegistryAccess;
/** Native 1.21.8 codec; canonical coordinates never rewritten in authoritative chunks. */
public final class PreviewPackets{
 public static byte[] encode(ClientboundLevelChunkWithLightPacket packet,RegistryAccess registries){
  var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(8192,PreviewPolicy.MAX_PACKET+1),registries);
  try{ClientboundLevelChunkWithLightPacket.STREAM_CODEC.encode(buf,packet);if(buf.readableBytes()>PreviewPolicy.MAX_PACKET)throw new IllegalArgumentException("native preview packet exceeds cap");byte[] data=new byte[buf.readableBytes()];buf.getBytes(0,data);return data;}finally{buf.release();}
 }
 public static ClientboundLevelChunkWithLightPacket decode(byte[] bytes,RegistryAccess registries){
  if(bytes.length>PreviewPolicy.MAX_PACKET)throw new IllegalArgumentException("native preview packet exceeds cap");
  var buf=new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes),registries);
  try{var result=ClientboundLevelChunkWithLightPacket.STREAM_CODEC.decode(buf);if(buf.isReadable())throw new IllegalArgumentException("trailing native chunk bytes");return result;}finally{buf.release();}
 }
 public static boolean visualEquivalent(byte[] a,byte[] b,RegistryAccess registry){return java.util.Arrays.equals(a,b)||visualEquivalent(decode(a,registry),decode(b,registry));}
 public static boolean visualEquivalent(net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket a,net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket b){
  if(a.getX()!=b.getX()||a.getZ()!=b.getZ()||!a.getChunkData().getHeightmaps().keySet().equals(b.getChunkData().getHeightmaps().keySet()))return false;
  for(var key:a.getChunkData().getHeightmaps().keySet())if(!java.util.Arrays.equals(a.getChunkData().getHeightmaps().get(key),b.getChunkData().getHeightmaps().get(key)))return false;
  var x=a.getChunkData().getReadBuffer();var y=b.getChunkData().getReadBuffer();try{if(!io.netty.buffer.ByteBufUtil.equals(x,y))return false;}finally{x.release();y.release();}
  var p=a.getLightData();var q=b.getLightData();
  if(!p.getSkyYMask().equals(q.getSkyYMask())||!p.getBlockYMask().equals(q.getBlockYMask())||!p.getEmptySkyYMask().equals(q.getEmptySkyYMask())||!p.getEmptyBlockYMask().equals(q.getEmptyBlockYMask()))return false;
  if(p.getSkyUpdates().size()!=q.getSkyUpdates().size()||p.getBlockUpdates().size()!=q.getBlockUpdates().size())return false;
  for(int i=0;i<p.getSkyUpdates().size();i++)if(!java.util.Arrays.equals(p.getSkyUpdates().get(i),q.getSkyUpdates().get(i)))return false;
  for(int i=0;i<p.getBlockUpdates().size();i++)if(!java.util.Arrays.equals(p.getBlockUpdates().get(i),q.getBlockUpdates().get(i)))return false;return true;
 }
 private PreviewPackets(){}
}
