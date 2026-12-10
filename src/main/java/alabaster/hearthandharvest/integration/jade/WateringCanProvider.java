package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.WateringCanBlockEntity;
import alabaster.hearthandharvest.common.item.WateringCanItem;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public enum WateringCanProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof WateringCanBlockEntity wateringCan)) return;
        ItemStack can = wateringCan.getCan();
        int water = can.getOrDefault(HHModDataComponents.WATER_LEVEL, 0);
        tooltip.add(HHTextUtils.getTranslation("jade.watering_can.water", water, WateringCanItem.MAX_WATER).withStyle(ChatFormatting.AQUA));

        int fertilizer = can.getOrDefault(HHModDataComponents.BONEMEAL_LEVEL, 0);
        if (fertilizer > 0) {
            Item item = can.getOrDefault(HHModDataComponents.FERTILIZER_ITEM, Items.AIR);
            ItemStack shown = new ItemStack(item == Items.AIR ? Items.BONE_MEAL : item);
            tooltip.add(IElementHelper.get().smallItem(shown));
            tooltip.append(HHTextUtils.getTranslation("jade.watering_can.fertilizer", shown.getHoverName(), fertilizer, WateringCanItem.MAX_BONEMEAL).withStyle(ChatFormatting.GRAY));
        }

        if (water < WateringCanItem.MAX_WATER && accessor.getLevel().isRainingAt(accessor.getPosition().above())) {
            tooltip.add(HHTextUtils.getTranslation("jade.watering_can.raining").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.WATERING_CAN;
    }
}
