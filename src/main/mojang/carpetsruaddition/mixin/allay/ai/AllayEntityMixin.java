package carpetsruaddition.mixin.allay.ai;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.allay.access.AllaySleepAccess;
import carpetsruaddition.allay.util.AllayItemComparison;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Allay.class)
public abstract class AllayEntityMixin implements AllaySleepAccess {
    @Unique
    private boolean carpetsruaddition$deepSleep;

    @Override
    public boolean carpetsruaddition$isDeepSleeping() {
        return this.carpetsruaddition$deepSleep;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void carpetsruaddition$onReadNbt(CallbackInfo ci) {
        if (CarpetSettings.allayAiFreezeEnabled) {
            this.carpetsruaddition$updateLogic();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void carpetsruaddition$onTick(CallbackInfo ci) {
        if (!CarpetSettings.allayAiFreezeEnabled) {
            this.carpetsruaddition$deepSleep = false;
        } else if (((Allay) (Object) this).tickCount % 20 == 0) {
            this.carpetsruaddition$updateLogic();
        }
    }

    @Unique
    private void carpetsruaddition$updateLogic() {
        Allay self = (Allay) (Object) this;
        if (!(self.level() instanceof ServerLevel level)) {
            return;
        }

        Player player = level.getNearestPlayer(self, 64.0);
        boolean hasNoteBlock = self.getBrain().hasMemoryValue(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        this.carpetsruaddition$deepSleep = !hasNoteBlock && (player == null || !self.hasLineOfSight(player));
        if (this.carpetsruaddition$deepSleep && self.getBrain().hasMemoryValue(MemoryModuleType.LIKED_PLAYER)) {
            self.getBrain().eraseMemory(MemoryModuleType.LIKED_PLAYER);
            self.getNavigation().stop();
        }
    }

    /**
     * @author zhangsiihanqwq
     * @reason Use fuzzy item grouping for allay pickup matching.
     */
    @Overwrite
    private boolean allayConsidersItemEqual(ItemStack first, ItemStack second) {
        return AllayItemComparison.customAreItemsEqual(first, second);
    }
}
