package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.allay.access.ISruItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements ISruItemEntity {
    @Unique
    private static final String SRU_ALLAY_COOLDOWN_KEY = "SruAllayThrowCooldown";

    @Unique
    private int sru$allayCooldown;

    @Override
    public void sru$setAllayCooldown(int ticks) {
        this.sru$allayCooldown = Math.max(0, ticks);
    }

    @Override
    public int sru$getAllayCooldown() {
        return this.sru$allayCooldown;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void carpetsruaddition$tickAllayThrowCooldown(CallbackInfo ci) {
        if (this.sru$allayCooldown > 0) {
            this.sru$allayCooldown--;
        }
    }

    @Inject(method = "restoreFrom", at = @At("RETURN"))
    private void carpetsruaddition$copyAllayThrowCooldown(Entity original, CallbackInfo ci) {
        if (original instanceof ISruItemEntity access) {
            this.sru$allayCooldown = access.sru$getAllayCooldown();
        }
    }

    @Inject(method = "merge(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private static void carpetsruaddition$mergeAllayThrowCooldown(
            ItemEntity targetEntity,
            ItemStack targetStack,
            ItemEntity sourceEntity,
            ItemStack sourceStack,
            CallbackInfo ci
    ) {
        if (targetEntity instanceof ISruItemEntity target && sourceEntity instanceof ISruItemEntity source) {
            target.sru$setAllayCooldown(Math.max(target.sru$getAllayCooldown(), source.sru$getAllayCooldown()));
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void carpetsruaddition$writeAllayThrowCooldown(ValueOutput output, CallbackInfo ci) {
        if (this.sru$allayCooldown > 0) {
            output.putInt(SRU_ALLAY_COOLDOWN_KEY, this.sru$allayCooldown);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void carpetsruaddition$readAllayThrowCooldown(ValueInput input, CallbackInfo ci) {
        this.sru$setAllayCooldown(input.getIntOr(SRU_ALLAY_COOLDOWN_KEY, 0));
    }
}
