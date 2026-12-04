package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import alabaster.hearthandharvest.integration.TrellisPlantInfo;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum TrellisPlantProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Level level = accessor.getLevel();
        BlockPos pos = accessor.getPosition();
        BlockState state = accessor.getBlockState();
        ResourceLocation id = TrellisBlock.getPlantId(level, pos, state);
        if (id == null) {
            if (state.getValue(TrellisBlock.GROWTH_BLOCKED)) {
                tooltip.add(HHTextUtils.getTranslation("tooltip.trellis.growth_blocked").withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), id);
        tooltip.add(TrellisPlantInfo.name(id, plant));
        if (plant == null || plant.maxAge() <= 0) return;

        int age = TrellisBlock.getAge(level, pos, state);
        if (plant.isMature(age)) {
            tooltip.add(HHTextUtils.getTranslation("tooltip.trellis.mature").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(HHTextUtils.getTranslation("tooltip.trellis.growth", age * 100 / plant.maxAge() + "%"));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.TRELLIS_PLANT;
    }
}
