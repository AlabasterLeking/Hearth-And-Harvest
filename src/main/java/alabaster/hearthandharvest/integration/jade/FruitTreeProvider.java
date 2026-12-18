package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.tree.FruitLeavesBlock;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import alabaster.hearthandharvest.integration.SereneSeasonsCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum FruitTreeProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();
        if (state.getBlock() instanceof HangingFruitBlock fruit) {
            if (state.getValue(HangingFruitBlock.AGE) < HangingFruitBlock.MAX_AGE && fruit.isWaitingForSeason(accessor.getLevel(), state)) {
                tooltip.add(HHTextUtils.getTranslation("jade.fruit.waiting").withStyle(ChatFormatting.GRAY));
            }
        } else if (state.getBlock() instanceof FruitLeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) {
            String key = SereneSeasonsCompat.isSpring(accessor.getLevel()) ? "jade.fruit.blooming" : "jade.fruit.dormant";
            tooltip.add(HHTextUtils.getTranslation(key).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.FRUIT_TREE;
    }
}