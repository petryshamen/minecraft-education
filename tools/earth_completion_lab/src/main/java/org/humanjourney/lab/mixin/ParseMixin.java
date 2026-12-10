package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;import net.minecraft.world.level.LevelHeightAccessor;import net.minecraft.core.RegistryAccess;import net.minecraft.nbt.CompoundTag;
@Mixin(SerializableChunkData.class)
public abstract class ParseMixin{
 @Inject(method="parse",at=@At("HEAD"))
 private static void before(LevelHeightAccessor height,RegistryAccess registries,CompoundTag tag,CallbackInfoReturnable<SerializableChunkData> ci){if(height instanceof net.minecraft.server.level.ServerLevel level)org.humanjourney.lab.Lab.captureBefore(level,tag);}
}
