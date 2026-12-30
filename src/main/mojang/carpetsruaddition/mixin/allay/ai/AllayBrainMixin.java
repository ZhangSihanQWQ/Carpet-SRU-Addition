package carpetsruaddition.mixin.allay.ai;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.allay.access.AllaySleepAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.allay.AllayAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(AllayAi.class)
public class AllayBrainMixin {
    @Inject(method = "getLikedPlayer", at = @At("HEAD"), cancellable = true)
    private static void carpetsruaddition$maskPlayerMemory(LivingEntity allay, CallbackInfoReturnable<Optional<ServerPlayer>> cir) {
        if (CarpetSettings.allayAiFreezeEnabled && allay instanceof AllaySleepAccess access && access.carpetsruaddition$isDeepSleeping()) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
