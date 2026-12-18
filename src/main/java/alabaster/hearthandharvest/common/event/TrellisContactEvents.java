package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class TrellisContactEvents {

    private static final int GROUNDED_INTERVAL = 5;
    private static final double REACH = 0.05D;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || !(living.level() instanceof ServerLevel level)) return;
        boolean groundedCheck = living.onGround() && (living.tickCount + living.getId()) % GROUNDED_INTERVAL == 0;
        if (!living.horizontalCollision && !groundedCheck) return;
        if (!living.isAlive() || living.isSpectator()) return;

        AABB box = living.getBoundingBox().inflate(REACH);
        VoxelShape boxShape = Shapes.create(box);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof TrellisBlock)) continue;

            ResourceLocation id = TrellisBlock.getPlantId(level, pos, state);
            TrellisPlant plant = TrellisPlant.get(level.registryAccess(), id);
            if (plant == null || plant.contactEffect().isEmpty()) continue;

            TrellisPlant.ContactEffect contact = plant.contactEffect().get();
            if (contact.matureOnly() && !plant.isMature(TrellisBlock.getAge(level, pos, state))) continue;

            VoxelShape shape = state.getShape(level, pos).move(pos.getX(), pos.getY(), pos.getZ());
            if (!Shapes.joinIsNotEmpty(shape, boxShape, BooleanOp.AND)) continue;

            if (apply(level, living, contact)) return;
        }
    }

    private static boolean apply(ServerLevel level, LivingEntity living, TrellisPlant.ContactEffect contact) {
        if (contact.immune().isPresent() && living.getType().is(contact.immune().get())) return false;
        if (living instanceof Player player && player.getAbilities().invulnerable) return false;
        if (level.getDifficulty() == Difficulty.PEACEFUL && contact.effect().value().getCategory() == MobEffectCategory.HARMFUL) return false;
        living.addEffect(new MobEffectInstance(contact.effect(), contact.duration(), contact.amplifier()));
        return true;
    }
}
