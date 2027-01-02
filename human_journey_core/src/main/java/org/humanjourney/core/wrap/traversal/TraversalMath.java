package org.humanjourney.core.wrap.traversal;
import org.humanjourney.core.wrap.virtual.*;
/** Original X-only chart math. No world or entity mutations. */
public final class TraversalMath{
 public static final int MAX_CHART=16;public static final double MAX_OVERSHOOT=2,MAX_ADVANCE=4;
 public record Pose(double x,double y,double z,float yaw,float pitch){public Pose{CoordinateSpace.finite(x);CoordinateSpace.finite(y);CoordinateSpace.finite(z);if(!Float.isFinite(yaw)||!Float.isFinite(pitch)||Math.abs(pitch)>90)throw new IllegalArgumentException("invalid look");}}
 public record Crossing(CoordinateFrame frame,Pose canonical,int direction){}
 public static Crossing crossing(CoordinateFrame frame,Pose server,Pose presentation){
  if(!frame.acknowledged())throw new IllegalArgumentException("unacknowledged frame");
  double local=presentation.x()-frame.chart()*24576.0;int direction=local>=12288?1:local< -12288?-1:0;
  if(direction==0)throw new IllegalArgumentException("not a crossing");
  if(direction>0?server.x()<12288-MAX_ADVANCE:server.x()>-12288+MAX_ADVANCE)throw new IllegalArgumentException("source not near seam");
  double overshoot=direction>0?local-12288:-12288-local;
  if(overshoot>MAX_OVERSHOOT||Math.abs(local-server.x())>MAX_ADVANCE||Math.abs(presentation.y()-server.y())>2||Math.abs(presentation.z()-server.z())>2)throw new IllegalArgumentException("crossing movement exceeds bounded prediction");
  if(Math.abs(presentation.z())>=6143.5)throw new IllegalArgumentException("latitude boundary");
  long chart=Math.addExact(frame.chart(),direction);if(Math.abs(chart)>MAX_CHART)throw new IllegalArgumentException("prototype chart limit");
  return new Crossing(frame.rebase(CoordinateSpace.EARTH,chart).next(),new Pose(CoordinateSpace.EARTH.canonical(local),presentation.y(),presentation.z(),presentation.yaw(),presentation.pitch()),direction);
 }
 public static double canonical(double presented){return CoordinateSpace.EARTH.canonical(presented);}
 public static int canonicalBlock(int presented){return Math.toIntExact(CoordinateSpace.EARTH.block(presented));}
 public static int chunkAlias(int canonical,double reference){int x=Math.toIntExact(CoordinateSpace.EARTH.chunk(canonical));return Math.toIntExact(x+1536L*Math.round((reference/16.0-x)/1536.0));}
 public static int blockAlias(int x,double reference){return (int)CoordinateSpace.EARTH.nearest(CoordinateSpace.EARTH.canonical(x),reference);}
 public static boolean inChart(double x,long chart){double local=x-chart*24576.0;return Double.isFinite(local)&&local>=-12288&&local<12288;}
 private TraversalMath(){}
}
