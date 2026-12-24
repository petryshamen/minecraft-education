package org.humanjourney.core.wrap.completion;
import com.google.gson.*;import java.util.*;import org.humanjourney.core.wrap.activation.WrapManifest;
public record CompletionPolicy(boolean enabled,String error){
 public static final int MAX_QUEUE=8,MAX_RECORDS=529;public static final long MAX_INPUT=48L*1048576,MAX_ESTIMATE=352L*1048576;
 /** Estimate cap only; not a measurement or guarantee of actual peak heap. */
 public static String budgetFailure(long input,long estimate){
  if(input<0||estimate<0)return "COMPLETION_INVALID_MEMORY_ACCOUNTING";
  if(input>MAX_INPUT)return "COMPLETION_INPUT_BUDGET";
  if(estimate>MAX_ESTIMATE)return "COMPLETION_MEMORY_ESTIMATE_BUDGET";
  return "";
 }
 /** Conservative admission guard; estimates are not measured peak heap. No GC is forced. */
 public static String runtimeFailure(long estimate,long maxHeap,long usedHeap){
  if(estimate<0||estimate>MAX_ESTIMATE||usedHeap<0||maxHeap<usedHeap)return "COMPLETION_INVALID_MEMORY_ACCOUNTING";
  if(maxHeap<2L*1024*1048576)return "COMPLETION_HEAP_LIMIT: at least 2 GiB maximum heap required";
  long required=estimate*2L+128L*1048576,available=maxHeap-usedHeap;
  return available<required?"COMPLETION_HEAP_HEADROOM: available_bytes="+available+" required_bytes="+required:"";
 }
 public static boolean withinMemoryBudget(long input,long estimate){return budgetFailure(input,estimate).isEmpty();}
 public static CompletionPolicy off(){return new CompletionPolicy(false,"");}
 public static CompletionPolicy parse(JsonElement value){
  var o=WrapManifest.object(value,Set.of("schema_version","enabled","development_test_world","world_data_modifying_acknowledged","policy"));
  if(WrapManifest.integer(o,"schema_version")!=1||!WrapManifest.bool(o,"development_test_world")||!WrapManifest.bool(o,"world_data_modifying_acknowledged")||!WrapManifest.string(o,"policy").equals("no_decoration_existing_only"))throw new IllegalArgumentException("explicit development-world, world-data-modifying no-decoration policy required");
  return new CompletionPolicy(WrapManifest.bool(o,"enabled"),"");
 }
 public static boolean eligible(CompletionPolicy p,boolean preview,boolean physicalSelected,boolean protection){return p.enabled&&p.error.isEmpty()&&preview&&physicalSelected&&protection;}
}
