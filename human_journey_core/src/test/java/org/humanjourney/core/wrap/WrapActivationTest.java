package org.humanjourney.core.wrap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;
import java.nio.file.*;import java.util.*;
import org.humanjourney.core.wrap.activation.*;
class WrapActivationTest {
 static String json(){return """
 {"schema_version":1,"enabled":true,"mode":"PHYSICAL","id":"human_journey:earth","dimensions":["minecraft:overworld"],"x_bounds":[-12288,12288],"z_bounds":[-6144,6144],"identity":{"method":"operator-terrain-pins-v1","provenance_sha256":"%s"},"arrival_inset_blocks":32}
 """.formatted("1".repeat(64));}
 WrapManifest manifest(){return WrapManifest.parse(JsonParser.parseString(json()));}
 ActivationState.Request valid(){return new ActivationState.Request(manifest(),null,true);}
 @Test void strictManifest(){assertEquals(WrapManifest.Mode.PHYSICAL,manifest().mode());assertEquals(32,manifest().arrivalInset());}
 @Test void unsupportedSchema(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("\"schema_version\":1","\"schema_version\":2"))));}
 @Test void unknownFieldAndWrongTypes(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("\"enabled\":true","\"enabled\":\"true\""))));assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("{\"schema_version\"","{\"unknown\":true,\"schema_version\""))));}
 @Test void unsupportedDimensionAndBounds(){for(String v:List.of(json().replace("minecraft:overworld","minecraft:the_nether"),json().replace("12288]","12289]"),json().replace("6144]","6145]")))assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(v)));}
 @Test void conflictingModeAndEnabled(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("PHYSICAL","OFF"))));}
 @Test void missingManifestDefaultsOff(){var m=new ActivationState();m.start(new ActivationState.Request(null,"NO_MANIFEST",false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());}
 @Test void verifiedEarthStartsPhysicalAndProtectionTogether(){var m=new ActivationState();m.start(valid());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());assertTrue(m.state().protection());}
 @Test void ordinaryWorldWithCopiedDatapackRejected(){var m=new ActivationState();m.start(new ActivationState.Request(manifest(),null,false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());}
 @Test void unsupportedSeamlessFailsExplicitlyWithoutPhysicalFallback(){var p=WrapManifest.parse(JsonParser.parseString(json().replace("PHYSICAL","SEAMLESS")));var m=new ActivationState();m.start(new ActivationState.Request(p,null,true));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());assertEquals("SEAMLESS_CAPABILITIES_UNAVAILABLE",m.state().reason());}
 @Test void removalCannotDisableProtectionDuringSession(){var m=new ActivationState();m.start(valid());m.submit(new ActivationState.Request(null,"NO_MANIFEST",false));assertTrue(m.drain(false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertTrue(m.state().protection());}
 @Test void reloadWaitsForWholeTransferAndWatch(){var m=new ActivationState();m.start(valid());m.submit(new ActivationState.Request(null,"MANIFEST_REJECTED",false));assertFalse(m.drain(true));assertTrue(m.pending());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());assertTrue(m.drain(false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertTrue(m.state().protection());}
 @Test void firstEnableRequiresRestart(){var m=new ActivationState();m.start(new ActivationState.Request(null,"NO_MANIFEST",false));m.submit(valid());m.drain(false);assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertEquals("RESTART_REQUIRED_FOR_PROTECTION",m.state().reason());assertFalse(m.state().protection());m.start(valid());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());}
 @Test void rejectionKeepsProtection(){var m=new ActivationState();m.start(valid());m.submit(new ActivationState.Request(manifest(),"TERRAIN_PIN_MISMATCH",false));m.drain(false);assertTrue(m.state().protection());assertEquals(WrapManifest.Mode.OFF,m.state().mode());}
 @Test void missingTrustCannotAuthorise(@org.junit.jupiter.api.io.TempDir Path root)throws Exception{Files.write(root.resolve("level.dat"),new byte[]{1});Files.createDirectory(root.resolve("region"));assertFalse(TerrainIdentity.verify(root,root.resolve("absent.json"),manifest()).valid());}
 @Test void boundedIdentityPinsRoundTripAndWrongRoot(@org.junit.jupiter.api.io.TempDir Path root)throws Exception{
  Path world=Files.createDirectory(root.resolve("world"));Files.write(world.resolve("level.dat"),new byte[]{1});Files.createDirectory(world.resolve("region"));
  var samples=new JsonArray();
  for(int x:TerrainIdentity.XS)for(int z:TerrainIdentity.ZS){
   Path region=world.resolve("region/r."+Math.floorDiv(x,32)+"."+Math.floorDiv(z,32)+".mca");byte[] bytes=new byte[12288];var buffer=java.nio.ByteBuffer.wrap(bytes);buffer.putInt((Math.floorMod(x,32)+32*Math.floorMod(z,32))*4,2*256+1);buffer.putInt(8192,3);bytes[8196]=3;bytes[8197]=10;bytes[8198]=0;Files.write(region,bytes);
   var entry=new JsonObject();entry.addProperty("chunk_x",x);entry.addProperty("chunk_z",z);entry.addProperty("sha256",TerrainIdentity.sha(TerrainIdentity.record(world,x,z)));samples.add(entry);
  }
  var trust=new JsonObject();trust.addProperty("schema_version",1);trust.addProperty("manifest_id",manifest().id());trust.addProperty("root_sha256",TerrainIdentity.rootDigest(world));trust.addProperty("provenance_sha256","1".repeat(64));trust.addProperty("reviewed_import",true);trust.add("samples",samples);Path file=root.resolve("trust.json");Files.writeString(file,trust.toString());
  assertTrue(TerrainIdentity.verify(world,file,manifest()).valid());
  Path other=Files.createDirectory(root.resolve("other"));Files.write(other.resolve("level.dat"),new byte[]{1});Files.createDirectory(other.resolve("region"));assertEquals("WORLD_ROOT_MISMATCH",TerrainIdentity.verify(other,file,manifest()).reason());
  Path changed=world.resolve("region/r."+Math.floorDiv(TerrainIdentity.XS[0],32)+"."+Math.floorDiv(TerrainIdentity.ZS[0],32)+".mca");byte[] b=Files.readAllBytes(changed);b[8198]=1;Files.write(changed,b);assertEquals("TERRAIN_PIN_MISMATCH",TerrainIdentity.verify(world,file,manifest()).reason());
 }
 @Test void dedicatedServerIsolationAndLegacyConfigIgnored()throws Exception{Path root=Path.of(System.getProperty("humanjourney.projectDir","."));String src=Files.readString(root.resolve("src/main/java/org/humanjourney/core/wrap/activation/WrapActivation.java"));assertFalse(src.contains("net.minecraft.client"));assertTrue(src.contains("legacy_toml_activation=ignored"));assertTrue(src.contains("SafetyRuntime.busy()"));assertTrue(src.contains("MANIFEST_TOO_LARGE"));}
}
