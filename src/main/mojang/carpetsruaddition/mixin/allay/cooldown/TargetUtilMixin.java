package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.allay.access.ISruItemEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BehaviorUtils.class)
public abstract class TargetUtilMixin {
    @WrapOperation(
            method = "throwItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;setThrower(Lnet/minecraft/world/entity/Entity;)V")
    )
    private static void carpetsruaddition$markAllayThrownItem(ItemEntity item, Entity thrower, Operation<Void> original) {
        original.call(item, thrower);
        if (CarpetSettings.allayThrowCooldownFix && thrower instanceof Allay && item instanceof ISruItemEntity access) {
            access.sru$setAllayCooldown(60);
        }
    }
}
