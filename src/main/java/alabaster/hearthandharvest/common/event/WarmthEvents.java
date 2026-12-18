package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.effect.WarmthEffect;
import alabaster.hearthandharvest.common.registry.HHModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class WarmthEvents {

    private static final int FIRE_WARMTH_DURATION = 200;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.isSpectator() || player.tickCount % 20 != 0) return;
        if (!Config.WARMTH_FROM_FIRES.get()) return;
        MobEffectInstance current = player.getEffect(HHModEffects.WARMTH);
        if (current != null && (current.getAmplifier() > 0 || current.isInfiniteDuration() || current.getDuration() > FIRE_WARMTH_DURATION)) return;
        if (WarmthEffect.isNearWarmth(player)) {
            player.addEffect(new MobEffectInstance(HHModEffects.WARMTH, FIRE_WARMTH_DURATION, 0, true, true, true));
        }
    }
}
