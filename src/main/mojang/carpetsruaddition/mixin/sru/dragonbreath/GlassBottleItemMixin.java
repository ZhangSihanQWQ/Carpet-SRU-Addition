package carpetsruaddition.mixin.sru.dragonbreath;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.dragonbreath.access.DragonBreathCloudAccess;
import java.util.function.Predicate;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.BottleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BottleItem.class)
public class GlassBottleItemMixin {
    @ModifyArg(
        method = "use",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        index = 2
    )
    private Predicate<AreaEffectCloud> carpetsruaddition$modifyPredicate(Predicate<AreaEffectCloud> original) {
        return entity -> {
            if (entity == null) {
                return false;
            }
            return original.test(entity) || (CarpetSettings.renewableDragonBreath
                    && !entity.level().isClientSide()
                    && ((DragonBreathCloudAccess) entity).carpetsruaddition$isDragonBreathCloud());
        };
    }
}
