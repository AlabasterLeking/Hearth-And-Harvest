package alabaster.hearthandharvest.common.entity;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

public abstract class ThrownTool extends ThrownItemProjectile {

    protected boolean dealtDamage;

    protected ThrownTool(EntityType<? extends ThrownTool> type, Level level) {
        super(type, level);
    }

    protected ThrownTool(EntityType<? extends ThrownTool> type, Level level, LivingEntity shooter, ItemStack stack, double damageDivisor) {
        super(type, level, shooter, stack, stack.copy());
        this.setBaseDamage(meleeDamage(stack) / damageDivisor);
    }

    protected abstract HHSimpleTrigger killTrigger();

    protected boolean ignoresEntities() {
        return this.dealtDamage;
    }

    protected DamageSource playerDamageSource(Player player) {
        return this.damageSources().playerAttack(player);
    }

    protected void onHurtEntity(Entity entity) {
    }

    protected void afterHitEntity() {
    }

    private static double meleeDamage(ItemStack stack) {
        double damage = 2.0;
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.attribute().is(Attributes.ATTACK_DAMAGE)
                    && entry.slot().test(EquipmentSlot.MAINHAND)
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE)
                damage += entry.modifier().amount();
        }
        return damage;
    }

    @Override
    public void tick() {
        Entity owner = this.getOwner();
        int loyalty = loyaltyLevel();
        if (loyalty > 0 && this.dealtDamage && owner instanceof Player player && player.isAlive()) {
            if (!this.level().isClientSide) {
                this.inGround = false;
                this.setNoPhysics(true);
                Vec3 toPlayer = player.getEyePosition().subtract(this.position());
                if (toPlayer.lengthSqr() < 4.0) {
                    returnTo(player);
                    return;
                }
                this.setDeltaMovement(this.getDeltaMovement()
                        .add(toPlayer.normalize().scale(0.05 * loyalty))
                        .scale(0.92));
            }
        }
        super.tick();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.dealtDamage = true;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (ignoresEntities()) {
            if (result.getEntity().equals(this.getOwner()) && this.getOwner() instanceof Player player)
                returnTo(player);
            return;
        }
        Entity entity = result.getEntity();
        Entity owner = this.getOwner();
        DamageSource source;
        if (owner instanceof Player player) source = playerDamageSource(player);
        else if (owner instanceof LivingEntity living) source = this.damageSources().mobAttack(living);
        else source = this.damageSources().thrown(this, owner != null ? owner : this);
        float damage = (float)(this.getDeltaMovement().length() * this.getBaseDamage());
        if (this.level() instanceof ServerLevel serverLevel)
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, source, damage);
        this.dealtDamage = true;
        if (entity.hurt(source, damage)) {
            if (entity instanceof LivingEntity livingEntity) {
                this.doKnockback(livingEntity, source);
                this.doPostHurtEffects(livingEntity);
                if (livingEntity.isDeadOrDying()) HHSimpleTrigger.trigger(killTrigger(), owner);
            }
            if (this.level() instanceof ServerLevel serverLevel)
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, entity, source, this.getWeaponItem());
            onHurtEntity(entity);
        }
        afterHitEntity();
    }

    private void returnTo(Player player) {
        if (!player.getAbilities().instabuild) {
            ItemStack stack = getDefaultPickupItem();
            if (!stack.isEmpty() && !player.getInventory().add(stack))
                player.drop(stack, false);
        }
        this.discard();
    }

    @Override
    public ItemStack getWeaponItem() {
        return getThrownStack();
    }

    private int loyaltyLevel() {
        ItemStack stack = getThrownStack();
        if (stack.isEmpty()) return 0;
        return level().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(Enchantments.LOYALTY)
                .map(h -> stack.getEnchantmentLevel(h))
                .orElse(0);
    }

    @Nullable
    @Override
    protected EntityHitResult findHitEntity(Vec3 startVec, Vec3 endVec) {
        return ignoresEntities() ? null : super.findHitEntity(startVec, endVec);
    }

    @Override
    protected void tickDespawn() {
        if (this.pickup != Pickup.ALLOWED || loyaltyLevel() <= 0)
            super.tickDespawn();
    }

    public boolean isStuck() {
        return inGround;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("DealtDamage", this.dealtDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.dealtDamage = tag.getBoolean("DealtDamage");
    }
}