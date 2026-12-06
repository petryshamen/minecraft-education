package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.core.SectionPos;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.class)
public abstract class PreviewSectionMixin implements PreviewHooks.Sections{
 @Shadow private long sectionNode;
 @Inject(method="doesChunkExistAt",at=@At("HEAD"),cancellable=true)
 private void hjPreview$neighbors(long section,CallbackInfoReturnable<Boolean> ci){int x=SectionPos.x(section),z=SectionPos.z(section);if(PreviewClient.owns(x,z))ci.setReturnValue(PreviewClient.ready(x,z));}
 @Inject(method="setSectionMesh",at=@At("RETURN"))
 private void hjPreview$mesh(CallbackInfo ci){PreviewClient.mesh(sectionNode);}
}
