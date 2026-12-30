package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.CarpetSettings;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.GoAndGiveItemsToTarget;
import net.minecraft.world.entity.animal.allay.Allay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GoAndGiveItemsToTarget.class)
public abstract class GiveInventoryToLookTargetTaskMixin {
    // Since 26.3 the initial delay comes from a task field instead of a constant.
    // Read the rule on each throw so existing allays immediately use the new value.
    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/Brain;setMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V"),
            index = 1
    )
    private Object carpetsruaddition$throwCooldown(Object vanilla, @Local(argsOnly = true) LivingEntity thrower) {
        int ticks = CarpetSettings.allayThrowCooldownTicks;
        return thrower instanceof Allay && ticks != -1 ? Integer.valueOf(ticks) : vanilla;
    }
}
