package carpetsruaddition.mixin.sru.dragonbreath;

import carpetsruaddition.dragonbreath.access.DragonBreathCloudAccess;
import net.minecraft.entity.AreaEffectCloudEntity;
//? if >=1.21.6 {
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
//? } else {
/*import net.minecraft.nbt.NbtCompound;
*///? }
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AreaEffectCloudEntity.class)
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

    //? if >=1.21.6 {
    @Inject(method = "writeCustomData", at = @At("TAIL"))
    private void carpetsruaddition$writeCustomData(WriteView view, CallbackInfo ci) {
    //? } else {
    /*@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void carpetsruaddition$writeCustomData(NbtCompound view, CallbackInfo ci) {
    *///? }
        view.putBoolean("CarpetSRUDragonBreath", this.carpetsruaddition$dragonBreathCloud);
    }

    //? if >=1.21.6 {
    @Inject(method = "readCustomData", at = @At("TAIL"))
    private void carpetsruaddition$readCustomData(ReadView view, CallbackInfo ci) {
    //? } else {
    /*@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void carpetsruaddition$readCustomData(NbtCompound view, CallbackInfo ci) {
    *///? }
        //? if >=1.21.5 {
        this.carpetsruaddition$dragonBreathCloud = view.getBoolean("CarpetSRUDragonBreath", false);
        //? } else {
        /*this.carpetsruaddition$dragonBreathCloud = view.getBoolean("CarpetSRUDragonBreath");
        *///? }
    }
}
