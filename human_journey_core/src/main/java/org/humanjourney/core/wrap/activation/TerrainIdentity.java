package org.humanjourney.core.wrap.activation;

import com.google.gson.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.security.*;
import java.util.*;

/** Read-only operator attestation, not automatic geographic recognition.
 * Trust is outside the datapack/world. The operator must independently review import provenance.
 * Recheck all 16 exact stored terrain samples before any activation; never complete chunks.
 */
public final class TerrainIdentity {
 public static final int[] XS={-767,-256,256,766},ZS={-320,-128,128,320};
 public static final int MAX_RECORD=4194304;
 public record Result(boolean valid,String reason){}
 public static String sha(byte[] bytes){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}}
 public static String rootDigest(Path world)throws IOException{
  String path=world.toRealPath().toString().replace('\\','/');
  if(System.getProperty("os.name","").toLowerCase(Locale.ROOT).contains("win"))path=path.toLowerCase(Locale.ROOT);
  return sha(("hj-earth-root-v1\n"+path).getBytes(StandardCharsets.UTF_8));
 }
 public static byte[] record(Path world,int x,int z)throws IOException{
  var region=world.resolve("region").resolve("r."+Math.floorDiv(x,32)+"."+Math.floorDiv(z,32)+".mca");
  if(Files.isSymbolicLink(region))throw new IOException("linked region not authorised");
  try(var in=new RandomAccessFile(region.toFile(),"r")){
   if(in.length()<8192)throw new IOException("region header missing");
   int index=Math.floorMod(x,32)+32*Math.floorMod(z,32);in.seek(index*4L);int loc=in.readInt();long offset=(loc>>>8)*4096L;int sectors=loc&255;
   if(offset<8192||sectors==0||offset+sectors*4096L>in.length())throw new IOException("sample missing/invalid allocation");
   in.seek(offset);int len=in.readInt();if(len<2||len>MAX_RECORD||len+4L>sectors*4096L)throw new IOException("sample length invalid");
   byte[] payload=new byte[len];in.readFully(payload);int compression=payload[0]&255;
   if(compression<1||compression>3)throw new IOException("sample external/unsupported compression");
   return payload;
  }
 }
 public static Result verify(Path world,Path trust,WrapManifest manifest){
  try{
   if(!Files.isRegularFile(world.resolve("level.dat"))||!Files.isDirectory(world.resolve("region")))return new Result(false,"INVALID_WORLD");
   if(!Files.isRegularFile(trust)||Files.size(trust)>32768||Files.isSymbolicLink(trust))return new Result(false,"LOCAL_TRUST_MISSING_OR_INVALID");
   JsonObject o;
   try(var reader=Files.newBufferedReader(trust)){o=WrapManifest.object(StrictJson.parse(readLimited(reader)),Set.of("schema_version","manifest_id","root_sha256","provenance_sha256","reviewed_import","samples"));}
   if(WrapManifest.integer(o,"schema_version")!=1||!WrapManifest.bool(o,"reviewed_import"))return new Result(false,"TRUST_SCHEMA_OR_REVIEW");
   if(!WrapManifest.string(o,"manifest_id").equals(manifest.id())||!WrapManifest.string(o,"provenance_sha256").equals(manifest.provenanceSha256()))return new Result(false,"TRUST_MANIFEST_MISMATCH");
   if(!MessageDigest.isEqual(WrapManifest.string(o,"root_sha256").getBytes(StandardCharsets.US_ASCII),rootDigest(world).getBytes(StandardCharsets.US_ASCII)))return new Result(false,"WORLD_ROOT_MISMATCH");
   var samples=o.getAsJsonArray("samples");if(samples.size()!=16)return new Result(false,"SIXTEEN_DISTRIBUTED_SAMPLES_REQUIRED");
   var seen=new HashSet<String>();
   for(var element:samples){
    var sample=WrapManifest.object(element,Set.of("chunk_x","chunk_z","sha256"));int x=WrapManifest.integer(sample,"chunk_x"),z=WrapManifest.integer(sample,"chunk_z");
    int ix=near(XS,x),iz=near(ZS,z);if(ix<0||iz<0||!seen.add(ix+":"+iz))return new Result(false,"SAMPLE_DISTRIBUTION_INVALID");
    String digest=WrapManifest.string(sample,"sha256");if(!digest.matches("[0-9a-f]{64}")||!digest.equals(sha(record(world,x,z))))return new Result(false,"TERRAIN_PIN_MISMATCH");
   }
   return new Result(true,"OPERATOR_ATTESTATION_AND_TERRAIN_PINS_VALID");
  }catch(Exception e){return new Result(false,"TRUST_UNREADABLE_OR_SAMPLE_INVALID");}
 }
 private static String readLimited(Reader reader)throws IOException{char[] text=new char[32769];int n,count=0;while(count<text.length&&(n=reader.read(text,count,text.length-count))>0)count+=n;if(count>32768)throw new IOException("trust too large");return new String(text,0,count);}
 private static int near(int[] centres,int value){for(int i=0;i<centres.length;i++)if(Math.abs((long)centres[i]-value)<=8)return i;return -1;}
 private TerrainIdentity(){}
}
