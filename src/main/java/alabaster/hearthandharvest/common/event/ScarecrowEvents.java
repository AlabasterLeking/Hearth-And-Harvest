package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = "hearthandharvest", bus = EventBusSubscriber.Bus.GAME)
public class ScarecrowEvents {

    private static final int CHECK_INTERVAL = 20;
    private static final int TELEPORT_ATTEMPTS = 16;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof EnderMan enderman) || !(enderman.level() instanceof ServerLevel level)) return;
        if ((enderman.tickCount + enderman.getId()) % CHECK_INTERVAL != 0) return;
        if (!enderman.isAlive() || enderman.getTarget() != null) return;

        int radius = Config.SCARECROW_ENDERMAN_RADIUS.get();
        if (radius <= 0) return;

        BlockPos scarecrow = findScarecrow(level, enderman.blockPosition(), radius);
        if (scarecrow != null) teleportAway(level, enderman, scarecrow, radius);
    }

    @Nullable
    private static BlockPos findScarecrow(ServerLevel level, BlockPos center, int radius) {
        int height = Math.max(2, radius / 2);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -height, -radius), center.offset(radius, height, radius))) {
            if (level.getBlockState(pos).is(HHModBlocks.SCARECROW.get())) return pos.immutable();
        }
        return null;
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
