package org.humanjourney.core.wrap.completion;
import com.google.gson.*;import java.util.*;import org.humanjourney.core.wrap.activation.WrapManifest;
public record CompletionPolicy(boolean enabled,String error){
 public static final int MAX_QUEUE=8,MAX_RECORDS=529;public static final long MAX_INPUT=32L*1048576,MAX_ESTIMATE=288L*1048576;
 /** Estimate cap only; not a measurement or guarantee of actual peak heap. */
 public static boolean withinMemoryBudget(long input,long estimate){return input>=0&&estimate>=0&&input<=MAX_INPUT&&estimate<=MAX_ESTIMATE;}
 public static CompletionPolicy off(){return new CompletionPolicy(false,"");}
 public static CompletionPolicy parse(JsonElement value){
  var o=WrapManifest.object(value,Set.of("schema_version","enabled","development_test_world","world_data_modifying_acknowledged","policy"));
  if(WrapManifest.integer(o,"schema_version")!=1||!WrapManifest.bool(o,"development_test_world")||!WrapManifest.bool(o,"world_data_modifying_acknowledged")||!WrapManifest.string(o,"policy").equals("no_decoration_existing_only"))throw new IllegalArgumentException("explicit development-world, world-data-modifying no-decoration policy required");
  return new CompletionPolicy(WrapManifest.bool(o,"enabled"),"");
 }
 public static boolean eligible(CompletionPolicy p,boolean preview,boolean physicalSelected,boolean protection){return p.enabled&&p.error.isEmpty()&&preview&&physicalSelected&&protection;}
}
