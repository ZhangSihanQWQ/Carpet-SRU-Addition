package carpetsruaddition.mixin.sru.command_sit;

import carpetsruaddition.sit.access.SitEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
//? if >=1.21.6 {
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
//? } else {
/*import net.minecraft.nbt.NbtCompound;
*///? }
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStandEntity.class)
public abstract class ArmorStandEntityMixin extends LivingEntity implements SitEntity {
    @Unique
    private boolean sru$sitEntity = false;

    protected ArmorStandEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Shadow
    protected abstract void setMarker(boolean marker);

    @Override
    public boolean sru$isSitEntity() {
        return this.sru$sitEntity;
    }

    @Override
    public void sru$setSitEntity(boolean sitEntity) {
        this.sru$sitEntity = sitEntity;
        this.setMarker(sitEntity);
        this.setInvisible(sitEntity);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        if (this.sru$isSitEntity()) {
            this.setPosition(this.getX(), this.getY() + 0.16, this.getZ());
            this.remove(RemovalReason.KILLED);
        }
        super.removePassenger(passenger);
    }

    //? if >=1.21.6 {
    @Inject(method = "writeCustomData", at = @At("RETURN"))
    private void carpetsruaddition$writeSitEntity(WriteView view, CallbackInfo ci) {
    //? } else {
    /*@Inject(method = "writeCustomDataToNbt", at = @At("RETURN"))
    private void carpetsruaddition$writeSitEntity(NbtCompound view, CallbackInfo ci) {
    *///? }
        if (this.sru$sitEntity) {
            view.putBoolean("SitEntity", true);
        }
    }

    //? if >=1.21.6 {
    @Inject(method = "readCustomData", at = @At("RETURN"))
    private void carpetsruaddition$readSitEntity(ReadView view, CallbackInfo ci) {
    //? } else {
    /*@Inject(method = "readCustomDataFromNbt", at = @At("RETURN"))
    private void carpetsruaddition$readSitEntity(NbtCompound view, CallbackInfo ci) {
    *///? }
        //? if >=1.21.5 {
        if (view.getBoolean("SitEntity", false)) {
        //? } else {
        /*if (view.getBoolean("SitEntity")) {
        *///? }
            this.sru$setSitEntity(true);
        }
    }
}
