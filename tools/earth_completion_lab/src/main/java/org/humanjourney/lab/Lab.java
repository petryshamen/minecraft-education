package org.humanjourney.lab;
import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.status.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@Mod("hj_completion_lab")
public final class Lab {
 public static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
 public static Path root; public static Set<Long> allowed=Set.of();
 public static final Map<String,Integer> stages=new ConcurrentHashMap<>();
 public static volatile String failure="";
 public static String policy="native";
 public static final java.util.concurrent.atomic.AtomicInteger decorationsSkipped=new java.util.concurrent.atomic.AtomicInteger();
 public static MinecraftServer server;
 private static boolean ran;
 public Lab(FMLJavaModLoadingContext context){
  GatherDataEvent.getBus(context.getModBusGroup()).addListener(this::data);
  Fixture.register();
  if(Boolean.getBoolean("hj.lab")){
   try{
    root=Path.of("").toAbsolutePath().normalize();
    if(!root.toString().contains("earth-completion-lab"))throw new IllegalStateException("Lab path required");
    var config=JSON.fromJson(Files.readString(root.resolve("LAB.json")),JsonObject.class);
    if(!config.get("disposable").getAsBoolean()||config.get("generation_allowed").getAsBoolean())throw new IllegalStateException("Disposable, existing-only marker required");
    var keys=new HashSet<Long>();
    for(var e:config.getAsJsonArray("allowed")){
     var a=e.getAsJsonArray();int x=a.get(0).getAsInt(),z=a.get(1).getAsInt();
     if(x< -768||x>=768)throw new IllegalStateException("Outside canonical Earth");
     keys.add(ChunkPos.asLong(x,z));
    }
    if(keys.isEmpty()||keys.size()>2304)throw new IllegalStateException("Dataset size cap");
    allowed=Set.copyOf(keys);
    policy=config.has("policy")?config.get("policy").getAsString():"native";
    if(!Set.of("native","skip_decoration").contains(policy))throw new IllegalStateException("Unknown experiment policy");
    ServerStartedEvent.BUS.addListener(e->server=e.getServer());
    TickEvent.ServerTickEvent.Post.BUS.addListener(e->run());
   }catch(Exception e){throw new IllegalStateException("Lab cannot start",e);}
  }
 }
 private void data(GatherDataEvent e){
  try{
   var result=new LinkedHashMap<String,Object>();
   for(var s:ChunkStatus.getStatusList()){
    var step=ChunkPyramid.GENERATION_PYRAMID.getStepTo(s);
    var deps=step.accumulatedDependencies();var rings=new ArrayList<String>();
    for(int r=0;r<deps.size();r++)rings.add(deps.get(r).getName());
    result.put(s.getName(),Map.of("accumulated",rings,"write_radius",step.blockStateWriteRadius()));
   }
   Files.writeString(Path.of("NATIVE-DEPENDENCIES.json"),JSON.toJson(result));
   LogUtils.getLogger().info("HJ_LAB_NATIVE_DEPENDENCIES_OK");
  }catch(Exception ex){throw new IllegalStateException(ex);}
 }
 public static boolean active(){return Boolean.getBoolean("hj.lab");}
 public static void guard(WorldGenContext ctx,ChunkStep step,ChunkAccess chunk){
  if(!active())return;
  var pos=chunk.getPos();
  if(!ctx.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)||!allowed.contains(pos.toLong()))throw new IllegalStateException("LAB_MISSING_OR_OUTSIDE "+pos);
  if(chunk.getPersistedStatus().isBefore(step.targetStatus())){
   if(step.targetStatus().isOrBefore(ChunkStatus.CARVERS))throw new IllegalStateException("LAB_EARLY_GENERATION_BLOCKED "+pos+" "+step.targetStatus());
   stages.merge(step.targetStatus().getName(),1,Integer::sum);
  }
 }
 public static void captureBefore(ServerLevel level,CompoundTag tag){
  if(!active())return;
  var pos=new ChunkPos(tag.getIntOr("xPos",Integer.MIN_VALUE),tag.getIntOr("zPos",Integer.MIN_VALUE));
  if(!allowed.contains(pos.toLong()))throw new IllegalStateException("LAB_UNKNOWN_RECORD "+pos);
  for(var sectionTag:tag.getListOrEmpty("sections"))if(sectionTag instanceof CompoundTag section)for(var stateTag:section.getCompoundOrEmpty("block_states").getListOrEmpty("palette"))if(stateTag instanceof CompoundTag state){
   var id=net.minecraft.resources.ResourceLocation.parse(state.getStringOr("Name",""));
   if(!net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id))throw new IllegalStateException("LAB_UNKNOWN_BLOCK "+id);
  }
  write("dfu-before",pos,tag,false);
 }
 public static void write(String group,ChunkPos p,CompoundTag tag,boolean replace){
  try{
   var dir=root.resolve(group);Files.createDirectories(dir);
   var out=dir.resolve(p.x+"_"+p.z+".nbt");
   if(replace||!Files.exists(out))NbtIo.writeCompressed(tag,out);
  }catch(Exception ex){throw new IllegalStateException(ex);}
 }
 public static void captureCanonicalBefore(ServerLevel level,ChunkAccess chunk){
  if(active())write("normalized-before",chunk.getPos(),net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(level,chunk).write(),false);
 }
 public static void captureSave(ServerLevel level,ChunkAccess chunk){
  if(active())write("native-after",chunk.getPos(),net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(level,chunk).write(),true);
 }
 private void run(){
  if(server==null||ran)return;ran=true;
  long start=System.nanoTime();
  try{
   var config=JSON.fromJson(Files.readString(root.resolve("LAB.json")),JsonObject.class);
   var targets=config.getAsJsonArray("targets");
   if(targets.isEmpty()||targets.size()>4)throw new IllegalStateException("1..4 targets only");
   for(var t:targets){
    var a=t.getAsJsonArray();var c=server.overworld().getChunk(a.get(0).getAsInt(),a.get(1).getAsInt(),ChunkStatus.FULL,true);
    if(c==null||c.getPersistedStatus()!=ChunkStatus.FULL)throw new IllegalStateException("FULL not obtained");
    captureSave(server.overworld(),c);
   }
   server.saveAllChunks(false,true,true);
   Files.writeString(root.resolve("RESULT.json"),JSON.toJson(Map.of("success",true,"elapsed_ms",(System.nanoTime()-start)/1000000,"stages",stages,"scope","Forge-only disposable clone; no client gameplay","policy",policy,"decorations_skipped",decorationsSkipped.get())));
  }catch(Throwable ex){
   failure=ex.toString();LogUtils.getLogger().error("HJ_LAB_FAILED",ex);
   try{Files.writeString(root.resolve("RESULT.json"),JSON.toJson(Map.of("success",false,"failure",failure,"stages",stages)));}catch(Exception ignored){}
  }finally{server.halt(false);server=null;}
 }
}
