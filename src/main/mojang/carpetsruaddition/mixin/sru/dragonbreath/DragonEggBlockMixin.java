package carpetsruaddition.mixin.sru.dragonbreath;

import carpetsruaddition.CarpetSettings;
import carpetsruaddition.dragonbreath.access.DragonBreathCloudAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DragonEggBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DragonEggBlock.class)
public abstract class DragonEggBlockMixin {

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$useWithoutItem(
        BlockState state,
        Level world,
        BlockPos pos,
        Player player,
        BlockHitResult hit,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!CarpetSettings.renewableDragonBreath) {
            return;
        }

        ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        if (!main.is(Items.DRAGON_BREATH) && !off.is(Items.DRAGON_BREATH)) {
            return;
        }

        if (!world.isClientSide()) {
            ItemStack dragonBreath = main.is(Items.DRAGON_BREATH) ? main : off;
            AreaEffectCloud cloud = new AreaEffectCloud(world, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            cloud.setOwner(player);
            cloud.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F));
            cloud.setRadius(3.0F);
            cloud.setDuration(600);
            cloud.setRadiusPerTick((7.0F - cloud.getRadius()) / (float) cloud.getDuration());
            cloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
            ((DragonBreathCloudAccess) cloud).carpetsruaddition$setDragonBreathCloud(true);

            world.addFreshEntity(cloud);
            world.levelEvent(LevelEvent.PARTICLES_DRAGON_FIREBALL_SPLASH, pos, 1);
            world.playSound(null, pos, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            dragonBreath.consume(1, player);
        }

        cir.setReturnValue(world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
    }
}
