package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.world.level.Level;import net.minecraft.world.level.chunk.LevelChunk;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;
@Mixin(net.minecraft.client.renderer.chunk.RenderRegionCache.class)
public abstract class PreviewRegionMixin implements PreviewHooks.Regions{
 @Redirect(method="lambda$getSectionDataCopy$0",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"))
 private static LevelChunk hjPreview$renderOnly(Level level,int x,int z){var alias=PreviewClient.renderChunk(x,z);return alias==null?level.getChunk(x,z):alias;}
}
