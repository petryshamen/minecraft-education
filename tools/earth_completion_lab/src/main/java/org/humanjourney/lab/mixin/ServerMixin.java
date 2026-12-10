package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.MinecraftServer;import net.minecraft.server.level.progress.ChunkProgressListener;
@Mixin(MinecraftServer.class)
public abstract class ServerMixin{
 @Inject(method="prepareLevels",at=@At("HEAD"),cancellable=true)
 private void labNoSpawn(ChunkProgressListener listener,CallbackInfo ci){if(org.humanjourney.lab.Lab.active())ci.cancel();}
}
