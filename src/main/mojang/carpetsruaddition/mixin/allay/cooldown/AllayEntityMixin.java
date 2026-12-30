package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.allay.access.ISruItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Allay.class)
public abstract class AllayEntityMixin {
    @Inject(method = "pickUpItem", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$skipAllayThrownItem(ServerLevel level, ItemEntity item, CallbackInfo ci) {
        if (CarpetSettings.allayThrowCooldownFix
                && item instanceof ISruItemEntity access
                && access.sru$getAllayCooldown() > 0) {
            ci.cancel();
        }
    }
}
