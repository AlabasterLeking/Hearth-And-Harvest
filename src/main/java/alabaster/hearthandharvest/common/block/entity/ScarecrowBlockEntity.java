package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import alabaster.hearthandharvest.common.entity.crow.CrowEntity;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModEntities;
import alabaster.hearthandharvest.common.registry.HHModSounds;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public class ScarecrowBlockEntity extends HHSyncedBlockEntity {
    public static final String CROW_EXPIRY = "hearthandharvest:scarecrow_crow_expiry";
    public static final Vec3[] PERCHES = {new Vec3(15.5D, 22.2D, 8.0D), new Vec3(3.0D, 29.0D, 9.5D)};
    public static final float[] PERCH_YAWS = {-90.0F, 110.0F};
    private static final DustParticleOptions CROW_DUST = new DustParticleOptions(new Vector3f(0.08F, 0.08F, 0.1F), 0.8F);

    private static final Map<Level, Set<BlockPos>> HAUNTED = new WeakHashMap<>();
    private static final Map<Level, Set<BlockPos>> SCARECROWS = new WeakHashMap<>();
    private static final String BELL_DAY = "hearthandharvest:scarecrow_bell_day";

    private static final double WATCH_RANGE = 32.0D;
    private static final double WATCH_DOT = 0.35D;
    private static final float TURN_SPEED = 4.5F;
    private static final float STARE_SPEED = 12.0F;
    private static final int PARTICLE_CHANCE = 80;
    private static final int CROW_LAND_CHANCE = 15;
    private static final double CROW_CLEAR_RANGE = 12.0D;
    private static final double CROW_SCATTER_RANGE = 6.0D;
    private static final long CROW_LIFETIME = 40L;
    private static final int MOVED_SECONDS = 4;
    private static final int STARE_TIME = 18000;
    private static final int STARE_DURATION = 200;
    private static final double STARE_RANGE = 48.0D;

    private float yaw;
    private float prevYaw;
    private int baseRotation = -1;
    private boolean turning;
    private int perchedCrows;
    private int stareTarget = -1;
    private long stareUntil;
    private long lastStareDay = -1;
    private final Map<UUID, Integer> unwatched = new HashMap<>();

    public ScarecrowBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.SCARECROW.get(), pos, state);
    }

    public static boolean isNight(Level level) {
        if (level.dimensionType().hasFixedTime()) return false;
        long time = level.getDayTime() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    public static void track(Level level, BlockPos pos) {
        if (!level.isClientSide) HAUNTED.computeIfAbsent(level, l -> new HashSet<>()).add(pos.immutable());
    }

    public static void untrack(Level level, BlockPos pos) {
        Set<BlockPos> set = HAUNTED.get(level);
        if (set != null) set.remove(pos);
    }

    public static boolean isHaunted(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(HHModBlocks.SCARECROW.get()) && state.getValue(ScarecrowBlock.HAUNTED);
    }

    @Nullable
    public static BlockPos nearestHaunted(Level level, Vec3 center, double radius) {
        Set<BlockPos> set = HAUNTED.get(level);
        if (set == null || set.isEmpty()) return null;
        BlockPos nearest = null;
        double best = radius * radius;
        Iterator<BlockPos> iterator = set.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            double dist = Vec3.atBottomCenterOf(pos).add(0.0D, 1.0D, 0.0D).distanceToSqr(center);
            if (dist > best) continue;
            if (!level.isLoaded(pos) || !isHaunted(level, pos)) {
                iterator.remove();
                continue;
            }
            best = dist;
            nearest = pos;
        }
        return nearest;
    }

    @Nullable
    public static BlockPos nearestScarecrow(Level level, BlockPos center, int radius, int height) {
        Set<BlockPos> set = SCARECROWS.get(level);
        if (set == null || set.isEmpty()) return null;
        BlockPos nearest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : set) {
            if (Math.abs(pos.getX() - center.getX()) > radius || Math.abs(pos.getZ() - center.getZ()) > radius || Math.abs(pos.getY() - center.getY()) > height) continue;
            double dist = pos.distSqr(center);
            if (dist < best) {
                best = dist;
                nearest = pos;
            }
        }
        return nearest;
    }

    public static boolean isWatchedBy(Player player, Vec3 center) {
        Vec3 toward = center.subtract(player.getEyePosition()).normalize();
        return player.getViewVector(1.0F).dot(toward) > WATCH_DOT;
    }

    public static Vec3 perchPosition(BlockPos pos, float facing, int slot) {
        Vec3 perch = PERCHES[slot];
        double angle = Math.toRadians(180.0F - facing);
        double x = (perch.x - 8.0D) / 16.0D;
        double z = (perch.z - 8.0D) / 16.0D;
        double rx = x * Math.cos(angle) + z * Math.sin(angle);
        double rz = -x * Math.sin(angle) + z * Math.cos(angle);
        return new Vec3(pos.getX() + 0.5D + rx, pos.getY() + perch.y / 16.0D, pos.getZ() + 0.5D + rz);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level == null || level.isClientSide) return;
        SCARECROWS.computeIfAbsent(level, l -> new HashSet<>()).add(worldPosition.immutable());
        if (getBlockState().getValue(ScarecrowBlock.HAUNTED)) track(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level == null || level.isClientSide) return;
        untrack(level, worldPosition);
        Set<BlockPos> set = SCARECROWS.get(level);
        if (set != null) set.remove(worldPosition);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ScarecrowBlockEntity scarecrow) {
        int rotation = state.getValue(ScarecrowBlock.ROTATION);
        float base = ScarecrowBlock.facingYaw(rotation);
        scarecrow.prevYaw = scarecrow.yaw;

        if (scarecrow.baseRotation != rotation || !state.getValue(ScarecrowBlock.HAUNTED)) {
            scarecrow.baseRotation = rotation;
            scarecrow.yaw = base;
            scarecrow.prevYaw = base;
            scarecrow.turning = false;
            return;
        }

        Vec3 center = Vec3.atBottomCenterOf(pos).add(0.0D, 1.5D, 0.0D);
        boolean night = isNight(level);
        if (night) spawnParticle(level, center, level.getRandom());

        if (scarecrow.stareUntil > level.getGameTime()) {
            Entity stared = level.getEntity(scarecrow.stareTarget);
            if (stared != null) {
                scarecrow.yaw = Mth.wrapDegrees(Mth.approachDegrees(scarecrow.yaw, yawToward(center, stared.position()), STARE_SPEED));
                scarecrow.turning = false;
                return;
            }
        }

        double range = WATCH_RANGE * WATCH_RANGE;
        Player target = null;
        boolean watched = false;
        for (Player player : level.players()) {
            if (player.isSpectator()) continue;
            double dist = player.distanceToSqr(center);
            if (dist > WATCH_RANGE * WATCH_RANGE) continue;
            if (isWatchedBy(player, center)) watched = true;
            if (dist < range) {
                range = dist;
                target = player;
            }
        }

        boolean wasTurning = scarecrow.turning;
        scarecrow.turning = false;
        if (watched) return;

        float desired = night && target != null ? yawToward(center, target.position()) : base;
        if (Mth.degreesDifferenceAbs(scarecrow.yaw, desired) < 1.0F) return;

        scarecrow.yaw = Mth.wrapDegrees(Mth.approachDegrees(scarecrow.yaw, desired, TURN_SPEED));
        scarecrow.turning = true;
        if (!wasTurning && night) {
            level.playLocalSound(center.x, center.y, center.z, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.6F, 0.5F, false);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ScarecrowBlockEntity scarecrow) {
        if ((level.getGameTime() + pos.asLong()) % 20L != 0L) return;
        addUpper(level, pos, state);
        if (!state.getValue(ScarecrowBlock.HAUNTED) || !(level instanceof ServerLevel server)) return;

        Vec3 center = Vec3.atBottomCenterOf(pos).add(0.0D, 1.5D, 0.0D);
        boolean night = isNight(level);
        List<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : server.players()) {
            if (!player.isSpectator() && player.distanceToSqr(center) < 64.0D * 64.0D) players.add(player);
        }

        scarecrow.trackWatchers(players, center, night);
        if (!night) {
            scarecrow.unwatched.clear();
            scarecrow.vanishCrows(server, pos, state);
            return;
        }

        if (Config.SCARECROW_HAUNTED_CROWS.get()) {
            scarecrow.tickCrows(server, pos, state, players, center);
        } else {
            scarecrow.vanishCrows(server, pos, state);
        }
        scarecrow.tickHarvestMoon(server, players, center);
    }

    private static void addUpper(Level level, BlockPos pos, BlockState state) {
        if (ScarecrowBlock.isUpper(state) || ScarecrowBlock.hasUpper(level, pos)) return;
        BlockPos above = pos.above();
        if (above.getY() >= level.getMaxBuildHeight() || !level.getBlockState(above).canBeReplaced()) return;
        level.setBlock(above, ScarecrowBlock.migrate(state).setValue(ScarecrowBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    private void trackWatchers(List<ServerPlayer> players, Vec3 center, boolean night) {
        for (ServerPlayer player : players) {
            if (player.distanceToSqr(center) > 16.0D * 16.0D) {
                unwatched.remove(player.getUUID());
                continue;
            }
            if (isWatchedBy(player, center)) {
                if (night && unwatched.getOrDefault(player.getUUID(), 0) >= MOVED_SECONDS) {
                    HHModTriggers.SCARECROW_MOVED.get().trigger(player);
                }
                unwatched.put(player.getUUID(), 0);
            } else {
                unwatched.merge(player.getUUID(), 1, Integer::sum);
            }
        }
    }

    private void tickCrows(ServerLevel level, BlockPos pos, BlockState state, List<ServerPlayer> players, Vec3 center) {
        double nearest = players.stream().mapToDouble(player -> Math.sqrt(player.distanceToSqr(center))).min().orElse(Double.MAX_VALUE);
        if (perchedCrows > 0 && nearest < CROW_SCATTER_RANGE) {
            scatterCrows(level, pos, state, players);
        } else if (perchedCrows < PERCHES.length && nearest > CROW_CLEAR_RANGE && level.random.nextInt(CROW_LAND_CHANCE) == 0) {
            Vec3 perch = perchPosition(pos, ScarecrowBlock.facingYaw(state.getValue(ScarecrowBlock.ROTATION)), perchedCrows);
            arrive(level, perch.x, perch.y + 0.2D, perch.z);
            setPerchedCrows(perchedCrows + 1);
        }
    }

    private void scatterCrows(ServerLevel level, BlockPos pos, BlockState state, List<ServerPlayer> players) {
        float facing = ScarecrowBlock.facingYaw(state.getValue(ScarecrowBlock.ROTATION));
        ServerPlayer scarer = null;
        double best = Double.MAX_VALUE;
        for (ServerPlayer player : players) {
            double dist = player.distanceToSqr(Vec3.atCenterOf(pos));
            if (dist < best) {
                best = dist;
                scarer = player;
            }
        }
        Vec3 threat = scarer == null ? Vec3.atCenterOf(pos) : scarer.position();
        if (scarer != null) HHModTriggers.SCARECROW_CROWS.get().trigger(scarer);
        for (int slot = 0; slot < perchedCrows; slot++) {
            CrowEntity crow = HHModEntities.CROW.get().create(level);
            if (crow == null) continue;
            Vec3 perch = perchPosition(pos, facing, slot);
            Vec3 away = perch.subtract(threat).multiply(1.0D, 0.0D, 1.0D).normalize();
            crow.moveTo(perch.x, perch.y, perch.z, (float) (Mth.atan2(-away.x, away.z) * Mth.RAD_TO_DEG), 0.0F);
            crow.setDeltaMovement(away.x * 0.3D, 0.45D, away.z * 0.3D);
            crow.getPersistentData().putLong(CROW_EXPIRY, level.getGameTime() + CROW_LIFETIME);
            level.addFreshEntity(crow);
            crow.getNavigation().moveTo(perch.x + away.x * 16.0D, perch.y + 8.0D, perch.z + away.z * 16.0D, 1.6D);
        }
        level.playSound(null, pos, HHModSounds.CROW_SQUAWK.get(), SoundSource.NEUTRAL, 1.0F, 0.9F);
        level.playSound(null, pos, SoundEvents.PARROT_FLY, SoundSource.NEUTRAL, 1.0F, 0.8F);
        setPerchedCrows(0);
    }

    private void vanishCrows(ServerLevel level, BlockPos pos, BlockState state) {
        if (perchedCrows <= 0) return;
        float facing = ScarecrowBlock.facingYaw(state.getValue(ScarecrowBlock.ROTATION));
        for (int slot = 0; slot < perchedCrows; slot++) {
            Vec3 perch = perchPosition(pos, facing, slot);
            poof(level, perch.x, perch.y + 0.2D, perch.z);
        }
        setPerchedCrows(0);
    }

    public void release(ServerLevel level) {
        vanishCrows(level, worldPosition, getBlockState());
        unwatched.clear();
        stareUntil = 0L;
        markUpdated();
    }

    public static void poof(ServerLevel level, double x, double y, double z) {
        level.sendParticles(CROW_DUST, x, y, z, 10, 0.15D, 0.12D, 0.15D, 0.0D);
        level.sendParticles(ParticleTypes.SOUL, x, y, z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
    }

    public static void arrive(ServerLevel level, double x, double y, double z) {
        poof(level, x, y, z);
        level.playSound(null, x, y, z, HHModSounds.CROW_SQUAWK.get(), SoundSource.NEUTRAL, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
    }

    private void tickHarvestMoon(ServerLevel level, List<ServerPlayer> players, Vec3 center) {
        long day = level.getDayTime() / 24000L;
        long time = level.getDayTime() % 24000L;
        if (level.getMoonPhase() != 0 || time < STARE_TIME || time >= STARE_TIME + 40L || lastStareDay == day) return;
        lastStareDay = day;

        ServerPlayer target = null;
        double best = STARE_RANGE * STARE_RANGE;
        for (ServerPlayer player : players) {
            double dist = player.distanceToSqr(center);
            if (dist < best) {
                best = dist;
                target = player;
            }
        }
        if (target == null) return;

        stareTarget = target.getId();
        stareUntil = level.getGameTime() + STARE_DURATION;
        markUpdated();
        CompoundTag data = target.getPersistentData();
        if (!data.contains(BELL_DAY) || data.getLong(BELL_DAY) != day) {
            data.putLong(BELL_DAY, day);
            target.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 2.0F, 0.5F);
        }
    }

    private static float yawToward(Vec3 from, Vec3 to) {
        return (float) (Mth.atan2(-(to.x - from.x), to.z - from.z) * Mth.RAD_TO_DEG);
    }

    private static void spawnParticle(Level level, Vec3 center, RandomSource random) {
        if (random.nextInt(PARTICLE_CHANCE) != 0) return;
        double x = center.x + (random.nextDouble() - 0.5D) * 0.4D;
        double y = center.y + 0.1D + random.nextDouble() * 0.3D;
        double z = center.z + (random.nextDouble() - 0.5D) * 0.4D;
        level.addParticle(ParticleTypes.SOUL, x, y, z, 0.0D, 0.015D, 0.0D);
    }

    private void setPerchedCrows(int count) {
        perchedCrows = count;
        markUpdated();
    }

    public int getPerchedCrows() {
        return perchedCrows;
    }

    public boolean hasYaw() {
        return baseRotation >= 0;
    }

    public float getYaw(float partialTick) {
        return Mth.rotLerp(partialTick, prevYaw, yaw);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (perchedCrows > 0) tag.putInt("Crows", perchedCrows);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        perchedCrows = tag.getInt("Crows");
        if (tag.contains("StareTarget")) {
            stareTarget = tag.getInt("StareTarget");
            stareUntil = tag.getLong("StareUntil");
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("StareTarget", stareTarget);
        tag.putLong("StareUntil", stareUntil);
        return tag;
    }
}