package org.humanjourney.core.wrap.preview;
import java.util.*;
/** Bounded server-side preparation plan; no client geometry or protocol changes. */
public final class SeamDemand{
 public static final int MAX_AHEAD_BLOCKS=192;
 public static int approachChunks(int radius){return Math.max(12,2*radius+8);}
 public static int approachChunks(int radius,double speed,double leadTicks){return Math.min(48,approachChunks(radius)+(int)Math.ceil(Math.min(MAX_AHEAD_BLOCKS,Math.abs(speed)*leadTicks)/16));}
 public static double leadTicks(double nativeMillis,double proofMillis){return Math.max(80,Math.min(240,(nativeMillis+proofMillis)*3/50));}
 public static Map<PreviewPool.Key,Integer> plan(double x,double z,double vx,double vz,int radius,Set<PreviewPolicy.Cell> visible,boolean prefetch){
  return plan(x,z,vx,vz,radius,visible,prefetch,80);
 }
 public static Map<PreviewPool.Key,Integer> plan(double x,double z,double vx,double vz,int radius,Set<PreviewPolicy.Cell> visible,boolean prefetch,double leadTicks){
  leadTicks=Math.max(80,Math.min(240,leadTicks));var out=new HashMap<PreviewPool.Key,Integer>();int side=x>=0?1:-1;double distance=12288-Math.abs(x);
  boolean nearby=distance<=approachChunks(radius,vx,leadTicks)*16.0,retreating=side*vx< -0.03&&Math.abs(vz)<0.03&&distance>(radius+3)*16.0;
  int cz=(int)Math.floor(z/16.0),predicted=(int)Math.floor((z+Math.max(-MAX_AHEAD_BLOCKS,Math.min(MAX_AHEAD_BLOCKS,vz*leadTicks)))/16.0);predicted=Math.max(-384,Math.min(383,predicted));
  if(prefetch&&nearby&&!retreating){
   for(var c:PreviewPolicy.footprint(side>0?767:-768,predicted,radius))add(out,c,cz,predicted,false,vz);
  }
  for(var c:visible)add(out,c,cz,predicted,true,vz);
  var live=new HashSet<PreviewPool.Key>();for(var cell:visible)live.add(new PreviewPool.Key(cell.canonicalX(),cell.z()));
  var ordered=out.entrySet().stream().sorted(Comparator.<Map.Entry<PreviewPool.Key,Integer>>comparingInt(e->live.contains(e.getKey())?0:1).thenComparing(Map.Entry.comparingByValue()).thenComparingInt(e->e.getKey().x()).thenComparingInt(e->e.getKey().z())).limit(PreviewPolicy.MAX_CHUNKS).toList();
  var bounded=new LinkedHashMap<PreviewPool.Key,Integer>();for(var e:ordered)bounded.put(e.getKey(),e.getValue());return bounded;
 }
 private static void add(Map<PreviewPool.Key,Integer> out,PreviewPolicy.Cell c,int current,int predicted,boolean visible,double vz){
  int edge=Math.min(Math.abs(c.aliasX()-768),Math.abs(c.aliasX()+769));boolean ahead=edge<=2&&Math.abs(c.z()-predicted)<=2&&(Math.abs(vz)<0.03||Math.signum(c.z()-current)==Math.signum(vz)||c.z()==current);
  int tier=ahead?0:visible?1:2,score=tier*10000+Math.abs(c.z()-predicted)*32+edge*8;
  out.merge(new PreviewPool.Key(c.canonicalX(),c.z()),score,Math::min);
 }
 private SeamDemand(){}
}
