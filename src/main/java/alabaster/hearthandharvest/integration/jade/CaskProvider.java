package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.CaskBlockEntity;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum CaskProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final String REMAINING = "CaskRemaining";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CaskBlockEntity cask)) return;
        tooltip.add(HHTextUtils.getTranslation(cask.isSealed() ? "jade.cask.sealed" : "jade.cask.unsealed").withStyle(ChatFormatting.GRAY));

        int remaining = accessor.getServerData().getInt(REMAINING);
        if (remaining > 0) {
            tooltip.add(HHTextUtils.getTranslation("jade.cask.aging", HHTextUtils.formatDuration(remaining)));
        } else {
            tooltip.add(HHTextUtils.getTranslation("jade.cask.idle").withStyle(ChatFormatting.GRAY));
        }

        int light = cask.getCurrentLightLevel();
        String speed = light <= 5 ? "2" : light <= 10 ? "1" : "0.5";
        tooltip.add(HHTextUtils.getTranslation("jade.cask.speed", speed).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof CaskBlockEntity cask) data.putInt(REMAINING, cask.getRemainingSeconds());
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.CASK;
    }
}
