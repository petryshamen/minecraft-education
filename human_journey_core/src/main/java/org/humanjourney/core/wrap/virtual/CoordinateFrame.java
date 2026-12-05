package org.humanjourney.core.wrap.virtual;
import java.util.UUID;
/** Future protocol contract only; not registered on the network. Frame ACK fences all gameplay. */
public record CoordinateFrame(UUID session,long epoch,long chart,boolean acknowledged) {
 public CoordinateFrame {java.util.Objects.requireNonNull(session);if(epoch<0||chart< -1000000||chart>1000000)throw new IllegalArgumentException("invalid frame");}
 public static CoordinateFrame begin(UUID session){return new CoordinateFrame(session,0,0,false);}
 public CoordinateFrame acknowledge(UUID id,long packetEpoch){if(!session.equals(id)||epoch!=packetEpoch)throw new IllegalArgumentException("stale/wrong frame acknowledgement");return new CoordinateFrame(session,epoch,chart,true);}
 public void requirePacket(UUID id,long packetEpoch){if(!acknowledged||!session.equals(id)||epoch!=packetEpoch)throw new IllegalArgumentException("stale, wrong-session or unacknowledged packet");}
 public double present(CoordinateSpace space,double canonical){return space.alias(canonical,chart);}
 public double decode(CoordinateSpace space,UUID id,long packetEpoch,double presented){requirePacket(id,packetEpoch);return space.canonical(presented);}
 public Rebase rebase(CoordinateSpace space,long newChart){
  if(!acknowledged)throw new IllegalStateException("previous frame is not acknowledged");
  var next=new CoordinateFrame(session,Math.incrementExact(epoch),newChart,false);
  double delta=Math.multiplyExact(Math.subtractExact(newChart,chart),space.period());
  CoordinateSpace.finite(delta);return new Rebase(next,delta);
 }
 public boolean needsRebase(CoordinateSpace space){return Math.abs(Math.multiplyExact(chart,space.period()))>=(1L<<24);}
 public record Rebase(CoordinateFrame next,double presentationDelta){}
}
