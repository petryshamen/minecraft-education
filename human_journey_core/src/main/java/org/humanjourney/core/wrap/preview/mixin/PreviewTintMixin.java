package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.core.BlockPos;import net.minecraft.core.QuartPos;import net.minecraft.world.level.ColorResolver;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.chunk.RenderSectionRegion.class)
public abstract class PreviewTintMixin implements PreviewHooks.Tint{
 @org.spongepowered.asm.mixin.Unique private java.util.Map<Long,org.humanjourney.core.wrap.preview.PreviewLightSnapshot> hjPreview$lights=java.util.Map.of();
 @org.spongepowered.asm.mixin.Shadow private int minSectionX;
 @org.spongepowered.asm.mixin.Shadow private int minSectionZ;
 @Inject(method="<init>",at=@At("RETURN"))
 private void hjPreview$freezeLight(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){hjPreview$lights=PreviewClient.captureLights(minSectionX,minSectionZ);}
 @org.spongepowered.asm.mixin.Unique private int hjPreview$light(net.minecraft.world.level.LightLayer layer,BlockPos pos){var data=hjPreview$lights.get(net.minecraft.world.level.ChunkPos.asLong(pos.getX()>>4,pos.getZ()>>4));return data==null?-1:data.value(layer,pos.getX(),pos.getY(),pos.getZ());}
 @org.spongepowered.asm.mixin.Shadow public abstract net.minecraft.world.level.lighting.LevelLightEngine getLightEngine();
 /** Override the native interface defaults only in this renderer snapshot. */
 public int getBrightness(net.minecraft.world.level.LightLayer layer,BlockPos pos){int value=hjPreview$light(layer,pos);return value<0?getLightEngine().getLayerListener(layer).getLightValue(pos):value;}
 public int getRawBrightness(BlockPos pos,int darken){int sky=hjPreview$light(net.minecraft.world.level.LightLayer.SKY,pos);return sky<0?getLightEngine().getRawBrightness(pos,darken):Math.max(hjPreview$light(net.minecraft.world.level.LightLayer.BLOCK,pos),sky-darken);}
 @Inject(method="getBlockTint",at=@At("HEAD"),cancellable=true)
 private void hjPreview$tint(BlockPos p,ColorResolver resolver,CallbackInfoReturnable<Integer> ci){var chunk=PreviewClient.renderChunk(p.getX()>>4,p.getZ()>>4);if(chunk!=null)ci.setReturnValue(resolver.getColor(chunk.getNoiseBiome(QuartPos.fromBlock(p.getX()),QuartPos.fromBlock(p.getY()),QuartPos.fromBlock(p.getZ())).value(),p.getX(),p.getZ()));}
}
