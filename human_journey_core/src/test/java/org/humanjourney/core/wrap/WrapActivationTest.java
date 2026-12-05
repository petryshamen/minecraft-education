package org.humanjourney.core.wrap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;
import java.nio.file.*;import java.util.*;
import org.humanjourney.core.wrap.activation.*;
class WrapActivationTest {
 static String json(){return """
 {"schema_version":2,"enabled":true,"mode":"PHYSICAL","dimensions":["minecraft:overworld"],"x_bounds":[-12288,12288],"z_bounds":[-6144,6144],"arrival_inset_blocks":32}
 """;}
 WrapManifest manifest(){return WrapManifest.parse(JsonParser.parseString(json()));}
 ActivationState.Request valid(){return new ActivationState.Request(manifest(),null);}
 @Test void strictManifest(){assertEquals(WrapManifest.Mode.PHYSICAL,manifest().mode());assertEquals(32,manifest().arrivalInset());}
 @Test void unsupportedSchema(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("\"schema_version\":2","\"schema_version\":1"))));}
 @Test void unknownFieldAndWrongTypes(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("\"enabled\":true","\"enabled\":\"true\""))));assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("{\"schema_version\"","{\"unknown\":true,\"schema_version\""))));}
 @Test void unsupportedDimensionAndBounds(){for(String v:List.of(json().replace("minecraft:overworld","minecraft:the_nether"),json().replace("12288]","12289]"),json().replace("6144]","6145]")))assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(v)));}
 @Test void conflictingModeAndEnabled(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("PHYSICAL","OFF"))));}
 @Test void missingManifestDefaultsOff(){var m=new ActivationState();m.start(new ActivationState.Request(null,"NO_MANIFEST"));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());}
 @Test void validDatapackAloneActivatesPhysicalAndProtection(){var m=new ActivationState();m.start(valid());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());assertTrue(m.state().protection());}
 @Test void disabledManifestDefaultsOff(){var p=WrapManifest.parse(JsonParser.parseString(json().replace("\"enabled\":true","\"enabled\":false").replace("PHYSICAL","OFF")));var m=new ActivationState();m.start(new ActivationState.Request(p,null));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());}
 @Test void unsupportedSeamlessHasNoPhysicalFallback(){var p=WrapManifest.parse(JsonParser.parseString(json().replace("PHYSICAL","SEAMLESS")));var m=new ActivationState();m.start(new ActivationState.Request(p,null));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertFalse(m.state().protection());assertEquals("SEAMLESS_CAPABILITIES_UNAVAILABLE",m.state().reason());}
 @Test void removalCannotDisableProtectionDuringSession(){var m=new ActivationState();m.start(valid());m.submit(new ActivationState.Request(null,"NO_MANIFEST"));assertTrue(m.drain(false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertTrue(m.state().protection());}
 @Test void reloadWaitsForWholeTransferAndWatch(){var m=new ActivationState();m.start(valid());m.submit(new ActivationState.Request(null,"MANIFEST_REJECTED"));assertFalse(m.drain(true));assertTrue(m.pending());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());assertTrue(m.drain(false));assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertTrue(m.state().protection());}
 @Test void firstEnableRequiresRestart(){var m=new ActivationState();m.start(new ActivationState.Request(null,"NO_MANIFEST"));m.submit(valid());m.drain(false);assertEquals(WrapManifest.Mode.OFF,m.state().mode());assertEquals("RESTART_REQUIRED_FOR_PROTECTION",m.state().reason());assertFalse(m.state().protection());m.start(valid());assertEquals(WrapManifest.Mode.PHYSICAL,m.state().mode());}
 @Test void malformedManifestRejectsSafelyAndKeepsExistingProtection(){var m=new ActivationState();m.start(new ActivationState.Request(null,"MANIFEST_REJECTED"));assertFalse(m.state().protection());assertEquals(WrapManifest.Mode.OFF,m.state().mode());m.start(valid());m.submit(new ActivationState.Request(null,"MANIFEST_REJECTED"));m.drain(false);assertTrue(m.state().protection());assertEquals(WrapManifest.Mode.OFF,m.state().mode());}
 @Test void identityIsNotPartOfSchema(){assertThrows(IllegalArgumentException.class,()->WrapManifest.parse(JsonParser.parseString(json().replace("{\"schema_version\"","{\"identity\":{},\"schema_version\""))));}
 @Test void dedicatedServerIsolationAndNoTrustRequirement()throws Exception{Path root=Path.of(System.getProperty("humanjourney.projectDir","."));String src=Files.readString(root.resolve("src/main/java/org/humanjourney/core/wrap/activation/WrapActivation.java"));assertFalse(src.contains("net.minecraft.client"));assertFalse(src.contains("TerrainIdentity"));assertFalse(src.contains("FMLPaths"));assertTrue(src.contains("activation=datapack-only"));assertTrue(src.contains("SafetyRuntime.busy()"));assertTrue(src.contains("MANIFEST_TOO_LARGE"));}
}
