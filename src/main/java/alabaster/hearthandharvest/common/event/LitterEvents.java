package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class LitterEvents {

    @SubscribeEvent
    public static void onBreed(BabyEntitySpawnEvent event) {
        Mob parent = event.getParentA();
        if (parent instanceof Pig && event.getParentB() instanceof Pig) {
            if (!Config.DISABLE_PIG_LITTERS.get()) spawnLitter(event, HHModTriggers.BIG_PIG_LITTER.get());
        } else if (parent instanceof Rabbit && event.getParentB() instanceof Rabbit) {
            if (!Config.DISABLE_RABBIT_LITTERS.get()) spawnLitter(event, HHModTriggers.BIG_RABBIT_LITTER.get());
        }
    }

    private static void spawnLitter(BabyEntitySpawnEvent event, HHSimpleTrigger bigLitter) {
        if (!(event.getParentA() instanceof AgeableMob parent) || !(event.getParentB() instanceof AgeableMob partner)) return;
        if (!(parent.level() instanceof ServerLevel level)) return;
        RandomSource random = parent.getRandom();
        int roll = random.nextInt(20);
        int extraCount = roll < 4 ? 0 : roll < 12 ? 1 : roll < 18 ? 2 : 3;
        if (extraCount == 0) return;
        if (extraCount == 3) HHSimpleTrigger.trigger(bigLitter, event.getCausedByPlayer());

        for (int i = 0; i < extraCount; i++) {
            AgeableMob baby = parent.getBreedOffspring(level, partner);
            if (baby == null) continue;
            baby.setPos(parent.getX(), parent.getY(), parent.getZ());
            baby.setBaby(true);
            if (baby instanceof Rabbit rabbit && event.getChild() instanceof Rabbit sibling) rabbit.setVariant(sibling.getVariant());
            level.addFreshEntity(baby);
        }
    }
}