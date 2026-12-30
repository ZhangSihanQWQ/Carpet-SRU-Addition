package carpetsruaddition.mixin.sru.freezing_tick_no_starve;

import carpet.patches.EntityPlayerMPFake;
import carpetsruaddition.CarpetSettings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$preventFrozenFakePlayerStarvation(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CarpetSettings.freezingTickNoStarve
                && world.tickRateManager().isFrozen()
                && source.is(DamageTypes.STARVE)
                && (Object) this instanceof EntityPlayerMPFake) {
            cir.setReturnValue(false);
        }
    }
}
