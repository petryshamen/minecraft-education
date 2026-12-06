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
 private PreviewPackets(){}
}
