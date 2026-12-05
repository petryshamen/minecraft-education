package org.humanjourney.core.wrap.virtual;

import java.util.UUID;

/** Original HJ algebra only. No packets, chunks, entities or persistent positions are changed. */
public record CoordinateSpace(long west,long east) {
 public static final CoordinateSpace EARTH=new CoordinateSpace(-12288,12288);
 public static final long MAX_PRESENTATION=1L<<40;
 public CoordinateSpace {
  if(west%16!=0||east%16!=0||east<=west||west< -30000000||east>30000000)throw new IllegalArgumentException("invalid aligned interval");
 }
 public long period(){return east-west;}
 public long chunkPeriod(){return period()/16;}
 public long block(long x){return west+Math.floorMod(Math.subtractExact(x,west),period());}
 public long chunk(long x){long lo=west/16;return lo+Math.floorMod(Math.subtractExact(x,lo),chunkPeriod());}
 public double canonical(double x){
  finite(x);double v=x-period()*Math.floor((x-west)/period());
  return v>=east?west:v<west?v+period():v;
 }
 public double alias(double canonical,long chart){
  finite(canonical);
  if(canonical<west||canonical>=east)throw new IllegalArgumentException("not canonical");
  double result=canonical+Math.multiplyExact(chart,period());finite(result);return result;
 }
 public long nearestChart(double canonical,double reference){
  finite(canonical);finite(reference);if(canonical<west||canonical>=east)throw new IllegalArgumentException("not canonical");
  // Equidistant aliases deterministically choose the higher X alias.
  return (long)Math.floor((reference-canonical)/period()+0.5);
 }
 public double nearest(double canonical,double reference){return alias(canonical,nearestChart(canonical,reference));}
 public Position canonical(Position p){return new Position(canonical(p.x),p.y,p.z);}
 public record Position(double x,double y,double z){public Position{finite(x);finite(y);finite(z);}}
 public record BlockIdentity(String dimension,long x,int y,int z){}
 public BlockIdentity identity(String dimension,long x,int y,int z){return new BlockIdentity(dimension,block(x),y,z);}
 /** Entity identity is independent of view aliases; never synthesize a second UUID. */
 public UUID entityIdentity(UUID canonicalId){return java.util.Objects.requireNonNull(canonicalId);}
 public static void finite(double v){if(!Double.isFinite(v)||Math.abs(v)>MAX_PRESENTATION)throw new IllegalArgumentException("non-finite or out-of-frame coordinate");}
}
