package org.humanjourney.lab.mixin;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.level.ServerLevel;import java.util.function.BooleanSupplier;
@Mixin(ServerLevel.class)
public abstract class LevelMixin {
 @Inject(method="tick",at=@At("HEAD"),cancellable=true)
 private void noSimulation(BooleanSupplier time,CallbackInfo ci){if(org.humanjourney.lab.Lab.active())ci.cancel();}
}
