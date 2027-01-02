package org.humanjourney.core.wrap.traversal;
import net.minecraft.server.level.ServerLevel;import net.minecraft.world.level.*;import net.minecraft.world.level.chunk.*;import net.minecraft.core.BlockPos;import net.minecraft.world.phys.AABB;import org.humanjourney.core.wrap.preview.*;
/** Compare acknowledged client geometry only in the bounded arrival/prediction corridor. */
public final class CollisionSnapshot{
 public static boolean matches(ServerLevel level,PreviewPool.Key key,byte[] data,AABB region){
  var real=level.getChunkSource().getChunkNow(key.x(),key.z());if(real==null)return false;
  int minX=Math.max(key.x()*16,(int)Math.floor(region.minX)),maxX=Math.min(key.x()*16+15,(int)Math.floor(region.maxX)),minZ=Math.max(key.z()*16,(int)Math.floor(region.minZ)),maxZ=Math.min(key.z()*16+15,(int)Math.floor(region.maxZ));
  if(minX>maxX||minZ>maxZ)return true;
  try{
   var packet=PreviewPackets.decode(data,level.registryAccess());if(packet.getX()!=key.x()||packet.getZ()!=key.z())return false;
   var copy=new LevelChunk(level,new ChunkPos(key.x(),key.z()));var reader=packet.getChunkData().getReadBuffer();try{copy.replaceWithPacketData(reader,packet.getChunkData().getHeightmaps(),consumer->{});}finally{reader.release();}
   int minY=Math.max(level.getMinY(),(int)Math.floor(region.minY)),maxY=Math.min(level.getMaxY(),(int)Math.ceil(region.maxY));
   if((long)(maxX-minX+1)*(maxZ-minZ+1)*(maxY-minY+1)>2048)return false;
   for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)for(int y=minY;y<=maxY;y++){var pos=new BlockPos(x,y,z);if(!real.getBlockState(pos).equals(copy.getBlockState(pos)))return false;}
   return true;
  }catch(RuntimeException e){return false;}
 }
 private CollisionSnapshot(){}
}
