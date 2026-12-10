package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.ChunkGenerator;import net.minecraft.world.level.chunk.ChunkAccess;import net.minecraft.world.level.WorldGenLevel;import net.minecraft.world.level.StructureManager;
@Mixin(ChunkGenerator.class)
public abstract class DecorationMixin {
 @Inject(method="applyBiomeDecoration",at=@At("HEAD"),cancellable=true)
 private void cloneOnlyPolicy(WorldGenLevel level,ChunkAccess chunk,StructureManager structures,CallbackInfo ci) {
  if(org.humanjourney.lab.Lab.active()&&org.humanjourney.lab.Lab.policy.equals("skip_decoration")) {
   org.humanjourney.lab.Lab.decorationsSkipped.incrementAndGet();ci.cancel();
  }
 }
}
