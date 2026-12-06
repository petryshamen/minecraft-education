package org.humanjourney.core.wrap.preview;
import com.google.gson.*;import java.util.*;import org.humanjourney.core.wrap.activation.WrapManifest;
/** Separate test-world resource plus JVM opt-in; never changes schema 2 or enables SEAMLESS. */
public record PreviewPolicy(boolean enabled){
 public static final int MAX_VIEW=8,MAX_CHUNKS=256,MAX_PLAYERS=2,MAX_POOL=256,MAX_PROOFS=8,MAX_PACKET=1048576,SLICE=24000;
 public static final long CLIENT_BYTES=32L*1048576,SERVER_BYTES=64L*1048576;
 public static PreviewPolicy parse(JsonElement json){var o=WrapManifest.object(json,Set.of("schema_version","enabled","development_test_world"));if(WrapManifest.integer(o,"schema_version")!=1||!WrapManifest.bool(o,"development_test_world"))throw new IllegalArgumentException("preview requires schema 1 development_test_world=true");return new PreviewPolicy(WrapManifest.bool(o,"enabled"));}
 public static boolean jvmOptIn(){return Boolean.getBoolean("humanjourney.wrapVisualPreview");}
 public static boolean alias(int x,int z){return (x< -768||x>=768)&&x>=-777&&x<=776&&z>=-384&&z<384;}
 private static final org.humanjourney.core.wrap.virtual.CoordinateSpace SPACE=org.humanjourney.core.wrap.virtual.CoordinateSpace.EARTH;
 public static int canonical(int alias){return Math.toIntExact(SPACE.chunk(alias));}
 public static Set<Cell> footprint(int cx,int cz,int radius){
  if(cx< -768||cx>=768||cz< -384||cz>=384||radius<2||radius>MAX_VIEW)throw new IllegalArgumentException("preview view/bounds unsupported");
  var out=new LinkedHashSet<Cell>();int r=radius+1;
  for(int x=cx-r;x<=cx+r;x++)for(int z=Math.max(-384,cz-r);z<=Math.min(383,cz+r);z++)if(alias(x,z))out.add(new Cell(canonical(x),z,x));
  if(out.size()>MAX_CHUNKS)throw new IllegalArgumentException("preview footprint budget");return Set.copyOf(out);
 }
 public record Cell(int canonicalX,int z,int aliasX){public Cell{if(!alias(aliasX,z)||canonicalX!=canonical(aliasX))throw new IllegalArgumentException("invalid canonical/alias identity");}}
}
