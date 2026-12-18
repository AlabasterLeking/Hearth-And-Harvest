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
        if (entity.isBaby() || entity.hasCustomName()) return false;
        if (Config.MANURE_POOP_FILTER.get() == Config.PoopFilter.WHITELIST) return entity.getType().is(HHModTags.CAN_POOP);
        return !entity.getType().is(HHModTags.DOES_NOT_POOP);
    }

    // Called when an animal is fed. Schedules a poop 30–60 seconds later.
    public static void schedulePoop(Animal animal) {
        if (animal.level().isClientSide) return;
        if (!Config.MANURE_FED_POOP_ENABLED.get()) return;
        if (!canPoop(animal)) return;
        if (animal.hasData(HHModAttachments.MANURE_POOP_AT.get()) || isOnCooldown(animal)) return;
        int delay = 600 + animal.getRandom().nextInt(601);
        animal.setData(HHModAttachments.MANURE_POOP_AT.get(), animal.level().getGameTime() + delay);
    }

    public static void onGrazed(Animal animal) {
        if (Config.MANURE_GRAZE_POOP.get()) schedulePoop(animal);
    }

    public static boolean isOnCooldown(LivingEntity entity) {
        if (!entity.hasData(HHModAttachments.MANURE_COOLDOWN_UNTIL.get())) return false;
        if (entity.level().getGameTime() < entity.getData(HHModAttachments.MANURE_COOLDOWN_UNTIL.get())) return true;
        entity.removeData(HHModAttachments.MANURE_COOLDOWN_UNTIL.get());
        return false;
    }

    public static void attractFlies(LivingEntity entity, int ticks) {
        entity.setData(HHModAttachments.MANURE_FLIES_UNTIL.get(), entity.level().getGameTime() + ticks);
    }

    public static void dropPoop(LivingEntity entity) {
        spawnManure(entity);
        int cooldown = Config.MANURE_POOP_COOLDOWN.get() * 20;
        if (cooldown > 0) entity.setData(HHModAttachments.MANURE_COOLDOWN_UNTIL.get(), entity.level().getGameTime() + cooldown);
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