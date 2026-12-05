package org.humanjourney.core.wrap.activation;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.*;
import net.minecraft.world.level.storage.LevelResource;
import org.humanjourney.core.wrap.*;
import org.humanjourney.core.wrap.safety.*;
import org.humanjourney.core.wrap.virtual.SeamlessPorts;

/** Session-owned authority, resolved before level loading; no activation from old TOML alone. */
public final class WrapActivation {
 public static final ResourceLocation RESOURCE=ResourceLocation.fromNamespaceAndPath("human_journey","core/world_wrap.json");
 private static final ActivationState MACHINE=new ActivationState();
 private static MinecraftServer server;
 private static Loaded current=new Loaded(null,"NO_MANIFEST",false);
 private static Loaded pending;
 private record Loaded(WrapManifest manifest,String error,boolean present){}
 public static final class Reload implements PreparableReloadListener {
  public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager manager,Executor background,Executor game){
   MinecraftServer owner=server;
   return CompletableFuture.supplyAsync(()->load(manager),background).thenCompose(barrier::wait).thenAcceptAsync(value->{if(owner!=null&&server==owner)pending=value;},game);
  }
 }
 private static Loaded load(ResourceManager manager){
  try{
   var resource=manager.getResource(RESOURCE);
   if(resource.isEmpty())return new Loaded(null,"NO_MANIFEST",false);
   try(var reader=resource.get().openAsReader()){
    char[] text=new char[16385];int count=0,n;while(count<text.length&&(n=reader.read(text,count,text.length-count))>0)count+=n;
    if(count>16384)return new Loaded(null,"MANIFEST_TOO_LARGE",true);
    return new Loaded(WrapManifest.parse(StrictJson.parse(new String(text,0,count))),null,true);
   }
  }catch(Exception error){String reason=error instanceof IllegalArgumentException?error.getMessage():"invalid JSON syntax or resource read";return new Loaded(null,"MANIFEST_REJECTED: "+(reason==null?"invalid data":reason.substring(0,Math.min(180,reason.length()))),true);}
 }
 private static boolean fixture(){
  if(Boolean.getBoolean("humanjourney.wrapActivation"))return false;
  if(!Boolean.getBoolean("humanjourney.safetyServer"))return false;
  try{Class.forName("org.humanjourney.core.wrap.safety.SafetyServerValidation",false,WrapActivation.class.getClassLoader());return true;}catch(ClassNotFoundException e){return false;}
 }
 public static void start(MinecraftServer value){
  server=value;pending=null;current=load(value.getResourceManager());
  if(fixture()){
   // Unshipped dedicated fixture harness retains independent protection-only regression tests.
   WrapManifest m=new WrapManifest(WrapConfig.ENABLED.get(),WrapConfig.ENABLED.get()?WrapManifest.Mode.PHYSICAL:WrapManifest.Mode.OFF,"fixture:earth","0".repeat(64),WrapConfig.ARRIVAL_INSET.get());
   current=new Loaded(m,null,true);
   MACHINE.start(new ActivationState.Request(m,null,true));return;
  }
  MACHINE.start(request(current));
 }
 private static ActivationState.Request request(Loaded value){
  if(value.error!=null||value.manifest==null)return new ActivationState.Request(null,value.error,false);
  var manifest=value.manifest;
  if(!manifest.enabled())return new ActivationState.Request(manifest,null,false);
  var root=server.getWorldPath(LevelResource.ROOT);
  var trust=net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve("human_journey_core-earth-trust.json");
  var result=TerrainIdentity.verify(root,trust,manifest);
  return new ActivationState.Request(manifest,result.valid()?null:result.reason(),result.valid());
 }
 public static boolean protectionRequested(){return fixture()?WrapConfig.PROTECTION.get():MACHINE.state().protection();}
 public static boolean physicalActive(){return MACHINE.state().mode()==WrapManifest.Mode.PHYSICAL&&EarthProtection.ready()&&pending==null;}
 public static int arrivalInset(){return current.manifest==null?0:current.manifest.arrivalInset();}
 public static void tick(){
  if(server==null||pending==null||SafetyRuntime.busy())return;
  var next=pending;pending=null;
  MACHINE.submit(request(next));MACHINE.drain(false);current=next;
  com.mojang.logging.LogUtils.getLogger().info("[HJ wrap activation] {}",status());
 }
 public static String status(){
  var s=MACHINE.state();
  return "mode="+s.mode()+" manifest_present="+current.present+" manifest_schema="+(current.manifest==null?"none":"1")+" identity_valid="+s.identityValid()+" protection_requested="+protectionRequested()+" protection_ready="+EarthProtection.ready()+" coordinate_period=24576 chunks=1536 virtualization_ready="+SeamlessPorts.ready()+" reason="+s.reason()+" pending_reload="+(pending!=null)+" protection_latched_until_restart="+(protectionRequested()&&s.mode()==WrapManifest.Mode.OFF)+" legacy_toml_activation=ignored";
 }
 public static void clear(){server=null;pending=null;current=new Loaded(null,"NO_MANIFEST",false);MACHINE.start(new ActivationState.Request(null,"STOPPED",false));}
 private WrapActivation(){}
}
