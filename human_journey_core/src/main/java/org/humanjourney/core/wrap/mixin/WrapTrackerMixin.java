package org.humanjourney.core.wrap.mixin;
import net.minecraft.server.level.ServerPlayer;import net.minecraft.server.network.ServerGamePacketListenerImpl;import net.minecraft.world.entity.Entity;import org.humanjourney.core.wrap.safety.WrapSync;import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;import java.util.Set;
@Mixin(targets="net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class WrapTrackerMixin implements org.humanjourney.core.wrap.safety.BoundaryHooks.Tracker {
 @Shadow @Final private net.minecraft.server.level.ServerEntity serverEntity;
 public void hjWrap$flush(){entity.hasImpulse=true;serverEntity.sendChanges();}
 public boolean hjWrap$paired(ServerPlayer player){return seenBy.contains(player.connection);}
 @Shadow @Final private Entity entity;@Shadow @Final private Set<ServerGamePacketListenerImpl> seenBy;
 @Inject(method="updatePlayer",at=@At("HEAD"),cancellable=true) private void hjWrap$retain(ServerPlayer player,CallbackInfo ci){if(seenBy.contains(player.connection)&&WrapSync.retain(entity,player))ci.cancel();}
}
