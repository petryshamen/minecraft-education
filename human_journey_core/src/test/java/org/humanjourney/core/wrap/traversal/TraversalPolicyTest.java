package org.humanjourney.core.wrap.traversal;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import com.google.gson.*;
class TraversalPolicyTest{
 static JsonObject valid(){return JsonParser.parseString("{\"schema_version\":1,\"enabled\":true,\"development_test_world\":true,\"single_unmounted_player_only\":true}").getAsJsonObject();}
 @Test void explicitDevelopmentOptIn(){assertTrue(TraversalPolicy.parse(valid()).enabled());assertFalse(TraversalPolicy.off().enabled());}
 @Test void disabled(){var j=valid();j.addProperty("enabled",false);assertFalse(TraversalPolicy.parse(j).enabled());}
 @Test void rejectUnsupportedSchema(){var j=valid();j.addProperty("schema_version",2);assertThrows(IllegalArgumentException.class,()->TraversalPolicy.parse(j));}
 @Test void rejectUnknownFields(){var j=valid();j.addProperty("vehicles",true);assertThrows(IllegalArgumentException.class,()->TraversalPolicy.parse(j));}
 @Test void requireDevelopmentAndSinglePlayer(){for(var key:java.util.List.of("development_test_world","single_unmounted_player_only")){var j=valid();j.addProperty(key,false);assertThrows(IllegalArgumentException.class,()->TraversalPolicy.parse(j));}}
 @Test void rejectMissingSettings(){var j=valid();j.remove("enabled");assertThrows(IllegalArgumentException.class,()->TraversalPolicy.parse(j));}
}
