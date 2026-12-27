package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.client.renderer.*;
import org.spongepowered.asm.mixin.*;import org.humanjourney.core.wrap.preview.PreviewHooks;
@Mixin(LevelRenderer.class)
public abstract class PreviewRendererMixin implements PreviewHooks.Visibility{
 @Shadow private SectionOcclusionGraph sectionOcclusionGraph;
 public void hjPreview$changed(){((PreviewHooks.Visibility)sectionOcclusionGraph).hjPreview$changed();}
}
