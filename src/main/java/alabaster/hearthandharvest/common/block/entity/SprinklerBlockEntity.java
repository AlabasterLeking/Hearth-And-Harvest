package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.block.IHarvestable;
import alabaster.hearthandharvest.common.block.entity.inventory.SprinklerItemHandler;
import alabaster.hearthandharvest.common.entity.manure.ManurePile;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class SprinklerBlockEntity extends HHSyncedBlockEntity {

    public static final int CAPACITY = 10_000;
    public static final int HYDRATE_RADIUS = 7;

    private static final int HYDRATE_INTERVAL = 40;
    private static final int BONEMEAL_INTERVAL = 100;
    private static final int WATER_PER_CYCLE = 10;
    private static final int WATER_PER_FIRE = 100;
    private static final int RAIN_INTERVAL = 20;
    private static final int RAIN_PER_CYCLE = 20;
    private static final int DRAW_PER_CYCLE = 50;
    private static final int GROWTH_ATTEMPTS = 4;
    private static final int WATER_PER_GROWTH = 5;
    private static final float WATER_GROWTH_CHANCE = 0.33F;
    private static final int[] RADII = {3, 4, 5, 6, HYDRATE_RADIUS};
    private static final int COPPER_CHANCE = 20;

    private static final float SPIN_SPEED = 6.0F;
    private static final float SPIN_ACCEL = 0.3F;
    private static final double NOZZLE_REACH = 7.5D / 16.0D;
    private static final double NOZZLE_HEIGHT = 9.5D / 16.0D;
    private static final double SPRAY_HEIGHT = 11.5D / 16.0D;
    private static final double SPRAY_TRAVEL = 8.3D;
    private static final int PREVIEW_TICKS = 100;
    private static final DustParticleOptions PREVIEW_DUST = new DustParticleOptions(new Vector3f(0.3F, 0.6F, 1.0F), 1.0F);

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(Fluids.WATER);
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    };

    private final NonNullList<ItemStack> fertilizerSlot = NonNullList.withSize(1, ItemStack.EMPTY);
    private final IItemHandler fertilizerHandler = new SprinklerItemHandler(this);
    private int hydrateTimer;
    private int bonemealTimer;
    private int refillTimer;

    private float angle;
    private float prevAngle;
    private float speed;
    private int previewTicks;
    private int radius = HYDRATE_RADIUS;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity be) {
        be.refill(level, pos);

        if (level.hasNeighborSignal(pos) || level.isRainingAt(pos.above())) {
            be.hydrateTimer = 0;
            be.bonemealTimer = 0;
            return;
        }

        if (++be.hydrateTimer >= HYDRATE_INTERVAL) {
            be.hydrateTimer = 0;
            if (be.tank.getFluidAmount() >= WATER_PER_CYCLE)
                be.hydrateFarmland((ServerLevel) level, pos);
            if (be.tank.getFluidAmount() >= WATER_PER_GROWTH)
                be.boostGrowth((ServerLevel) level, pos);
            if (be.tank.getFluidAmount() >= WATER_PER_FIRE)
                be.extinguishFires((ServerLevel) level, pos);
            if (be.tank.getFluidAmount() >= WATER_PER_CYCLE)
                be.soakArea((ServerLevel) level, pos);
            if (be.tank.getFluidAmount() >= WATER_PER_CYCLE)
                be.washManure((ServerLevel) level, pos);
            if (be.tank.getFluidAmount() >= WATER_PER_CYCLE)
                be.douseEntities((ServerLevel) level, pos);
        }
        if (++be.bonemealTimer >= BONEMEAL_INTERVAL) {
            be.bonemealTimer = 0;
            if (!be.fertilizerSlot.get(0).isEmpty())
                be.tryApplyFertilizer((ServerLevel) level, pos);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity be) {
        be.prevAngle = be.angle;
        be.speed = Mth.approach(be.speed, be.isActive() ? SPIN_SPEED : 0.0F, SPIN_ACCEL);
        be.angle += be.speed;
        if (be.angle >= 360.0F) {
            be.angle -= 360.0F;
            be.prevAngle -= 360.0F;
        }

        RandomSource random = level.getRandom();
        if (be.speed > SPIN_SPEED * 0.5F) {
            be.spray(level, pos, random);
        } else if (!be.tank.isEmpty() && random.nextInt(6) == 0) {
            Offset nozzle = be.nozzle(random.nextInt(4));
            level.addParticle(ParticleTypes.DRIPPING_WATER, pos.getX() + 0.5D + nozzle.x * NOZZLE_REACH, pos.getY() + NOZZLE_HEIGHT, pos.getZ() + 0.5D + nozzle.z * NOZZLE_REACH, 0.0D, 0.0D, 0.0D);
        }

        if (be.previewTicks > 0) {
            if (be.previewTicks % 5 == 0) be.drawArea(level, pos);
            be.previewTicks--;
        }
    }

    public boolean isActive() {
        return level != null && !tank.isEmpty() && !level.hasNeighborSignal(worldPosition) && !isResting();
    }

    public boolean isResting() {
        return level != null && level.isRainingAt(worldPosition.above());
    }

    public float getAngle(float partialTick) {
        return Mth.lerp(partialTick, prevAngle, angle);
    }

    public void showArea() {
        previewTicks = PREVIEW_TICKS;
    }

    public int getRadius() {
        return radius;
    }

    public void cycleRadius() {
        int index = 0;
        for (int i = 0; i < RADII.length; i++) {
            if (RADII[i] == radius) index = i;
        }
        radius = RADII[(index + 1) % RADII.length];
        previewTicks = PREVIEW_TICKS;
        markUpdated();
    }

    private record Offset(double x, double z) {}

    private Offset nozzle(int index) {
        double rad = Math.toRadians(angle + index * 90.0F);
        return new Offset(Math.cos(rad), -Math.sin(rad));
    }

    private void spray(Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + SPRAY_HEIGHT;
        double cz = pos.getZ() + 0.5D;
        double reach = (radius + 0.5D - NOZZLE_REACH) / SPRAY_TRAVEL;
        for (int i = 0; i < 4; i++) {
            Offset dir = nozzle(i);
            double power = reach * (0.4D + 0.6D * Math.sqrt(random.nextDouble()));
            level.addParticle(ParticleTypes.SPLASH, cx + dir.x * NOZZLE_REACH, cy, cz + dir.z * NOZZLE_REACH, dir.x * power, 0.0D, dir.z * power);
        }
    }

    private void drawArea(Level level, BlockPos pos) {
        double min = -radius;
        double max = radius + 1;
        double y = pos.getY() + 0.1D;
        for (int i = -radius; i <= radius + 1; i++) {
            level.addParticle(PREVIEW_DUST, pos.getX() + i, y, pos.getZ() + min, 0.0D, 0.0D, 0.0D);
            level.addParticle(PREVIEW_DUST, pos.getX() + i, y, pos.getZ() + max, 0.0D, 0.0D, 0.0D);
            level.addParticle(PREVIEW_DUST, pos.getX() + min, y, pos.getZ() + i, 0.0D, 0.0D, 0.0D);
            level.addParticle(PREVIEW_DUST, pos.getX() + max, y, pos.getZ() + i, 0.0D, 0.0D, 0.0D);
        }
    }

    private void refill(Level level, BlockPos pos) {
        if (tank.getSpace() <= 0) return;
        if (++refillTimer < RAIN_INTERVAL) return;
        refillTimer = 0;

        if (level.isRainingAt(pos.above()))
            tank.fill(new FluidStack(Fluids.WATER, RAIN_PER_CYCLE), IFluidHandler.FluidAction.EXECUTE);

        for (Direction direction : Direction.values()) {
            if (direction == Direction.UP) continue;

            BlockState neighbour = level.getBlockState(pos.relative(direction));
            if (!neighbour.getFluidState().isSource() || !neighbour.getFluidState().is(Fluids.WATER)) continue;

            tank.fill(new FluidStack(Fluids.WATER, DRAW_PER_CYCLE), IFluidHandler.FluidAction.EXECUTE);
            return;
        }
    }

    public IItemHandler getFertilizerHandler() {
        return fertilizerHandler;
    }

    public NonNullList<ItemStack> getFertilizerSlot() {
        return fertilizerSlot;
    }

    private boolean hasFertilizableCrop(ServerLevel level, BlockPos center) {
        for (BlockPos scan : BlockPos.betweenClosed(
                center.offset(-radius, 0, -radius),
                center.offset(radius, 2, radius))) {
            BlockState state = level.getBlockState(scan);
            if (!isCrop(state) || !(state.getBlock() instanceof BonemealableBlock bonemealable)) continue;
            if (bonemealable.isValidBonemealTarget(level, scan, state)) return true;
        }
        return false;
    }

    private boolean hydrateFarmland(ServerLevel level, BlockPos center) {
        boolean hydrated = false;
        List<BlockPos> splashTargets = new ArrayList<>();
        for (BlockPos scan : BlockPos.betweenClosed(
                center.offset(-radius, -1, -radius),
                center.offset(radius, 1, radius))) {
            BlockState s = level.getBlockState(scan);
            if (s.hasProperty(BlockStateProperties.MOISTURE) && s.getValue(BlockStateProperties.MOISTURE) < 7) {
                level.setBlock(scan, s.setValue(BlockStateProperties.MOISTURE, 7), Block.UPDATE_CLIENTS);
                hydrated = true;
                if (splashTargets.size() < 6) splashTargets.add(scan.immutable());
            }
        }
        if (!hydrated) return false;
        tank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        for (BlockPos wp : splashTargets)
            level.sendParticles(ParticleTypes.SPLASH,
                    wp.getX() + 0.5, wp.getY() + 1.0, wp.getZ() + 0.5,
                    15, 0.4, 0.05, 0.4, 0.1);
        return true;
    }

    private void boostGrowth(ServerLevel level, BlockPos center) {
        int attempts = Math.max(1, Math.round(GROWTH_ATTEMPTS * (float) (radius * radius) / (HYDRATE_RADIUS * HYDRATE_RADIUS)));
        for (int attempt = 0; attempt < attempts && tank.getFluidAmount() >= WATER_PER_GROWTH; attempt++) {
            int x = center.getX() + level.random.nextInt(radius * 2 + 1) - radius;
            int z = center.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
            for (int dy = 2; dy >= -1; dy--) {
                BlockPos target = new BlockPos(x, center.getY() + dy, z);
                BlockState state = level.getBlockState(target);
                if (!isPlant(level, target, state) || !state.isRandomlyTicking()) continue;
                tank.drain(WATER_PER_GROWTH, IFluidHandler.FluidAction.EXECUTE);
                if (level.random.nextFloat() < WATER_GROWTH_CHANCE) {
                    state.randomTick(level, target, level.random);
                    if (level.getBlockState(target) != state) {
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 3, 0.25, 0.25, 0.25, 0);
                    }
                }
                break;
            }
        }
    }

    private void extinguishFires(ServerLevel level, BlockPos center) {
        boolean extinguished = false;
        for (BlockPos scan : BlockPos.betweenClosed(
                center.offset(-radius, -1, -radius),
                center.offset(radius, 3, radius))) {
            if (tank.getFluidAmount() < WATER_PER_FIRE) break;
            if (!(level.getBlockState(scan).getBlock() instanceof BaseFireBlock)) continue;
            level.removeBlock(scan, false);
            level.playSound(null, scan, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
            tank.drain(WATER_PER_FIRE, IFluidHandler.FluidAction.EXECUTE);
            extinguished = true;
        }
        if (extinguished) {
            HHSimpleTrigger.trigger(HHModTriggers.SPRINKLER_EXTINGUISHED.get(),
                    level.getNearestPlayer(center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D, 32.0D, EntitySelector.NO_SPECTATORS));
        }
    }

    private void soakArea(ServerLevel level, BlockPos center) {
        boolean soaked = false;
        for (BlockPos scan : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 2, radius))) {
            BlockState soakedState = soak(level, level.getBlockState(scan));
            if (soakedState == null) continue;
            level.setBlockAndUpdate(scan, soakedState);
            soaked = true;
        }
        if (soaked) tank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
    }

    @Nullable
    private static BlockState soak(ServerLevel level, BlockState state) {
        if (state.is(Blocks.SNOW)) return Blocks.AIR.defaultBlockState();
        if (state.is(Blocks.ICE)) return Blocks.WATER.defaultBlockState();
        if (state.getBlock() instanceof ConcretePowderBlock) return hardened(state);
        if (state.getBlock() instanceof WeatheringCopper copper && level.random.nextInt(COPPER_CHANCE) == 0) return copper.getNext(state).orElse(null);
        return null;
    }

    @Nullable
    public static BlockState hardened(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!id.getPath().endsWith("_powder")) return null;
        ResourceLocation solid = id.withPath(id.getPath().substring(0, id.getPath().length() - "_powder".length()));
        return BuiltInRegistries.BLOCK.getOptional(solid).map(Block::defaultBlockState).orElse(null);
    }

    private void washManure(ServerLevel level, BlockPos center) {
        List<ManurePile> piles = level.getEntitiesOfClass(ManurePile.class, new AABB(center).inflate(radius, 2, radius));
        if (piles.isEmpty()) return;
        ManurePile pile = piles.get(0);
        addFertilizer(new ItemStack(HHModItems.MANURE.get()), false);
        tank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        level.sendParticles(ParticleTypes.SPLASH, pile.getX(), pile.getY() + 0.2D, pile.getZ(), 8, 0.2D, 0.05D, 0.2D, 0.1D);
        if (pile.getCount() > 1) {
            pile.setCount(pile.getCount() - 1);
        } else {
            pile.discard();
        }
    }

    private void douseEntities(ServerLevel level, BlockPos center) {
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(radius, 3, radius), target -> target.isOnFire() && !(target instanceof Enemy))) {
            if (tank.getFluidAmount() < WATER_PER_CYCLE) return;
            entity.clearFire();
            level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.NEUTRAL, 0.7F, 1.6F);
            tank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void tryApplyFertilizer(ServerLevel level, BlockPos center) {
        if (!hasFertilizableCrop(level, center)) return;

        int r = radius;
        for (int attempt = 0; attempt < 3; attempt++) {
            int x = center.getX() + level.random.nextInt(r * 2 + 1) - r;
            int z = center.getZ() + level.random.nextInt(r * 2 + 1) - r;
            for (int dy = 2; dy >= 0; dy--) {
                BlockPos candidate = new BlockPos(x, center.getY() + dy, z);
                BlockState s = level.getBlockState(candidate);
                if (!isCrop(s)) continue;
                if (!(s.getBlock() instanceof BonemealableBlock bonemealable)) continue;
                if (!bonemealable.isValidBonemealTarget(level, candidate, s)) continue;
                if (bonemealable.isBonemealSuccess(level, level.random, candidate, s))
                    bonemealable.performBonemeal(level, level.random, candidate, s);
                fertilizerSlot.get(0).shrink(1);
                markUpdated();
                level.playSound(null, candidate, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        candidate.getX() + 0.5, candidate.getY() + 0.5, candidate.getZ() + 0.5,
                        8, 0.4, 0.4, 0.4, 0.0);
                return;
            }
        }
    }

    private static boolean isCrop(BlockState state) {
        return state.is(BlockTags.CROPS)
                || state.getBlock() instanceof CropBlock
                || state.getBlock() instanceof IHarvestable;
    }

    private static boolean isPlant(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        boolean growable = block instanceof BonemealableBlock || state.is(BlockTags.CROPS) || block instanceof SugarCaneBlock || block instanceof CactusBlock;
        return growable && !state.isCollisionShapeFullBlock(level, pos);
    }

    public int addFertilizer(ItemStack stack, boolean isCreative) {
        if (!stack.is(HHModTags.BONEMEAL_SUBSTITUTES)) return 0;
        ItemStack stored = fertilizerSlot.get(0);
        if (stored.isEmpty()) {
            fertilizerSlot.set(0, stack.copyWithCount(1));
            if (!isCreative) stack.shrink(1);
            markUpdated();
            return 1;
        }
        if (!stored.is(stack.getItem())) return 0;
        int space = stored.getMaxStackSize() - stored.getCount();
        if (space <= 0) return 0;
        int toAdd = Math.min(stack.getCount(), space);
        stored.grow(toAdd);
        if (!isCreative) stack.shrink(toAdd);
        markUpdated();
        return toAdd;
    }

    public ItemStack getFertilizer() {
        return fertilizerSlot.get(0);
    }

    public FluidTank getFluidTank() {
        return tank;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        ContainerHelper.saveAllItems(tag, fertilizerSlot, registries);
        tag.putInt("Radius", radius);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Tank")) tank.readFromNBT(registries, tag.getCompound("Tank"));
        fertilizerSlot.set(0, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, fertilizerSlot, registries);
        radius = tag.contains("Radius") ? Mth.clamp(tag.getInt("Radius"), RADII[0], HYDRATE_RADIUS) : HYDRATE_RADIUS;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        int water = input.getOrDefault(HHModDataComponents.WATER_LEVEL.get(), 0);
        if (water > 0) tank.setFluid(new FluidStack(Fluids.WATER, Math.min(water, CAPACITY)));
        ItemContainerContents contents = input.get(DataComponents.CONTAINER);
        if (contents != null) contents.copyInto(fertilizerSlot);
        Integer range = input.get(HHModDataComponents.SPRINKLER_RANGE.get());
        if (range != null) radius = Mth.clamp(range, RADII[0], HYDRATE_RADIUS);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!tank.isEmpty()) components.set(HHModDataComponents.WATER_LEVEL.get(), tank.getFluidAmount());
        if (!fertilizerSlot.get(0).isEmpty()) components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(fertilizerSlot));
        if (radius != HYDRATE_RADIUS) components.set(HHModDataComponents.SPRINKLER_RANGE.get(), radius);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Tank");
        tag.remove("Items");
        tag.remove("Radius");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        ContainerHelper.saveAllItems(tag, fertilizerSlot, registries);
        tag.putInt("Radius", radius);
        return tag;
    }
}