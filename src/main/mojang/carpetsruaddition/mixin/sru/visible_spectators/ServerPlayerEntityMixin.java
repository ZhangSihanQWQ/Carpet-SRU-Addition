package carpetsruaddition.mixin.sru.visible_spectators;

import carpetsruaddition.CarpetSettings;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin extends Player {
    public ServerPlayerEntityMixin(Level world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract Entity getCamera();

    @Inject(method = "updateInvisibilityStatus", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$noInvisibleSpectators(CallbackInfo ci) {
        if (CarpetSettings.visibleSpectators) {
            if (this.isSpectator()) {
                this.removeEffectParticles();
                this.setInvisible(false);
            } else {
                super.updateInvisibilityStatus();
            }
            ci.cancel();
        }
    }

    @Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$allowSpectatorsToBeSpectated(ServerPlayer spectator, CallbackInfoReturnable<Boolean> cir) {
        if (CarpetSettings.visibleSpectators) {
            if (spectator.isSpectator()) {
                cir.setReturnValue(this.getCamera() == (Object) this);
            } else {
                cir.setReturnValue(super.broadcastToPlayer(spectator));
            }
        }
    }
}
