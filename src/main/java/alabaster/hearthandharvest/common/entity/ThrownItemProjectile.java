package alabaster.hearthandharvest.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;

public abstract class ThrownItemProjectile extends AbstractArrow {

    private static final EntityDataAccessor<ItemStack> DATA_ITEM =
            SynchedEntityData.defineId(ThrownItemProjectile.class, EntityDataSerializers.ITEM_STACK);

    private boolean creativeThrown;

    protected ThrownItemProjectile(EntityType<? extends ThrownItemProjectile> type, Level level) {
        super(type, level);
    }

    protected ThrownItemProjectile(EntityType<? extends ThrownItemProjectile> type, Level level, LivingEntity shooter, ItemStack stack, @Nullable ItemStack weapon) {
        super(type, shooter, level, stack.copyWithCount(1), weapon);
        this.entityData.set(DATA_ITEM, stack.copyWithCount(1));
        this.pickup = Pickup.ALLOWED;
        this.creativeThrown = shooter instanceof Player player && player.getAbilities().instabuild;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    public ItemStack getThrownStack() {
        return this.entityData.get(DATA_ITEM);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return getThrownStack().copyWithCount(1);
    }

    @Override
    protected boolean tryPickup(Player player) {
        if (player.getAbilities().instabuild) return true;
        if (this.creativeThrown) return false;
        return super.tryPickup(player);
    }

    @Nullable
    @Override
    protected ProjectileDeflection hitTargetOrDeflectSelf(HitResult hitResult) {
        onHit(hitResult);
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CreativeThrown", this.creativeThrown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_ITEM, getPickupItemStackOrigin().copyWithCount(1));
        this.creativeThrown = tag.getBoolean("CreativeThrown");
    }
}