package org.humanjourney.core.wrap.traversal.mixin;
import net.minecraft.world.entity.Entity;import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;
import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.traversal.client.TraversalClient;
@Mixin(Entity.class)
public abstract class TraversalMotionMixin implements TraversalHooks.Motion{
 @ModifyVariable(method="move",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private Vec3 hjTraversal$motion(Vec3 v){return (Object)this==net.minecraft.client.Minecraft.getInstance().player?TraversalClient.limit(v):v;}
}
