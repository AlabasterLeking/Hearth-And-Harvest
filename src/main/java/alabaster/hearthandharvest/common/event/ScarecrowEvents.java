package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import alabaster.hearthandharvest.common.block.entity.ScarecrowBlockEntity;
import alabaster.hearthandharvest.common.entity.crow.CrowEntity;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class ScarecrowEvents {

    private static final int CHECK_INTERVAL = 20;
    private static final int TELEPORT_ATTEMPTS = 16;
    private static final double WATCHMAN_RADIUS = 6.0D;
    private static final double DRAIN_RADIUS = 2.5D;
    private static final float DRAIN_CHANCE = 0.5F;
    private static final float WITHER_CHANCE = 0.1F;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof CrowEntity crow) {
            tickScarecrowCrow(level, crow);
            return;
        }
        if ((event.getEntity().tickCount + event.getEntity().getId()) % CHECK_INTERVAL != 0) return;
        if (event.getEntity() instanceof EnderMan enderman) {
            tickEnderman(level, enderman);
        } else if (event.getEntity() instanceof Monster monster) {
            tickMonster(level, monster);
        }
    }

    private static void tickEnderman(ServerLevel level, EnderMan enderman) {
        if (!enderman.isAlive() || enderman.getTarget() != null) return;

        int radius = Config.SCARECROW_ENDERMAN_RADIUS.get();
        if (radius <= 0) return;

        BlockPos haunted = ScarecrowBlockEntity.nearestHaunted(level, enderman.position(), radius * 2.0D);
        if (haunted != null) {
            teleportAway(level, enderman, haunted, radius * 2);
            return;
        }
        BlockPos scarecrow = findScarecrow(level, enderman.blockPosition(), radius);
        if (scarecrow != null) teleportAway(level, enderman, scarecrow, radius);
    }

    private static void tickMonster(ServerLevel level, Monster monster) {
        if (!Config.SCARECROW_HAUNTED_SCARE_MOBS.get() || !monster.isAlive() || monster instanceof Warden || !ScarecrowBlockEntity.isNight(level)) return;
        BlockPos haunted = ScarecrowBlockEntity.nearestHaunted(level, monster.position(), WATCHMAN_RADIUS);
        if (haunted == null) return;
        Vec3 away = DefaultRandomPos.getPosAway(monster, 12, 7, Vec3.atBottomCenterOf(haunted));
        if (away == null) return;
        monster.setTarget(null);
        monster.getNavigation().moveTo(away.x, away.y, away.z, 1.3D);
    }

    private static void tickScarecrowCrow(ServerLevel level, CrowEntity crow) {
        CompoundTag data = crow.getPersistentData();
        if (!data.contains(ScarecrowBlockEntity.CROW_EXPIRY) || level.getGameTime() < data.getLong(ScarecrowBlockEntity.CROW_EXPIRY)) return;
        ScarecrowBlockEntity.poof(level, crow.getX(), crow.getY() + 0.2D, crow.getZ());
        ItemEntity feather = new ItemEntity(level, crow.getX(), crow.getY() + 0.2D, crow.getZ(), new ItemStack(HHModItems.CROW_FEATHER.get()));
        feather.setDefaultPickUpDelay();
        level.addFreshEntity(feather);
        crow.discard();
    }

    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Pre event) {
        if (!Config.SCARECROW_HAUNTED_CROP_DRAIN.get() || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        if (ScarecrowBlockEntity.nearestHaunted(level, Vec3.atCenterOf(pos), DRAIN_RADIUS) == null) return;
        RandomSource random = level.getRandom();
        BlockState state = event.getState();
        if (state.getBlock() instanceof CropBlock crop && crop.getAge(state) > 0 && random.nextFloat() < WITHER_CHANCE) {
            level.setBlock(pos, crop.getStateForAge(crop.getAge(state) - 1), Block.UPDATE_CLIENTS);
            level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D, 3, 0.25D, 0.1D, 0.25D, 0.02D);
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        } else if (random.nextFloat() < DRAIN_CHANCE) {
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos strike = BlockPos.containing(bolt.position());
        for (BlockPos pos : BlockPos.betweenClosed(strike.offset(-1, -3, -1), strike.offset(1, 0, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(HHModBlocks.SCARECROW.get())) ScarecrowBlock.haunt(level, pos.immutable(), state, bolt.getCause());
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownTrident trident) || !(trident.level() instanceof ServerLevel level)) return;
        if (!(event.getRayTraceResult() instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        if (!level.getBlockState(pos).is(HHModBlocks.SCARECROW.get()) || !level.isThundering() || !level.canSeeSky(pos.above())) return;
        Holder<Enchantment> channeling = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.CHANNELING);
        if (EnchantmentHelper.getItemEnchantmentLevel(channeling, trident.getWeaponItem()) <= 0) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(pos.above()));
        if (trident.getOwner() instanceof ServerPlayer player) bolt.setCause(player);
        level.addFreshEntity(bolt);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel) || !(event.getChunk() instanceof LevelChunk chunk)) return;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(HHModBlocks.SCARECROW.get()))) continue;
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!state.is(HHModBlocks.SCARECROW.get()) || ScarecrowBlock.isUpper(state)) continue;
                        BlockPos pos = chunk.getPos().getWorldPosition().offset(x, baseY + y, z);
                        BlockState migrated = ScarecrowBlock.migrate(state);
                        if (migrated != state) chunk.setBlockState(pos, migrated, false);
                        if (chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK) == null) {
                            chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private static BlockPos findScarecrow(ServerLevel level, BlockPos center, int radius) {
        return ScarecrowBlockEntity.nearestScarecrow(level, center, radius, Math.max(2, radius / 2));
    }

    private static void teleportAway(ServerLevel level, EnderMan enderman, BlockPos scarecrow, int radius) {
        RandomSource random = enderman.getRandom();
        double minDistSqr = (double) radius * radius;
        for (int i = 0; i < TELEPORT_ATTEMPTS; i++) {
            double x = enderman.getX() + (random.nextDouble() - 0.5D) * 64.0D;
            double y = enderman.getY() + (random.nextInt(64) - 32);
            double z = enderman.getZ() + (random.nextDouble() - 0.5D) * 64.0D;
            if (scarecrow.distToCenterSqr(x, scarecrow.getY(), z) <= minDistSqr) continue;
            if (teleportTo(level, enderman, x, y, z)) return;
        }
    }

    private static boolean teleportTo(ServerLevel level, EnderMan enderman, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(x, y, z).mutable();
        while (pos.getY() > level.getMinBuildHeight() && !level.getBlockState(pos).blocksMotion()) {
            pos.move(Direction.DOWN);
        }
        BlockState ground = level.getBlockState(pos);
        if (!ground.blocksMotion() || ground.getFluidState().is(FluidTags.WATER)) return false;

        EntityTeleportEvent.EnderEntity teleportEvent = EventHooks.onEnderTeleport(enderman, x, y, z);
        if (teleportEvent.isCanceled()) return false;

        Vec3 from = enderman.position();
        if (!enderman.randomTeleport(teleportEvent.getTargetX(), teleportEvent.getTargetY(), teleportEvent.getTargetZ(), true)) return false;

        level.gameEvent(GameEvent.TELEPORT, from, GameEvent.Context.of(enderman));
        if (!enderman.isSilent()) {
            level.playSound(null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, enderman.getSoundSource(), 1.0F, 1.0F);
            enderman.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        }
        return true;
    }
}