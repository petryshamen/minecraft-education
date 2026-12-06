package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.world.level.chunk.LightChunk;import net.minecraft.world.level.chunk.ChunkSource;import net.minecraft.client.multiplayer.ClientChunkCache;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
/** Lighting-only view; general world/cache lookups never see aliases. */
@Mixin(ChunkSource.class)
public abstract class PreviewLightSourceMixin implements org.humanjourney.core.wrap.preview.PreviewHooks.LightSource{
 @Inject(method="getChunkForLighting",at=@At("HEAD"),cancellable=true)
 private void hjPreview$lightingOnly(int x,int z,CallbackInfoReturnable<LightChunk> ci){if((Object)this instanceof ClientChunkCache){var chunk=PreviewClient.lightChunk(x,z);if(chunk!=null)ci.setReturnValue(chunk);}}
}
