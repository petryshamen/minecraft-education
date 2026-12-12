package org.humanjourney.core.wrap.completion;
/** Read-only offline palette/DFU probe. Does not start a world or complete chunks. */
import java.nio.file.*;import java.util.*;import net.minecraft.nbt.*;import net.minecraft.util.datafix.*;
public class EarthPaletteProbe {
 public static void main(String[] args)throws Exception{
  net.minecraft.SharedConstants.tryDetectVersion();
  var input=NbtIo.readCompressed(Path.of(args[0]),NbtAccounter.create(32L*1024*1024));
  int old=input.getIntOr("DataVersion",-1);
  var upgraded=input.copy();
  var context=new CompoundTag();context.putString("dimension","minecraft:overworld");upgraded.put("__context",context);
  upgraded=DataFixTypes.CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(),upgraded,Math.max(1493,old));
  upgraded.remove("__context");NbtUtils.addCurrentDataVersion(upgraded);
  NbtIo.writeCompressed(upgraded,Path.of(args[1]));
  for(var stage:List.of(input,upgraded)){
   System.out.println("version="+stage.getIntOr("DataVersion",-1)+" status="+stage.getStringOr("Status","?"));
   int containers=0;for(var t:stage.getListOrEmpty("sections"))if(t instanceof CompoundTag s)
    for(var key:List.of("block_states","biomes"))if(s.contains(key)){
     var c=s.getCompoundOrEmpty(key);int palette=c.getListOrEmpty("palette").size();var data=c.getLongArray("data").orElse(new long[0]);containers++;org.humanjourney.core.wrap.completion.CompletionRecords.packed(palette,data,key.equals("block_states")?4096:64,key.equals("block_states")?4:1);
     if(palette==1&&data.length>0)System.out.println("redundant singleton Y="+s.getIntOr("Y",-999)+" kind="+key+" longs="+data.length+" allZero="+Arrays.stream(data).allMatch(v->v==0)+" palette="+c.getListOrEmpty("palette"));
    }
   System.out.println("containers="+containers);
  }
 }
}
