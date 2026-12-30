package carpetsruaddition.mixin.sru.command_sit;

import carpetsruaddition.sit.access.SitEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStand.class)
public abstract class ArmorStandEntityMixin extends LivingEntity implements SitEntity {
    @Unique
    private boolean sru$sitEntity = false;

    protected ArmorStandEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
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
            this.setPos(this.getX(), this.getY() + 0.16, this.getZ());
            this.remove(RemovalReason.KILLED);
        }
        super.removePassenger(passenger);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void carpetsruaddition$writeSitEntity(ValueOutput view, CallbackInfo ci) {
        if (this.sru$sitEntity) {
            view.putBoolean("SitEntity", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void carpetsruaddition$readSitEntity(ValueInput view, CallbackInfo ci) {
        if (view.getBooleanOr("SitEntity", false)) {
            this.sru$setSitEntity(true);
        }
    }
}
