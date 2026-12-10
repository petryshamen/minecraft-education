package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.Shadow;import org.spongepowered.asm.mixin.Final;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.level.ChunkMap;import net.minecraft.server.level.ServerLevel;import net.minecraft.world.level.chunk.ChunkAccess;
@Mixin(ChunkMap.class)
public abstract class SaveMixin{
 @Shadow @Final private ServerLevel level;
 @Inject(method="save",at=@At("HEAD"))
 private void capture(ChunkAccess chunk,CallbackInfoReturnable<Boolean> ci){org.humanjourney.lab.Lab.captureSave(level,chunk);}
}
