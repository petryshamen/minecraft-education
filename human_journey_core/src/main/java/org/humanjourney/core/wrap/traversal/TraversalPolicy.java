package org.humanjourney.core.wrap.traversal;
import com.google.gson.*;import java.util.*;import org.humanjourney.core.wrap.activation.WrapManifest;
/** Explicit test-only capability, subordinate to the world manifest and preview. */
public record TraversalPolicy(boolean enabled,String error){
 public static TraversalPolicy off(){return new TraversalPolicy(false,"");}
 public static TraversalPolicy parse(JsonElement json){var o=WrapManifest.object(json,Set.of("schema_version","enabled","development_test_world","single_unmounted_player_only"));if(WrapManifest.integer(o,"schema_version")!=1||!WrapManifest.bool(o,"development_test_world")||!WrapManifest.bool(o,"single_unmounted_player_only"))throw new IllegalArgumentException("requires schema 1 development_test_world and single_unmounted_player_only");return new TraversalPolicy(WrapManifest.bool(o,"enabled"),"");}
}
