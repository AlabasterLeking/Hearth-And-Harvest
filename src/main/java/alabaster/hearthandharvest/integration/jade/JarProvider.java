package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.JarBlockEntity;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

import java.util.ArrayList;
import java.util.List;

public enum JarProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public IElement getIcon(BlockAccessor accessor, IPluginConfig config, IElement currentIcon) {
        return IElementHelper.get().item(new ItemStack(HHModItems.JAR.get()));
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof JarBlockEntity jars)) return;
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            ItemStack stack = jars.getSlotStack(i);
            if (stack.isEmpty()) continue;
            ItemStack match = stacks.stream().filter(other -> ItemStack.isSameItemSameComponents(other, stack)).findFirst().orElse(null);
            if (match != null) {
                match.grow(1);
            } else {
                stacks.add(stack.copyWithCount(1));
            }
        }

        IElementHelper elements = IElementHelper.get();
        for (ItemStack stack : stacks) {
            tooltip.add(elements.smallItem(stack));
            Component name = stack.getHoverName();
            if (stack.getCount() > 1) {
                name = name.copy().append(HHTextUtils.getTranslation("tooltip.jar.count", stack.getCount()).withStyle(ChatFormatting.GRAY));
            }
            tooltip.append(name);
        }
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.JARS;
    }
}