package alabaster.hearthandharvest.common.item;

import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class ScarecrowBlockItem extends BlockItem {

    public ScarecrowBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static boolean isHaunted(ItemStack stack) {
        return Boolean.TRUE.equals(stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(ScarecrowBlock.HAUNTED));
    }

    @Override
    public Component getName(ItemStack stack) {
        return isHaunted(stack) ? Component.translatable(getDescriptionId() + ".haunted") : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (isHaunted(stack)) tooltip.add(Component.translatable(getDescriptionId() + ".haunted.tooltip").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
