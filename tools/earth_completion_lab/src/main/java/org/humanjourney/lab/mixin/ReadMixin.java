package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.server.level.ServerLevel;import net.minecraft.world.entity.ai.village.poi.PoiManager;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.chunk.ProtoChunk;
@Mixin(SerializableChunkData.class)
public abstract class ReadMixin {
 @Inject(method="read",at=@At("RETURN"))
 private void readBaseline(ServerLevel level,PoiManager poi,RegionStorageInfo info,ChunkPos pos,CallbackInfoReturnable<ProtoChunk> ci){
  org.humanjourney.lab.Lab.captureCanonicalBefore(level,ci.getReturnValue());
 }
}
