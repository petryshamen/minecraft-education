package org.humanjourney.core.wrap.completion;
import java.util.*;import net.minecraft.nbt.*;import net.minecraft.resources.ResourceLocation;import net.minecraft.core.registries.*;import net.minecraft.server.level.ServerLevel;
/** Reject malformed palettes before native decoding can substitute an empty section. */
public final class CompletionRecords{
 public static void packed(int palette,long[] data,int entries,int minimumBits){
  if(palette<1||palette>entries)throw new IllegalArgumentException("invalid palette size");
  if(palette==1){
   // Native zero-bit palettes ignore storage. Imported 1.18-era chunks can retain
   // a redundant minimum-width array through DFU (4096 blocks -> 256 longs).
   // Accept only the recognized complete, all-zero representation, not arbitrary
   // ignored bytes that could conceal malformed/truncated palette storage.
   if(data.length==0)return;
   int per=64/minimumBits,expected=(entries+per-1)/per;
   if(data.length!=expected)throw new IllegalArgumentException("single-value packed array size");
   for(long value:data)if(value!=0)throw new IllegalArgumentException("single-value palette index out of range");
   return;
  }
  int bits=Math.max(minimumBits,32-Integer.numberOfLeadingZeros(palette-1)),per=64/bits;
  if(data.length!=(entries+per-1)/per)throw new IllegalArgumentException("packed array size");
  long mask=(1L<<bits)-1;
  for(int i=0;i<entries;i++)if(((data[i/per]>>>((i%per)*bits))&mask)>=palette)throw new IllegalArgumentException("palette index out of range");
 }
 public static void validate(ServerLevel level,CompoundTag tag){
  var sections=tag.getListOrEmpty("sections");if(sections.isEmpty()||sections.size()>28)throw new IllegalArgumentException("section count");
  Set<Integer> seen=new HashSet<>();
  for(var t:sections){
   if(!(t instanceof CompoundTag section))throw new IllegalArgumentException("section compound");
   int y=section.getInt("Y").orElse(Integer.MIN_VALUE);
   if(y< -5||y>20||!seen.add(y))throw new IllegalArgumentException("section Y");
   if(section.contains("block_states")){
    var states=section.getCompoundOrEmpty("block_states");var pal=states.getListOrEmpty("palette");
    if(states.contains("data")&&states.getLongArray("data").isEmpty())throw new IllegalArgumentException("block storage type");
    packed(pal.size(),states.getLongArray("data").orElse(new long[0]),4096,4);
    for(var e:pal){
     if(!(e instanceof CompoundTag state))throw new IllegalArgumentException("block palette compound");
     var id=ResourceLocation.parse(state.getStringOr("Name",""));if(!BuiltInRegistries.BLOCK.containsKey(id))throw new IllegalArgumentException("unknown block");
     var block=BuiltInRegistries.BLOCK.getValue(id);
     if(state.contains("Properties")&&state.getCompound("Properties").isEmpty())throw new IllegalArgumentException("property map type");
     var properties=state.getCompoundOrEmpty("Properties");for(var name:properties.keySet()){
      var property=block.getStateDefinition().getProperty(name);if(property==null||property.getValue(properties.getStringOr(name,"")).isEmpty())throw new IllegalArgumentException("invalid block property");
     }
    }
   }
   if(section.contains("biomes")){
    var biomes=section.getCompoundOrEmpty("biomes");var pal=biomes.getListOrEmpty("palette");
    if(biomes.contains("data")&&biomes.getLongArray("data").isEmpty())throw new IllegalArgumentException("biome storage type");
    packed(pal.size(),biomes.getLongArray("data").orElse(new long[0]),64,1);
    var registry=level.registryAccess().lookupOrThrow(Registries.BIOME);
    for(var e:pal)if(!(e instanceof StringTag name)||!registry.containsKey(ResourceLocation.parse(name.value())))throw new IllegalArgumentException("unknown biome");
   }
   for(String light:List.of("SkyLight","BlockLight"))if(section.contains(light)&&section.getByteArray(light).orElse(new byte[0]).length!=2048)throw new IllegalArgumentException("light array size");
  }
 }
 private CompletionRecords(){}
}
