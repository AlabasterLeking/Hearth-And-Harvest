package alabaster.hearthandharvest.common.entity.manure;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.registry.HHModSounds;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;

public final class ManureDropHelper {

    private ManureDropHelper() {}

    public static boolean canPoop(LivingEntity entity) {
        return !entity.isBaby()
                && !entity.hasCustomName()
                && !entity.getType().is(HHModTags.DOES_NOT_POOP);
    }

    // Called when an animal is fed. Schedules a poop 30–60 seconds later.
    public static void schedulePoop(Animal animal) {
        if (animal.level().isClientSide) return;
        if (!Config.MANURE_FED_POOP_ENABLED.get()) return;
        if (!canPoop(animal)) return;
        if (animal.getData(HHModAttachments.MANURE_POOP_TIMER.get()) > 0 || isOnCooldown(animal)) return;
        int delay = 600 + animal.getRandom().nextInt(601);
        animal.setData(HHModAttachments.MANURE_POOP_TIMER.get(), delay);
    }

    public static void onGrazed(Animal animal) {
        if (Config.MANURE_GRAZE_POOP.get()) schedulePoop(animal);
    }

    public static boolean isOnCooldown(LivingEntity entity) {
        return entity.getData(HHModAttachments.MANURE_POOP_COOLDOWN.get()) > 0;
    }

    public static void dropPoop(LivingEntity entity) {
        spawnManure(entity);
        entity.setData(HHModAttachments.MANURE_POOP_COOLDOWN.get(), Config.MANURE_POOP_COOLDOWN.get() * 20);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                HHModSounds.FART.get(), SoundSource.NEUTRAL,
                0.5f, 0.5f + entity.getRandom().nextFloat() * 1.5f);
    }

    public static void spawnManure(LivingEntity entity) {
        if (Config.MANURE_DROP_AS_PILES.get()) {
            ManurePile.spawn(entity);
        } else {
            entity.spawnAtLocation(HHModItems.MANURE.get());
        }
    }
}