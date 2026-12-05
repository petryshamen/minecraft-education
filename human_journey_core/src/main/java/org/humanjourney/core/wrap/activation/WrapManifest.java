package org.humanjourney.core.wrap.activation;

import com.google.gson.*;
import java.util.*;

/** Only fixed, already-protected 0.18.4 Earth bounds are supported in schema 2. */
public record WrapManifest(boolean enabled,Mode mode,int arrivalInset) {
 public enum Mode {OFF,PHYSICAL,SEAMLESS}
 public static WrapManifest parse(JsonElement json){
  var o=object(json,Set.of("schema_version","enabled","mode","dimensions","x_bounds","z_bounds","arrival_inset_blocks"));
  if(integer(o,"schema_version")!=2)throw new IllegalArgumentException("unsupported world-wrap schema; use schema_version 2 without identity/id fields");
  boolean enabled=bool(o,"enabled");Mode mode;
  try{mode=Mode.valueOf(string(o,"mode"));}catch(RuntimeException e){throw new IllegalArgumentException("mode must be OFF, PHYSICAL or SEAMLESS");}
  if(enabled==(mode==Mode.OFF))throw new IllegalArgumentException("enabled and mode conflict");
  var dimensions=o.getAsJsonArray("dimensions");
  if(dimensions.size()!=1||!dimensions.get(0).isJsonPrimitive()||!dimensions.get(0).getAsJsonPrimitive().isString()||!dimensions.get(0).getAsString().equals("minecraft:overworld"))throw new IllegalArgumentException("only one Overworld dimension is supported");
  bounds(o,"x_bounds",-12288,12288);bounds(o,"z_bounds",-6144,6144);
  int inset=integer(o,"arrival_inset_blocks");if(inset<0||inset>64)throw new IllegalArgumentException("arrival inset must be 0..64");
  return new WrapManifest(enabled,mode,inset);
 }
 static void bounds(JsonObject o,String key,int low,int high){
  var a=o.getAsJsonArray(key);if(a.size()!=2||number(a.get(0))!=low||number(a.get(1))!=high)throw new IllegalArgumentException("unsupported "+key+"; existing Earth protection bounds are fixed");
 }
 public static JsonObject object(JsonElement element,Set<String> fields){
  if(element==null||!element.isJsonObject())throw new IllegalArgumentException("object required");
  var o=element.getAsJsonObject();if(!o.keySet().equals(fields))throw new IllegalArgumentException("missing/unknown fields: expected "+fields);return o;
 }
 public static int number(JsonElement e){if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException("integer required");try{return e.getAsBigDecimal().intValueExact();}catch(ArithmeticException x){throw new IllegalArgumentException("integer required");}}
 public static int integer(JsonObject o,String key){return number(o.get(key));}
 public static String string(JsonObject o,String key){var e=o.get(key);if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isString())throw new IllegalArgumentException("string required: "+key);return e.getAsString();}
 public static boolean bool(JsonObject o,String key){var e=o.get(key);if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isBoolean())throw new IllegalArgumentException("boolean required: "+key);return e.getAsBoolean();}
}
