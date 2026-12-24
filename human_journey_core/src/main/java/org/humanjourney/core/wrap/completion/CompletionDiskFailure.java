package org.humanjourney.core.wrap.completion;
import java.nio.*;import java.nio.channels.FileChannel;import java.nio.file.*;import java.io.IOException;import net.minecraft.world.level.ChunkPos;
/** Failure-only read-only inspection. Native empty reads are not proof that a slot is absent. */
public final class CompletionDiskFailure{
 public static String emptyNativeRead(Path region,ChunkPos p){
  Path file=region.resolve("r."+Math.floorDiv(p.x,32)+"."+Math.floorDiv(p.z,32)+".mca");
  try(var channel=FileChannel.open(file,StandardOpenOption.READ)){
   long size=channel.size();if(size<8192)return "DISK_CORRUPT_RECORD "+p+" short region header";
   ByteBuffer head=ByteBuffer.allocate(8192);if(!read(channel,head,0))return "DISK_CORRUPT_RECORD "+p+" truncated region header";
   int slot=Math.floorMod(p.x,32)+32*Math.floorMod(p.z,32),loc=head.getInt(slot*4);
   if(loc==0)return "DISK_MISSING "+p+" absent location-table slot";
   long offset=Integer.toUnsignedLong(loc)>>>8;int sectors=loc&255;
   if(offset<2||sectors==0||(offset+sectors)*4096L>size)return "DISK_CORRUPT_RECORD "+p+" invalid/truncated allocated sectors";
   ByteBuffer prefix=ByteBuffer.allocate(5);if(!read(channel,prefix,offset*4096L))return "DISK_CORRUPT_RECORD "+p+" truncated record prefix";
   int length=prefix.getInt(0),mode=Byte.toUnsignedInt(prefix.get(4));
   if(length<1||length+4L>sectors*4096L)return "DISK_CORRUPT_RECORD "+p+" invalid record length";
   if((mode&128)!=0){
    if(length!=1)return "DISK_CORRUPT_RECORD "+p+" invalid external stub";
    var external=region.resolve("c."+p.x+"."+p.z+".mcc");
    try(var payload=FileChannel.open(external,StandardOpenOption.READ)){if(payload.size()==0)return "DISK_CORRUPT_RECORD "+p+" empty external payload";}
    catch(NoSuchFileException e){return "DISK_MISSING_EXTERNAL "+p;}
   }
   // Allocation alone cannot establish valid compression/NBT. Keep native failure closed.
   return "DISK_UNREADABLE_RECORD "+p+" allocated record returned no native NBT; inspect storage error/offline audit";
  }catch(NoSuchFileException e){return "DISK_MISSING "+p+" absent region";}
   catch(AccessDeniedException e){return "DISK_INACCESSIBLE "+p;}
   catch(IOException|SecurityException e){return "DISK_READ_FAILURE "+p+" "+e.getClass().getSimpleName();}
 }
 private static boolean read(FileChannel c,ByteBuffer b,long offset)throws IOException{
  while(b.hasRemaining()){int n=c.read(b,offset+b.position());if(n<=0)return false;}b.flip();return true;
 }
 private CompletionDiskFailure(){}
}
