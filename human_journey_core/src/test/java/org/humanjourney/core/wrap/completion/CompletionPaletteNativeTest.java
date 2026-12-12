package org.humanjourney.core.wrap.completion;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.util.datafix.*;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Native decoder/DFU checks using synthetic metadata, never Earth block arrays. */
class CompletionPaletteNativeTest {
 static MockedStatic<net.minecraftforge.fml.ModLoader> loader;
 @BeforeAll static void init(){
  loader=mockStatic(net.minecraftforge.fml.ModLoader.class);
  loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));
  net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
  for(var b:BuiltInRegistries.BLOCK)for(var s:b.getStateDefinition().getPossibleStates())
   if(Block.BLOCK_STATE_REGISTRY.getId(s)<0)Block.BLOCK_STATE_REGISTRY.add(s);
 }
 @AfterAll static void close(){loader.close();}
 static CompoundTag states(boolean storage){
  var c=new CompoundTag();var p=new ListTag();var water=new CompoundTag();
  water.putString("Name","minecraft:water");var props=new CompoundTag();props.putString("level","0");water.put("Properties",props);
  p.add(water);c.put("palette",p);if(storage)c.putLongArray("data",new long[256]);return c;
 }
 static CompoundTag chunk(int version){
  var c=new CompoundTag();c.putInt("DataVersion",version);c.putInt("xPos",-740);c.putInt("zPos",0);c.putString("Status","liquid_carvers");
  var section=new CompoundTag();section.putByte("Y",(byte)2);section.put("block_states",states(true));
  var b=new CompoundTag();var p=new ListTag();p.add(StringTag.valueOf("minecraft:plains"));b.put("palette",p);section.put("biomes",b);
  var sections=new ListTag();sections.add(section);c.put("sections",sections);
  c.put("structures",new CompoundTag());c.put("Heightmaps",new CompoundTag());return c;
 }
 static CompoundTag upgrade(CompoundTag input){
  var c=input.copy();var context=new CompoundTag();context.putString("dimension","minecraft:overworld");c.put("__context",context);
  c=DataFixTypes.CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(),c,c.getIntOr("DataVersion",-1));
  c.remove("__context");NbtUtils.addCurrentDataVersion(c);return c;
 }
 @Test void nativeDecoderAcceptsRedundantSingletonAndRetainsWater(){
  var decoded=PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY,BlockState.CODEC,PalettedContainer.Strategy.SECTION_STATES,Blocks.AIR.defaultBlockState())
   .parse(NbtOps.INSTANCE,states(true)).getOrThrow();
  assertEquals(Blocks.WATER.defaultBlockState(),decoded.get(0,0,0));assertEquals(Blocks.WATER.defaultBlockState(),decoded.get(15,15,15));
 }
 @Test void nativeDecoderAcceptsModernSingletonWithoutStorage(){
  assertTrue(PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY,BlockState.CODEC,PalettedContainer.Strategy.SECTION_STATES,Blocks.AIR.defaultBlockState()).parse(NbtOps.INSTANCE,states(false)).isSuccess());
 }
 @Test void imported2860DfuRetainsRecognizedRedundantStorage(){
  var c=upgrade(chunk(2860));assertEquals(4440,c.getIntOr("DataVersion",-1));assertEquals("minecraft:carvers",c.getStringOr("Status",""));
  var s=c.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states");
  assertEquals(1,s.getListOrEmpty("palette").size());assertEquals(256,s.getLongArray("data").orElseThrow().length);
  assertDoesNotThrow(()->CompletionRecords.packed(1,s.getLongArray("data").orElseThrow(),4096,4));
 }
 @Test void current4440RepresentationRemainsValid(){
  var c=chunk(4440);c.putString("Status","minecraft:carvers");var u=upgrade(c);
  assertDoesNotThrow(()->CompletionRecords.packed(1,u.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states").getLongArray("data").orElseThrow(),4096,4));
 }
 @Test void legacy2730LevelSectionsAreUpgradedBeforeValidation(){
  var c=new CompoundTag();c.putInt("DataVersion",2730);var level=new CompoundTag();level.putInt("xPos",-740);level.putInt("zPos",0);level.putString("Status","carvers");
  var s=new CompoundTag();s.putByte("Y",(byte)2);s.put("Palette",states(true).getListOrEmpty("palette"));s.putLongArray("BlockStates",new long[256]);
  var sections=new ListTag();sections.add(s);level.put("Sections",sections);level.putIntArray("Biomes",new int[1024]);level.put("Structures",new CompoundTag());level.put("Heightmaps",new CompoundTag());c.put("Level",level);
  var u=upgrade(c);assertFalse(u.getListOrEmpty("sections").isEmpty());
  for(var t:u.getListOrEmpty("sections"))if(t instanceof CompoundTag sec&&sec.contains("block_states")){
   var b=sec.getCompoundOrEmpty("block_states");CompletionRecords.packed(b.getListOrEmpty("palette").size(),b.getLongArray("data").orElse(new long[0]),4096,4);
  }
 }
 @Test void existingOnlyMetadataProofStillRejectsUnsupportedRecords(){
  var c=upgrade(chunk(2860));var pos=new net.minecraft.world.level.ChunkPos(-740,0);
  assertTrue(org.humanjourney.core.wrap.safety.EarthProtection.validate(c,pos,net.minecraft.world.level.chunk.status.ChunkStatus.CARVERS).valid());
  assertFalse(org.humanjourney.core.wrap.safety.EarthProtection.validate(c,pos,net.minecraft.world.level.chunk.status.ChunkStatus.FULL).valid());
  assertFalse(org.humanjourney.core.wrap.safety.EarthProtection.validate(c,new net.minecraft.world.level.ChunkPos(-739,0),net.minecraft.world.level.chunk.status.ChunkStatus.CARVERS).valid());
  c.remove("sections");assertFalse(org.humanjourney.core.wrap.safety.EarthProtection.validate(c,pos,net.minecraft.world.level.chunk.status.ChunkStatus.CARVERS).valid());
  c.put("sections",new ListTag());c.putString("Status","minecraft:unknown");assertFalse(org.humanjourney.core.wrap.safety.EarthProtection.validate(c,pos,net.minecraft.world.level.chunk.status.ChunkStatus.CARVERS).valid());
 }
 @Test void wrongNbtStorageTypeStillRejected(){
  var c=chunk(4440);c.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states").putIntArray("data",new int[256]);
  assertThrows(IllegalArgumentException.class,()->CompletionRecords.validate(null,c));
 }
 @Test void malformedSingletonStillRejectedAfterDfu(){
  var c=chunk(2860);var bad=new long[256];bad[4]=1;c.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states").putLongArray("data",bad);
  var b=upgrade(c).getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states");
  assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(b.getListOrEmpty("palette").size(),b.getLongArray("data").orElseThrow(),4096,4));
 }
}
