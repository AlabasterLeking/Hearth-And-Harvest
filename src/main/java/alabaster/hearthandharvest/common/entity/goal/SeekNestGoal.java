package alabaster.hearthandharvest.common.entity.goal;

import alabaster.hearthandharvest.common.block.entity.NestBlockEntity;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class SeekNestGoal extends Goal {
    private static final int SEARCH_RANGE = 12;
    private static final int VERTICAL_RANGE = 4;
    private static final int SEARCH_INTERVAL = 40;
    private static final int REPATH_INTERVAL = 20;
    private static final int START_SEEKING_AT = 600;
    private static final int MAX_HOLD_TICKS = 600;
    private static final int TRAVEL_LIMIT = 300;
    private static final int PATH_CANDIDATES = 3;
    private static final double OCCUPIED_DISTANCE = 1.2D;
    private static final Map<Class<?>, MethodHandle[]> EGG_TIMERS = new ConcurrentHashMap<>();
    private static final MethodHandle[] NO_EGG_TIMER = new MethodHandle[0];

    private final Animal animal;
    private final IntSupplier eggTime;
    private final IntConsumer setEggTime;
    private final double speed;

    private BlockPos nestPos;
    private int searchCooldown;
    private int repathTimer;
    private int travelTicks;
    private int holdTicks;

    private SeekNestGoal(Animal animal, IntSupplier eggTime, IntConsumer setEggTime, double speed) {
        this.animal = animal;
        this.eggTime = eggTime;
        this.setEggTime = setEggTime;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Nullable
    public static SeekNestGoal create(Animal animal, double speed) {
        if (animal instanceof Chicken chicken) {
            return new SeekNestGoal(chicken, () -> chicken.eggTime, time -> chicken.eggTime = time, speed);
        }
        MethodHandle[] timer = EGG_TIMERS.computeIfAbsent(animal.getClass(), SeekNestGoal::findEggTimer);
        if (timer.length == 0) return null;
        return new SeekNestGoal(animal, () -> getEggTime(timer[0], animal), time -> setEggTime(timer[1], animal, time), speed);
    }

    private static MethodHandle[] findEggTimer(Class<?> type) {
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            return new MethodHandle[]{
                    lookup.findVirtual(type, "getEggTimer", MethodType.methodType(int.class)),
                    lookup.findVirtual(type, "setEggTimer", MethodType.methodType(void.class, int.class))
            };
        } catch (NoSuchMethodException | IllegalAccessException e) {
            return NO_EGG_TIMER;
        }
    }

    private static int getEggTime(MethodHandle getter, Animal animal) {
        try {
            return (int) getter.invoke(animal);
        } catch (Throwable e) {
            return Integer.MAX_VALUE;
        }
    }

    private static void setEggTime(MethodHandle setter, Animal animal, int time) {
        try {
            setter.invoke(animal, time);
        } catch (Throwable ignored) {
        }
    }

    private boolean isLayingSoon() {
        return !animal.isBaby() && !animal.isInLove() && eggTime.getAsInt() <= START_SEEKING_AT;
    }

    @Override
    public boolean canUse() {
        if (!isLayingSoon()) return false;
        if (--searchCooldown > 0) return false;
        searchCooldown = SEARCH_INTERVAL;

        nestPos = findNest();
        return nestPos != null;
    }

    @Override
    public boolean canContinueToUse() {
        return nestPos != null
            && isLayingSoon()
            && travelTicks < TRAVEL_LIMIT
            && isUsableNest(nestPos);
    }

    @Override
    public void start() {
        claim(nestPos);
        repathTimer = 0;
        travelTicks = 0;
        holdTicks = 0;
        moveToNest();
    }

    @Override
    public void stop() {
        claim(null);
        nestPos = null;
        searchCooldown = SEARCH_INTERVAL;
        holdTicks = 0;
        animal.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        animal.getLookControl().setLookAt(nestPos.getX() + 0.5D, nestPos.getY() + 0.5D, nestPos.getZ() + 0.5D);

        if (isOnNest()) {
            travelTicks = 0;
            animal.getNavigation().stop();
            return;
        }

        travelTicks++;
        if (--repathTimer <= 0 || animal.getNavigation().isDone()) {
            repathTimer = REPATH_INTERVAL;
            moveToNest();
        }

        if (eggTime.getAsInt() <= 1 && holdTicks < MAX_HOLD_TICKS) {
            setEggTime.accept(2);
            holdTicks++;
        }
    }

    private boolean isOnNest() {
        return animal.blockPosition().equals(nestPos);
    }

    private void moveToNest() {
        animal.getNavigation().moveTo(nestPos.getX() + 0.5D, nestPos.getY(), nestPos.getZ() + 0.5D, speed);
    }

    private void claim(@Nullable BlockPos pos) {
        animal.setData(HHModAttachments.CLAIMED_NEST.get(), pos == null ? 0L : pos.asLong());
    }

    @Nullable
    private BlockPos findNest() {
        Level level = animal.level();
        BlockPos origin = animal.blockPosition();
        List<BlockPos> candidates = new ArrayList<>();
        List<Animal> others = nearbyLayers(SEARCH_RANGE * 2);

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SEARCH_RANGE, -VERTICAL_RANGE, -SEARCH_RANGE),
                origin.offset(SEARCH_RANGE, VERTICAL_RANGE, SEARCH_RANGE))) {
            if (!level.getBlockState(pos).is(HHModTags.NESTS)) continue;
            BlockPos nest = pos.immutable();
            if (!isUsableNest(nest) || isTakenByOther(nest, others)) continue;
            candidates.add(nest);
        }

        candidates.sort(Comparator.comparingDouble(pos -> animal.distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D)));
        for (int i = 0; i < Math.min(PATH_CANDIDATES, candidates.size()); i++) {
            BlockPos candidate = candidates.get(i);
            if (animal.getNavigation().createPath(candidate, 1) != null) return candidate;
        }
        return null;
    }

    private boolean isUsableNest(BlockPos pos) {
        if (!animal.level().getBlockState(pos).is(HHModTags.NESTS)) return false;
        return !(animal.level().getBlockEntity(pos) instanceof NestBlockEntity nest) || nest.hasRoom();
    }

    private boolean isTakenByOther(BlockPos pos, List<Animal> others) {
        long packed = pos.asLong();
        AABB box = new AABB(pos).inflate(OCCUPIED_DISTANCE);
        for (Animal other : others) {
            if (other.getData(HHModAttachments.CLAIMED_NEST.get()) == packed) return true;
            if (!other.isBaby() && box.contains(other.position())) return true;
        }
        return false;
    }

    private List<Animal> nearbyLayers(double range) {
        return animal.level().getEntitiesOfClass(Animal.class, animal.getBoundingBox().inflate(range), other -> other != animal && other.getType() == animal.getType());
    }
}