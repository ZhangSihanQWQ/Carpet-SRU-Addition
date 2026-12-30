package carpetsruaddition.mixin.sru.super_bone_meal;

import carpetsruaddition.superbonemeal.SuperBoneMeal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
public class BoneMealItemMixin {

    @Inject(method = "growCrop", at = @At("RETURN"), cancellable = true)
    private static void carpetsruaddition$useSuperBoneMeal(ItemStack stack, Level world, BlockPos pos,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && SuperBoneMeal.apply(stack, world, pos)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "useOn", at = @At("RETURN"), cancellable = true)
    private void carpetsruaddition$useSuperBoneMealOnBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() == InteractionResult.PASS
                && SuperBoneMeal.apply(context.getItemInHand(), context.getLevel(), context.getClickedPos())) {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
