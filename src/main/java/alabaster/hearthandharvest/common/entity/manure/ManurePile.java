package alabaster.hearthandharvest.common.entity.manure;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import alabaster.hearthandharvest.common.registry.HHModEntities;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.registry.HHModParticleTypes;
import alabaster.hearthandharvest.common.registry.HHModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ManurePile extends Entity {

    public static final int MAX_COUNT = 16;
    private static final EntityDataAccessor<Integer> COUNT = SynchedEntityData.defineId(ManurePile.class, EntityDataSerializers.INT);
    private static final int SOURCE_GRACE_TICKS = 100;
    private static final int CONTACT_INTERVAL = 5;
    private static final int HOPPER_INTERVAL = 8;

    private int age;
    @Nullable
    private UUID source;

    public ManurePile(EntityType<? extends ManurePile> type, Level level) {
        super(type, level);
    }

    public static void spawn(LivingEntity pooper) {
        Level level = pooper.level();
        float yaw = pooper.yBodyRot * Mth.DEG_TO_RAD;
        double back = pooper.getBbWidth() * 0.5;
        double x = pooper.getX() + Mth.sin(yaw) * back;
        double z = pooper.getZ() - Mth.cos(yaw) * back;
        double y = pooper.getY();

        for (ManurePile pile : level.getEntitiesOfClass(ManurePile.class, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5))) {
            if (pile.getCount() < MAX_COUNT) {
                pile.setCount(pile.getCount() + 1);
                pile.age = 0;
                pile.source = pooper.getUUID();
                return;
            }
        }

        ManurePile pile = new ManurePile(HHModEntities.MANURE_PILE.get(), level);
        pile.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        if (!level.noCollision(pile)) pile.moveTo(pooper.getX(), y, pooper.getZ(), pile.getYRot(), 0.0F);
        pile.source = pooper.getUUID();
        level.addFreshEntity(pile);
    }

    public int getCount() {
        return entityData.get(COUNT);
    }

    public void setCount(int count) {
        entityData.set(COUNT, Mth.clamp(count, 1, MAX_COUNT));
    }

    public float getVisualScale() {
        return 1.0F + 0.06F * (Math.min(getCount(), 9) - 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COUNT, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if (!isNoGravity()) setDeltaMovement(getDeltaMovement().add(0.0, -0.04, 0.0));
        move(MoverType.SELF, getDeltaMovement());
        float friction = onGround() ? 0.5F : 0.98F;
        setDeltaMovement(getDeltaMovement().multiply(friction, 0.98, friction));

        if (level().isClientSide()) {
            if (random.nextInt(40) == 0) {
                level().addParticle(HHModParticleTypes.FLIES.get(), getX(), getY() + 0.3, getZ(), 0.0, 0.02, 0.0);
            }
            return;
        }

        age++;
        int lifetime = Config.MANURE_PILE_LIFETIME.get() * 20;
        if (lifetime > 0 && age >= lifetime) {
            discard();
            return;
        }
        if (age % HOPPER_INTERVAL == 0 && tryInsertIntoHopper()) return;
        if (age % CONTACT_INTERVAL == 0) checkContact();
    }

    private boolean tryInsertIntoHopper() {
        BlockPos pos = blockPosition();
        BlockState state = level().getBlockState(pos);
        if (!(state.getBlock() instanceof HopperBlock)) {
            pos = pos.below();
            state = level().getBlockState(pos);
        }
        if (state.getBlock() instanceof HopperBlock && state.getValue(HopperBlock.ENABLED)
                && level().getBlockEntity(pos) instanceof HopperBlockEntity hopper
                && getBoundingBox().intersects(new AABB(pos.getX(), pos.getY() + 0.6875, pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1))) {
            return insertInto(hopper);
        }
        for (MinecartHopper minecart : level().getEntitiesOfClass(MinecartHopper.class, getBoundingBox().inflate(0.25, 0.5, 0.25), MinecartHopper::isEnabled)) {
            if (insertInto(minecart)) return true;
        }
        return false;
    }

    private boolean insertInto(Container container) {
        ItemStack remainder = HopperBlockEntity.addItem(null, container, new ItemStack(HHModItems.MANURE.get(), getCount()), null);
        if (remainder.getCount() == getCount()) return false;
        if (remainder.isEmpty()) {
            discard();
            return true;
        }
        setCount(remainder.getCount());
        return false;
    }

    private void checkContact() {
        boolean affectsMobs = Config.MANURE_PILE_AFFECTS_MOBS.get();
        List<LivingEntity> steppers = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox(), entity ->
                entity.isAlive() && !entity.isSpectator()
                        && (entity instanceof Player || affectsMobs)
                        && !(age < SOURCE_GRACE_TICKS && entity.getUUID().equals(source)));
        if (steppers.isEmpty()) return;

        List<MobEffectInstance> effects = configuredEffects();
        for (LivingEntity entity : steppers) {
            boolean applied = false;
            for (MobEffectInstance effect : effects) {
                if (entity.hasEffect(effect.getEffect())) continue;
                entity.addEffect(new MobEffectInstance(effect));
                applied = true;
            }
            if (applied) {
                entity.setData(HHModAttachments.MANURE_FLY_TICKS.get(), 100);
                level().playSound(null, getX(), getY(), getZ(), HHModSounds.MANURE_HIT.get(), SoundSource.NEUTRAL,
                        0.6F, 0.8F + random.nextFloat() * 0.4F);
            }
        }
    }

    public static List<MobEffectInstance> configuredEffects() {
        List<MobEffectInstance> effects = new ArrayList<>();
        for (String entry : Config.MANURE_PILE_EFFECTS.get()) {
            String[] parts = entry.split(",");
            ResourceLocation id = ResourceLocation.tryParse(parts[0].trim());
            if (id == null) continue;
            Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.getHolder(id);
            if (effect.isEmpty()) continue;
            try {
                int duration = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 200;
                int amplifier = parts.length > 2 ? Integer.parseInt(parts[2].trim()) : 0;
                effects.add(new MobEffectInstance(effect.get(), Math.max(1, duration), Mth.clamp(amplifier, 0, 255)));
            } catch (NumberFormatException ignored) {
            }
        }
        return effects;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide()) {
            ItemStack stack = new ItemStack(HHModItems.MANURE.get(), getCount());
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,
                    0.2F, (random.nextFloat() - random.nextFloat()) * 1.4F + 2.0F);
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || isRemoved() || isInvulnerableTo(source)) return false;
        if (!source.is(DamageTypeTags.IS_FIRE)) spawnAtLocation(new ItemStack(HHModItems.MANURE.get(), getCount()));
        discard();
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(HHModItems.MANURE.get());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", age);
        tag.putInt("Count", getCount());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("Age");
        setCount(tag.contains("Count") ? tag.getInt("Count") : 1);
    }
}
