package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.SprinklerBlockEntity;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum SprinklerProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof SprinklerBlockEntity sprinkler)) return;
        int side = sprinkler.getRadius() * 2 + 1;
        tooltip.add(HHTextUtils.getTranslation("jade.sprinkler.range", side, side));
        String state;
        if (sprinkler.tank.isEmpty()) {
            state = "jade.sprinkler.empty";
        } else if (accessor.getLevel().hasNeighborSignal(accessor.getPosition())) {
            state = "jade.sprinkler.paused";
        } else if (sprinkler.isResting()) {
            state = "jade.sprinkler.resting";
        } else {
            state = "jade.sprinkler.running";
        }
        tooltip.add(HHTextUtils.getTranslation(state).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.SPRINKLER;
    }
}