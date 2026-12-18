package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.TroughBlockEntity;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public enum TroughProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof TroughBlockEntity trough)) return;
        ItemStack food = trough.getItemHandler().getStackInSlot(0);
        if (!food.isEmpty()) {
            tooltip.add(IElementHelper.get().smallItem(food));
            tooltip.append(HHTextUtils.getTranslation("jade.trough.food", food.getHoverName(), food.getCount()));
            tooltip.add(HHTextUtils.getTranslation("jade.trough.breeding").withStyle(ChatFormatting.GRAY));
        } else if (!trough.getFluidTank().isEmpty()) {
            tooltip.add(HHTextUtils.getTranslation("jade.trough.growing").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(HHTextUtils.getTranslation("jade.trough.empty").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.TROUGH;
    }
}
