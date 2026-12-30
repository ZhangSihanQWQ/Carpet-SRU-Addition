package carpetsruaddition.mixin.allay.cooldown;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.allay.access.ISruItemEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.sensing.NearestItemSensor;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(NearestItemSensor.class)
public abstract class NearestItemsSensorMixin {
    @ModifyExpressionValue(
            method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;")
    )
    private Stream<ItemEntity> carpetsruaddition$hideAllayThrownItems(Stream<ItemEntity> items, ServerLevel level, Mob mob) {
        if (!CarpetSettings.allayThrowCooldownFix || !(mob instanceof Allay)) {
            return items;
        }
        return items.filter(item -> !(item instanceof ISruItemEntity access) || access.sru$getAllayCooldown() <= 0);
    }
}
