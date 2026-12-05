package org.humanjourney.core.wrap.activation;
import com.google.gson.*;
import com.google.gson.stream.*;
import java.io.*;
import java.math.BigDecimal;
import java.util.HashSet;
/** Bounded callers; duplicate keys and trailing documents must fail, not last-key-win. */
public final class StrictJson {
 public static JsonElement parse(String text)throws IOException {
  try(var r=new JsonReader(new StringReader(text))){r.setLenient(false);var value=read(r,0);if(r.peek()!=JsonToken.END_DOCUMENT)throw new IllegalArgumentException("trailing JSON");return value;}
 }
 private static JsonElement read(JsonReader r,int depth)throws IOException{
  if(depth>16)throw new IllegalArgumentException("JSON nesting limit");
  return switch(r.peek()){
   case BEGIN_OBJECT->{r.beginObject();var o=new JsonObject();var names=new HashSet<String>();while(r.hasNext()){String name=r.nextName();if(!names.add(name))throw new IllegalArgumentException("duplicate JSON field");o.add(name,read(r,depth+1));}r.endObject();yield o;}
   case BEGIN_ARRAY->{r.beginArray();var a=new JsonArray();while(r.hasNext()){if(a.size()>=128)throw new IllegalArgumentException("JSON array limit");a.add(read(r,depth+1));}r.endArray();yield a;}
   case STRING->new JsonPrimitive(r.nextString());
   case NUMBER->new JsonPrimitive(new BigDecimal(r.nextString()));
   case BOOLEAN->new JsonPrimitive(r.nextBoolean());
   case NULL->{r.nextNull();yield JsonNull.INSTANCE;}
   default->throw new IllegalArgumentException("invalid JSON token");
  };
 }
 private StrictJson(){}
}
