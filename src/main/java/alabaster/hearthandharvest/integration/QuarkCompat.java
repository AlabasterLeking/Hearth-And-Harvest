package alabaster.hearthandharvest.integration;

import alabaster.hearthandharvest.common.event.FarmersHatEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import org.violetmoon.quark.api.event.SimpleHarvestEvent;

public class QuarkCompat {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSimpleHarvest(SimpleHarvestEvent event) {
        if (event.getAction() != SimpleHarvestEvent.ActionType.HARVEST) return;
        if (!(event.level instanceof ServerLevel level) || !(event.entity instanceof Player player)) return;
        BlockPos pos = event.getTargetPos();
        FarmersHatEvents.onHarvest(level, pos, level.getBlockState(pos), player);
    }
}
