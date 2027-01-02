package org.humanjourney.core.wrap.traversal.mixin;
import net.minecraft.core.BlockPos;import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;
import org.humanjourney.core.wrap.traversal.TraversalMath;import org.humanjourney.core.wrap.traversal.client.TraversalClient;
/** TAN 21.8.0.2 hand-drink packet stores a BlockPos; its server reach/ray validation stays unchanged. */
@Mixin(targets="toughasnails.network.DrinkInWorldPacket",remap=false)
public abstract class TraversalDrinkMixin implements org.humanjourney.core.wrap.traversal.TraversalHooks.Drink{
 @ModifyVariable(method="<init>(Lnet/minecraft/core/BlockPos;)V",at=@At("HEAD"),argsOnly=true,remap=false)
 private static BlockPos hjTraversal$drinkPosition(BlockPos p){return TraversalClient.active()&&Minecraft.getInstance().isSameThread()?new BlockPos(TraversalMath.canonicalBlock(p.getX()),p.getY(),p.getZ()):p;}
}
