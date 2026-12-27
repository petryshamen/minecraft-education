package org.humanjourney.core.wrap.preview.mixin;
import net.minecraft.core.SectionPos;import net.minecraft.client.renderer.chunk.*;import net.minecraft.client.renderer.SectionBufferBuilderPack;import com.mojang.blaze3d.vertex.VertexSorting;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import org.humanjourney.core.wrap.preview.*;import org.humanjourney.core.wrap.preview.client.PreviewClient;
@Mixin(SectionCompiler.class)
public abstract class PreviewCompilerMixin{
 @Unique private static final ThreadLocal<Long> hjPreview$compileAt=ThreadLocal.withInitial(()->0L);
 @Inject(method="compile",at=@At("HEAD"))
 private void hjPreview$begin(SectionPos pos,RenderSectionRegion region,VertexSorting sorting,SectionBufferBuilderPack builders,CallbackInfoReturnable<SectionCompiler.Results> ci){hjPreview$compileAt.set(PreviewClient.ready(pos.x(),pos.z())?System.nanoTime():0L);}
 @Inject(method="compile",at=@At("RETURN"))
 private void hjPreview$end(SectionPos pos,RenderSectionRegion region,VertexSorting sorting,SectionBufferBuilderPack builders,CallbackInfoReturnable<SectionCompiler.Results> ci){long at=hjPreview$compileAt.get();hjPreview$compileAt.remove();if(at>0)PreviewMetrics.elapsed(PreviewMetrics.Phase.MESH_COMPILE,at);}
}
