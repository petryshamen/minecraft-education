package org.humanjourney.core.wrap.activation;

/** Pure state machine. Protection is monotonic during a server session.
 * Disabled/removed/invalid policy stops NEW crossings after transactions drain.
 * Enabling protection for the first time requires a restart before level loading.
 */
public final class ActivationState {
 public record Request(WrapManifest manifest,String failure) {}
 public record State(WrapManifest.Mode mode,boolean protection,String reason) {}
 private State state=new State(WrapManifest.Mode.OFF,false,"NO_MANIFEST");
 private Request pending;
 public State state(){return state;}
 public boolean pending(){return pending!=null;}
 public void start(Request request){state=decide(request,false,true);pending=null;}
 public void submit(Request request){pending=request;}
 public boolean drain(boolean busy){if(pending==null||busy)return false;state=decide(pending,state.protection,false);pending=null;return true;}
 private static State decide(Request r,boolean protectedSession,boolean startup){
  if(r.failure!=null)return new State(WrapManifest.Mode.OFF,protectedSession,r.failure);
  if(r.manifest==null)return new State(WrapManifest.Mode.OFF,protectedSession,"NO_MANIFEST");
  if(!r.manifest.enabled())return new State(WrapManifest.Mode.OFF,protectedSession,"MANIFEST_OFF");
  if(r.manifest.mode()==WrapManifest.Mode.SEAMLESS)return new State(WrapManifest.Mode.OFF,protectedSession,"SEAMLESS_CAPABILITIES_UNAVAILABLE");
  if(!startup&&!protectedSession)return new State(WrapManifest.Mode.OFF,false,"RESTART_REQUIRED_FOR_PROTECTION");
  return new State(WrapManifest.Mode.PHYSICAL,true,"VALIDATED");
 }
}
