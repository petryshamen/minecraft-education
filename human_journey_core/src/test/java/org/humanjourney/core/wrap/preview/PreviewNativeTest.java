package org.humanjourney.core.wrap.preview;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;import java.util.*;
import io.netty.buffer.Unpooled;import net.minecraft.core.*;import net.minecraft.core.registries.*;import net.minecraft.resources.*;import net.minecraft.network.*;import net.minecraft.network.protocol.game.*;
import net.minecraft.world.level.*;import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.chunk.status.*;import net.minecraft.world.level.block.Blocks;import net.minecraft.world.level.biome.*;import net.minecraft.world.level.lighting.*;import com.mojang.serialization.Lifecycle;
class PreviewNativeTest{
 static MockedStatic<net.minecraftforge.fml.ModLoader> loader;static RegistryAccess.Frozen registries;
 @BeforeAll static void init(){loader=mockStatic(net.minecraftforge.fml.ModLoader.class);loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 // Forge fills native block-state IDs at registry freeze; plain JUnit has no mod-loading freeze.
 for(var block:BuiltInRegistries.BLOCK)for(var state:block.getStateDefinition().getPossibleStates())if(net.minecraft.world.level.block.Block.BLOCK_STATE_REGISTRY.getId(state)<0)net.minecraft.world.level.block.Block.BLOCK_STATE_REGISTRY.add(state);
 var biome=new MappedRegistry<Biome>(Registries.BIOME,Lifecycle.stable());biome.register(Biomes.PLAINS,net.minecraft.data.registries.VanillaRegistries.createLookup().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS).value(),RegistrationInfo.BUILT_IN);biome.freeze();registries=new RegistryAccess.ImmutableRegistryAccess(List.of(biome)).freeze();}
 @AfterAll static void finish(){loader.close();}
 Level level(){var l=mock(Level.class);when(l.registryAccess()).thenReturn(registries);when(l.getMinY()).thenReturn(-64);when(l.getHeight()).thenReturn(384);when(l.getMaxY()).thenReturn(320);when(l.getSectionsCount()).thenReturn(24);when(l.getMinSectionY()).thenReturn(-4);when(l.getMaxSectionY()).thenReturn(19);when(l.getSectionYFromSectionIndex(anyInt())).thenAnswer(a->a.getArgument(0,Integer.class)-4);when(l.getSectionIndex(anyInt())).thenAnswer(a->(a.getArgument(0,Integer.class)+64)>>4);return l;}
 ClientboundLevelChunkWithLightPacket packet(LevelChunk source){
  var engine=mock(LevelLightEngine.class);when(engine.getMinLightSection()).thenReturn(-5);when(engine.getLightSectionCount()).thenReturn(26);
  var sky=mock(LayerLightEventListener.class);var block=mock(LayerLightEventListener.class);
  when(engine.getLayerListener(LightLayer.SKY)).thenReturn(sky);when(engine.getLayerListener(LightLayer.BLOCK)).thenReturn(block);
  byte[] light=new byte[2048];Arrays.fill(light,(byte)0xff);when(sky.getDataLayerData(any(SectionPos.class))).thenReturn(new DataLayer(light));when(block.getDataLayerData(any(SectionPos.class))).thenReturn(new DataLayer());
  return new ClientboundLevelChunkWithLightPacket(source,engine,null,null);
 }
 @Test void rendererLightSnapshotIsDetachedAndImmutable(){
  var data=mock(ClientboundLightUpdatePacketData.class);var sky=new BitSet();sky.set(1);var empty=new BitSet();empty.set(0);
  byte[] values=new byte[2048];Arrays.fill(values,(byte)0xab);
  when(data.getSkyYMask()).thenReturn(sky);when(data.getEmptySkyYMask()).thenReturn(empty);when(data.getSkyUpdates()).thenReturn(List.of(values));when(data.getBlockYMask()).thenReturn(new BitSet());when(data.getEmptyBlockYMask()).thenReturn(new BitSet());when(data.getBlockUpdates()).thenReturn(List.of());
  var snapshot=PreviewLightSnapshot.decode(data,-1,3);Arrays.fill(values,(byte)0);
  assertEquals(11,snapshot.value(LightLayer.SKY,0,0,0));assertEquals(10,snapshot.value(LightLayer.SKY,1,0,0));assertEquals(0,snapshot.value(LightLayer.SKY,0,-1,0));assertEquals(15,snapshot.value(LightLayer.SKY,0,32,0));assertEquals(0,snapshot.value(LightLayer.BLOCK,0,0,0));
 }
 @Test void lightSnapshotRejectsMalformedMasks(){
  var data=mock(ClientboundLightUpdatePacketData.class);var bad=new BitSet();bad.set(34);when(data.getSkyYMask()).thenReturn(bad);when(data.getEmptySkyYMask()).thenReturn(new BitSet());when(data.getSkyUpdates()).thenReturn(List.of());
  assertThrows(IllegalArgumentException.class,()->PreviewLightSnapshot.decode(data,-5,26));assertThrows(IllegalArgumentException.class,()->PreviewLightSnapshot.decode(data,-5,35));
 }
 @Test void exportExactNativePreviewRouteContract()throws Exception{
  var result=new LinkedHashMap<String,Object>();
  for(var side:List.of("east","west")){
   var merged=new HashMap<ChunkPos,ChunkStatus>();for(var cell:PreviewPolicy.footprint(side.equals("east")?767:-768,-124,4))for(var r:PreviewBackend.requirements(new ChunkPos(cell.canonicalX(),cell.z())).entrySet())merged.merge(r.getKey(),r.getValue(),(a,b)->a.isAfter(b)?a:b);
   assertEquals(78,merged.size());assertEquals(55,merged.values().stream().filter(s->s==ChunkStatus.FULL).count());assertTrue(merged.values().stream().allMatch(s->s==ChunkStatus.FULL||s==ChunkStatus.INITIALIZE_LIGHT));
   result.put(side,merged.entrySet().stream().sorted(java.util.Comparator.comparingInt((Map.Entry<ChunkPos,ChunkStatus> e)->e.getKey().x).thenComparingInt(e->e.getKey().z)).map(e->Map.of("x",e.getKey().x,"z",e.getKey().z,"required",e.getValue().toString())).toList());
  }
  var output=java.nio.file.Path.of(System.getProperty("humanjourney.projectDir"),"build","test-results","preview-route-native.json");java.nio.file.Files.createDirectories(output.getParent());java.nio.file.Files.writeString(output,new com.google.gson.Gson().toJson(result));
 }
 @Test void equivalentNativeVisualPacketDoesNotRerollRevision(){
  var packet=packet(new LevelChunk(level(),new ChunkPos(-768,6)));byte[] a=PreviewPackets.encode(packet,registries);var decoded=PreviewPackets.decode(a,registries);byte[] b=PreviewPackets.encode(decoded,registries);assertTrue(PreviewPackets.visualEquivalent(a,b,registries));
 }
 @Test void progressReportRoundTrips(){
  var b=new RegistryFriendlyByteBuf(Unpooled.buffer(),registries);try{var r=new PreviewNetwork.Report(UUID.randomUUID(),4,true,7,2,200,4,8,"",3,7,2,1,1,3,0,"retained",120);PreviewNetwork.REPORT.encode(b,r);assertEquals(r,PreviewNetwork.REPORT.decode(b));}finally{b.release();}
 }
 @Test void nativeChunkLightCodecAndDetachedAliasCopy(){
  var l=level();var canonical=new LevelChunk(l,new ChunkPos(-768,6));canonical.getSections()[8].setBlockState(1,1,1,Blocks.GOLD_BLOCK.defaultBlockState());canonical.getSections()[8].setBlockState(2,1,1,Blocks.WATER.defaultBlockState());
  var original=packet(canonical);byte[] data=PreviewPackets.encode(original,registries);var decoded=PreviewPackets.decode(data,registries);assertEquals(-768,decoded.getX());assertEquals(6,decoded.getZ());assertEquals(original.getLightData().getSkyYMask(),decoded.getLightData().getSkyYMask());assertArrayEquals(original.getLightData().getSkyUpdates().getFirst(),decoded.getLightData().getSkyUpdates().getFirst());
  var alias=new LevelChunk(l,new ChunkPos(768,6));var buf=decoded.getChunkData().getReadBuffer();try{alias.replaceWithPacketData(buf,decoded.getChunkData().getHeightmaps(),consumer->{});}finally{buf.release();}
  assertEquals(Blocks.GOLD_BLOCK.defaultBlockState(),alias.getSections()[8].getBlockState(1,1,1));assertEquals(Blocks.WATER.defaultBlockState(),alias.getSections()[8].getBlockState(2,1,1));assertEquals(canonical.getNoiseBiome(-3072,16,24).value(),alias.getNoiseBiome(3072,16,24).value());assertEquals(768,alias.getPos().x);assertEquals(-768,canonical.getPos().x);alias.getSections()[8].setBlockState(1,1,1,Blocks.DIAMOND_BLOCK.defaultBlockState());assertEquals(Blocks.GOLD_BLOCK.defaultBlockState(),canonical.getSections()[8].getBlockState(1,1,1));verify(l,never()).setBlock(any(),any(),anyInt());
 }
 @Test void nativeLoadingDependenciesRemainCanonicalAndRequireFullTarget(){var req=PreviewBackend.requirements(new ChunkPos(-768,6));assertEquals(ChunkStatus.FULL,req.get(new ChunkPos(-768,6)));assertTrue(req.keySet().stream().allMatch(p->p.x>=-768&&p.x<768));assertTrue(req.size()<=9);assertThrows(IllegalArgumentException.class,()->PreviewBackend.requirements(new ChunkPos(768,6)));}
 @Test void protocolPlanAndReportRoundTrip(){var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),registries);try{var p=new PreviewNetwork.Plan(UUID.randomUUID(),4,true,4,List.of(new PreviewPolicy.Cell(-768,6,768)),"visual");PreviewNetwork.PLAN.encode(buf,p);assertEquals(p,PreviewNetwork.PLAN.decode(buf));var report=new PreviewNetwork.Report(p.session(),4,true,2,1,30,20,4,"");PreviewNetwork.REPORT.encode(buf,report);assertEquals(report,PreviewNetwork.REPORT.decode(buf));}finally{buf.release();}}
 @Test void fragmentProtocolPreservesCanonicalAndAliasIdentity(){var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),registries);try{var p=new PreviewNetwork.Part(UUID.randomUUID(),4,1,-768,6,768,2,0,1,3,new byte[]{1,2,3});PreviewNetwork.PART.encode(buf,p);var result=PreviewNetwork.PART.decode(buf);assertEquals(p.canonicalX(),result.canonicalX());assertEquals(p.aliasX(),result.aliasX());assertArrayEquals(p.data(),result.data());}finally{buf.release();}}
 @Test void nativeDecoderRejectsOversizeAndTrailingBytes(){assertThrows(IllegalArgumentException.class,()->PreviewPackets.decode(new byte[PreviewPolicy.MAX_PACKET+1],registries));var source=new LevelChunk(level(),new ChunkPos(-768,6));byte[] data=PreviewPackets.encode(packet(source),registries);assertThrows(IllegalArgumentException.class,()->PreviewPackets.decode(Arrays.copyOf(data,data.length+1),registries));}
}
