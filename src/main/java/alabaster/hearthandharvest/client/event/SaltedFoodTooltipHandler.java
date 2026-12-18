package alabaster.hearthandharvest.client.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, value = Dist.CLIENT)
public class SaltedFoodTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().has(HHModDataComponents.SALTED.get())) {
            event.getToolTip().add(1,
                    Component.translatable("tooltip.hearthandharvest.salted")
                            .withStyle(ChatFormatting.GRAY));
        }
    }
}