package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.Config;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;

public class PigLitters {

    @SubscribeEvent
    public void onPigBreed(BabyEntitySpawnEvent event) {
        if (!(event.getParentA() instanceof Pig) || !(event.getParentB() instanceof Pig)) return;
        if (Config.DISABLE_PIG_LITTERS.get()) return;
        Level world = event.getParentA().level();
        RandomSource random = event.getParentA().getRandom();
        int roll = random.nextInt(20);
        int extraCount = roll < 8 ? 0 : roll < 15 ? 1 : roll < 19 ? 2 : 3;
        if (extraCount == 0) return;
        if (extraCount == 3) HHSimpleTrigger.trigger(HHModTriggers.BIG_PIG_LITTER.get(), event.getCausedByPlayer());

        for (int i = 0; i < extraCount; i++) {
            Pig babyPig = EntityType.PIG.create(world);
            if (babyPig != null) {
                babyPig.setPos(event.getParentA().getX(), event.getParentA().getY(), event.getParentA().getZ());
                babyPig.setBaby(true);
                world.addFreshEntity(babyPig);
            }
        }
    }
}