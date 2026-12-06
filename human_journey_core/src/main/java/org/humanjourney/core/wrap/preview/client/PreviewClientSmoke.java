package org.humanjourney.core.wrap.preview.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.Minecraft;import org.humanjourney.core.wrap.preview.*;
/** Developer startup test only, excluded from installed JAR. Does not enter a gameplay world. */
public final class PreviewClientSmoke{
 private static boolean done;
 public static void tick(){
  var mc=Minecraft.getInstance();if(done||mc.screen==null||mc.getWindow()==null)return;done=true;
  try{
   if(!Path.of("").toAbsolutePath().normalize().endsWith(Path.of("build","preview-client-smoke")))throw new IllegalStateException("isolated client smoke only");
   var names=Map.of("net.minecraft.client.renderer.chunk.RenderRegionCache",PreviewHooks.Regions.class,"net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection",PreviewHooks.Sections.class,"net.minecraft.client.multiplayer.ClientChunkCache",PreviewHooks.EmptySections.class,"net.minecraft.client.multiplayer.ClientPacketListener",PreviewHooks.Listener.class,"net.minecraft.client.renderer.chunk.RenderSectionRegion",PreviewHooks.Tint.class);
   for(var pair:names.entrySet())if(!pair.getValue().isAssignableFrom(Class.forName(pair.getKey())))throw new IllegalStateException("preview Mixin missing: "+pair.getKey());
   var result=Map.of("client_mixin_targets",names.size(),"window_width",mc.getWindow().getWidth(),"world_started",false,"visual_gameplay_verified",false);
   Files.writeString(Path.of("PREVIEW_CLIENT_STARTUP_OK.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
   com.mojang.logging.LogUtils.getLogger().info("PREVIEW_CLIENT_STARTUP_OK: native Forge client and five transformed renderer/cache/light/tint targets; no gameplay world/pixel acceptance");
  }catch(Throwable error){com.mojang.logging.LogUtils.getLogger().error("PREVIEW_CLIENT_STARTUP_FAILED",error);}
  mc.stop();
 }
 private PreviewClientSmoke(){}
}
