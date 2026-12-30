package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.CarpetSettings;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.task.GiveInventoryToLookTargetTask;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GiveInventoryToLookTargetTask.class)
public abstract class GiveInventoryToLookTargetTaskMixin {
    // Only change the initial delay. A longer countdown also passes through 60 ticks.
    @ModifyConstant(method = "keepRunning", constant = @Constant(intValue = 60))
    private int carpetsruaddition$throwCooldown(int vanilla, ServerWorld world, LivingEntity entity, long time) {
        int ticks = CarpetSettings.allayThrowCooldownTicks;
        return entity instanceof AllayEntity && ticks != -1 ? ticks : vanilla;
    }
}
