package org.humanjourney.core.wrap.traversal.mixin;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;import net.minecraft.client.player.LocalPlayer;import net.minecraft.core.*;import net.minecraft.world.*;import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import org.humanjourney.core.wrap.traversal.*;import org.humanjourney.core.wrap.traversal.client.TraversalClient;
@Mixin(MultiPlayerGameMode.class)
public abstract class TraversalInteractionsMixin implements TraversalHooks.Interactions{
 @Inject(method="startDestroyBlock",at=@At("HEAD"),cancellable=true)
 private void hjTraversal$destroy(BlockPos p,Direction d,CallbackInfoReturnable<Boolean> ci){if(!TraversalClient.canInteract(p))ci.setReturnValue(false);}
 @Inject(method="continueDestroyBlock",at=@At("HEAD"),cancellable=true)
 private void hjTraversal$continue(BlockPos p,Direction d,CallbackInfoReturnable<Boolean> ci){if(!TraversalClient.canInteract(p))ci.setReturnValue(false);}
 @Inject(method="useItemOn",at=@At("HEAD"),cancellable=true)
 private void hjTraversal$use(LocalPlayer p,InteractionHand h,BlockHitResult hit,CallbackInfoReturnable<InteractionResult> ci){if(!TraversalClient.canInteract(hit.getBlockPos()))ci.setReturnValue(InteractionResult.FAIL);}
}
