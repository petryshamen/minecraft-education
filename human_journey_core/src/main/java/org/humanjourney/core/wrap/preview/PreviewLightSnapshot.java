package org.humanjourney.core.wrap.preview;
import java.util.*;import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;import net.minecraft.world.level.LightLayer;import net.minecraft.world.level.chunk.DataLayer;
/** Immutable renderer-only light. Never queues data into the world's native light engine. */
public final class PreviewLightSnapshot{
 private final int min;private final DataLayer[] sky,block;
 private PreviewLightSnapshot(int min,DataLayer[] sky,DataLayer[] block){this.min=min;this.sky=sky;this.block=block;}
 public static PreviewLightSnapshot decode(ClientboundLightUpdatePacketData data,int min,int count){
  if(count<1||count>34)throw new IllegalArgumentException("light section budget");
  return new PreviewLightSnapshot(min,layers(data.getSkyYMask(),data.getEmptySkyYMask(),data.getSkyUpdates(),count),layers(data.getBlockYMask(),data.getEmptyBlockYMask(),data.getBlockUpdates(),count));
 }
 private static DataLayer[] layers(BitSet mask,BitSet empty,List<byte[]> updates,int count){
  var overlap=(BitSet)mask.clone();overlap.and(empty);
  if(mask.length()>count||empty.length()>count||!overlap.isEmpty()||mask.cardinality()!=updates.size())throw new IllegalArgumentException("invalid light masks");
  var out=new DataLayer[count];int next=0;
  for(int i=0;i<count;i++){if(mask.get(i)){byte[] data=updates.get(next++);if(data.length!=2048)throw new IllegalArgumentException("invalid light layer");out[i]=new DataLayer(data.clone());}else if(empty.get(i))out[i]=new DataLayer();}
  return out;
 }
 public int value(LightLayer layer,int x,int y,int z){
  int section=(y>>4)-min;var data=layer==LightLayer.SKY?sky:block;
  if(section>=0&&section<data.length&&data[section]!=null)return data[section].get(x&15,y&15,z&15);
  if(layer==LightLayer.BLOCK)return 0;
  // Native skylight lookup uses the bottom row of the next stored layer above a gap.
  for(int i=Math.max(0,section+1);i<data.length;i++)if(data[i]!=null)return data[i].get(x&15,0,z&15);
  return 15;
 }
}
