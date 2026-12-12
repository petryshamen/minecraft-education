package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.chunk.*;import net.minecraft.world.level.*;
@Mixin(ChunkGenerator.class)
public abstract class CompletionDecorationMixin implements CompletionHooks.Decoration{
 @Inject(method="applyBiomeDecoration",at=@At("HEAD"),cancellable=true)
 private void noDecoration(WorldGenLevel world,ChunkAccess chunk,StructureManager structures,CallbackInfo ci){if(CompletionServer.suppressDecoration(chunk,world))ci.cancel();}
}
