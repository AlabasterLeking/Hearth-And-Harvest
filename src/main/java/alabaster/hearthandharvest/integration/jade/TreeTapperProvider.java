package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.TreeTapperBlock;
import alabaster.hearthandharvest.common.block.entity.TreeTapperBlockEntity;
import alabaster.hearthandharvest.common.tag.HHModTags;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum TreeTapperProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof TreeTapperBlockEntity tapper)) return;
        BlockPos tree = accessor.getPosition().relative(accessor.getBlockState().getValue(TreeTapperBlock.FACING));
        String key;
        if (tapper.isFull()) {
            key = "jade.tree_tapper.full";
        } else if (!accessor.getLevel().getBlockState(tree).is(HHModTags.TAPPABLE)) {
            key = "jade.tree_tapper.no_tree";
        } else {
            key = "jade.tree_tapper.collecting";
        }
        tooltip.add(HHTextUtils.getTranslation(key).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.TREE_TAPPER;
    }
}
