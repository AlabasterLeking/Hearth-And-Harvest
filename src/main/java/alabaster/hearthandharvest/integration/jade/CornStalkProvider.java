package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.CornStalkBlock;
import alabaster.hearthandharvest.common.block.CornStalkBlock.CornSection;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum CornStalkProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final int MAX_AGE = 5;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Level level = accessor.getLevel();
        CornSection looking = accessor.getBlockState().getValue(CornStalkBlock.SECTION);
        BlockPos bottom = accessor.getPosition().below(looking.ordinal());
        CornSection[] sections = CornSection.values();
        for (int i = sections.length - 1; i >= 0; i--) {
            BlockState state = level.getBlockState(bottom.above(i));
            if (!(state.getBlock() instanceof CornStalkBlock) || state.getValue(CornStalkBlock.SECTION) != sections[i]) continue;
            Component status = status(state.getValue(CornStalkBlock.AGE));
            Component line = HHTextUtils.getTranslation("tooltip.corn_stalk." + sections[i].getSerializedName(), status)
                    .withStyle(sections[i] == looking ? ChatFormatting.WHITE : ChatFormatting.GRAY);
            tooltip.add(line);
        }
    }

    private static Component status(int age) {
        if (age >= MAX_AGE) return HHTextUtils.getTranslation("tooltip.corn_stalk.mature").withStyle(ChatFormatting.GREEN);
        if (age == MAX_AGE - 1) return HHTextUtils.getTranslation("tooltip.corn_stalk.harvestable").withStyle(ChatFormatting.YELLOW);
        return Component.literal(age * 100 / MAX_AGE + "%");
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.CORN_STALK;
    }
}