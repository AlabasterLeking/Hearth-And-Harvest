package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.entity.manure.ManureDropHelper;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import alabaster.hearthandharvest.common.registry.HHModParticleTypes;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class ManureEvents {

    // Player hand-feeds an animal. Fires before the interaction resolves, so we use
    // isFood() + !isInLove() as a proxy for "this will set love mode". Stays Animal-only:
    // love mode / isFood() don't exist for arbitrary mobs, so this can't generalize to CAN_POOP.
    @SubscribeEvent
    public static void onPlayerFeedAnimal(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getTarget() instanceof Animal animal)) return;
        Player player = event.getEntity();
        ItemStack item = player.getItemInHand(event.getHand());
        if (!animal.isInLove() && animal.isFood(item)) {
            ManureDropHelper.schedulePoop(animal);
        }
    }

    // Fed-poop timer, cooldown and random chance, plus fly particles for anything hit by manure.
    // Fires every tick per entity, so everything here only reads attachments the entity already has.
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity self) || self.level().isClientSide) return;
        long now = self.level().getGameTime();
        tickFlies(self, now);

        if (!(self instanceof Animal) && !self.getType().is(HHModTags.CAN_POOP)) return;
        if (self.hasData(HHModAttachments.MANURE_POOP_AT.get())) {
            long dropAt = self.getData(HHModAttachments.MANURE_POOP_AT.get());
            if (now < dropAt) return;
            self.removeData(HHModAttachments.MANURE_POOP_AT.get());
            if (dropAt > 0 && Config.MANURE_FED_POOP_ENABLED.get() && ManureDropHelper.canPoop(self)) ManureDropHelper.dropPoop(self);
            return;
        }

        if (self.tickCount % 20 != 0 || ManureDropHelper.isOnCooldown(self)) return;
        if (Config.MANURE_RANDOM_POOP_ENABLED.get()
                && ManureDropHelper.canPoop(self)
                && self.getRandom().nextInt(Config.MANURE_RANDOM_POOP_CHANCE.get()) == 0) {
            ManureDropHelper.dropPoop(self);
        }
    }

    private static void tickFlies(LivingEntity living, long now) {
        if (!living.hasData(HHModAttachments.MANURE_FLIES_UNTIL.get())) return;
        long until = living.getData(HHModAttachments.MANURE_FLIES_UNTIL.get());
        if (now >= until) {
            living.removeData(HHModAttachments.MANURE_FLIES_UNTIL.get());
            return;
        }
        if ((until - now) % 4 != 0 || !(living.level() instanceof ServerLevel serverLevel)) return;
        serverLevel.sendParticles(HHModParticleTypes.FLIES.get(),
                living.getX(),
                living.getY() + living.getBbHeight() * 0.5,
                living.getZ(),
                2,
                living.getBbWidth() * 0.5,
                living.getBbHeight() * 0.4,
                living.getBbWidth() * 0.5,
                0.02);
    }
}