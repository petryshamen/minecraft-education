package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.core.SectionPos;import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.class)
public abstract class PreviewSectionMixin implements PreviewHooks.Sections{
 @Shadow private long sectionNode;@Unique private long hjPreview$meshAt;
 @Inject(method="setSectionMesh",at=@At("HEAD"))
 private void hjPreview$meshBegin(CallbackInfo ci){hjPreview$meshAt=PreviewClient.ready(SectionPos.x(sectionNode),SectionPos.z(sectionNode))?System.nanoTime():0;}
 @Inject(method="doesChunkExistAt",at=@At("HEAD"),cancellable=true)
 private void hjPreview$neighbors(long section,CallbackInfoReturnable<Boolean> ci){int x=SectionPos.x(section),z=SectionPos.z(section);if(PreviewClient.ready(x,z))ci.setReturnValue(true);}
 @Inject(method="setSectionMesh",at=@At("RETURN"))
 private void hjPreview$mesh(CallbackInfo ci){if(hjPreview$meshAt>0)PreviewMetrics.elapsed(PreviewMetrics.Phase.MESH_INSTALL,hjPreview$meshAt);PreviewClient.mesh(sectionNode);org.humanjourney.core.wrap.traversal.client.TraversalClient.mesh(sectionNode);}
}
