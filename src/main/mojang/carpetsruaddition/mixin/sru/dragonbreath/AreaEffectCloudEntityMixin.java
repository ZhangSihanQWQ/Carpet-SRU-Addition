package carpetsruaddition.mixin.sru.dragonbreath;

import carpetsruaddition.dragonbreath.access.DragonBreathCloudAccess;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AreaEffectCloud.class)
public class AreaEffectCloudEntityMixin implements DragonBreathCloudAccess {
    @Unique
    private boolean carpetsruaddition$dragonBreathCloud = false;

    @Override
    public void carpetsruaddition$setDragonBreathCloud(boolean value) {
        this.carpetsruaddition$dragonBreathCloud = value;
    }

    @Override
    public boolean carpetsruaddition$isDragonBreathCloud() {
        return this.carpetsruaddition$dragonBreathCloud;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void carpetsruaddition$addAdditionalSaveData(ValueOutput view, CallbackInfo ci) {
        view.putBoolean("CarpetSRUDragonBreath", this.carpetsruaddition$dragonBreathCloud);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void carpetsruaddition$readAdditionalSaveData(ValueInput view, CallbackInfo ci) {
        this.carpetsruaddition$dragonBreathCloud = view.getBooleanOr("CarpetSRUDragonBreath", false);
    }
}
