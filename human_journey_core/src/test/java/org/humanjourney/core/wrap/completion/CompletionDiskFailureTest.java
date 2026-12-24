package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import org.junit.jupiter.api.io.TempDir;import static org.junit.jupiter.api.Assertions.*;import java.nio.*;import java.nio.file.*;import java.util.*;import net.minecraft.world.level.ChunkPos;
class CompletionDiskFailureTest{
 @TempDir Path dir;final ChunkPos p=new ChunkPos(761,-3);
 Path file(){return dir.resolve("r.23.-1.mca");}
 byte[] record(){var bytes=new byte[12288];var b=ByteBuffer.wrap(bytes);b.putInt((761%32+29*32)*4,(2<<8)|1);b.putInt(8192,6);bytes[8196]=2;return bytes;}
 @Test void missingRegionIsMissing(){assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_MISSING "));}
 @Test void missingSlotIsMissing()throws Exception{Files.write(file(),new byte[8192]);assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_MISSING "));}
 @Test void allocatedNativeEmptyIsNeverMissing()throws Exception{byte[] bytes=record();Files.write(file(),bytes);assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_UNREADABLE_RECORD "));assertArrayEquals(bytes,Files.readAllBytes(file()));}
 @Test void truncatedAllocationIsCorrupt()throws Exception{Files.write(file(),Arrays.copyOf(record(),8500));assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_CORRUPT_RECORD "));}
 @Test void invalidLengthIsCorrupt()throws Exception{var bytes=record();ByteBuffer.wrap(bytes).putInt(8192,9000);Files.write(file(),bytes);assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_CORRUPT_RECORD "));}
 @Test void negativeRegionCoordinatesAndAbsentExternalAreDistinct()throws Exception{var bytes=record();ByteBuffer.wrap(bytes).putInt(8192,1);bytes[8196]=(byte)130;Files.write(file(),bytes);assertTrue(CompletionDiskFailure.emptyNativeRead(dir,p).startsWith("DISK_MISSING_EXTERNAL "));}
}
