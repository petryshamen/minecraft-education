package org.humanjourney.core.wrap.preview.mixin;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import org.spongepowered.asm.mixin.*;import org.humanjourney.core.wrap.preview.PreviewHooks;
/** Alias topology/mesh events request a frustum refresh without rebuilding native chunk meshes. */
@Mixin(SectionOcclusionGraph.class)
public abstract class PreviewVisibilityMixin implements PreviewHooks.Visibility{
 @Shadow @Final private AtomicBoolean needsFrustumUpdate;
 public void hjPreview$changed(){needsFrustumUpdate.set(true);}
}
