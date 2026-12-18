package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.entity.KegBlockEntity;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum KegProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final String REMAINING = "KegRemaining";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof KegBlockEntity keg)) return;
        KegBlockEntity controller = keg.controller();
        if (controller == null) return;

        int remaining = accessor.getServerData().getInt(REMAINING);
        if (controller.isFermenting() && remaining > 0) {
            tooltip.add(HHTextUtils.getTranslation("jade.keg.fermenting", HHTextUtils.formatDuration(remaining)));
        } else {
            tooltip.add(HHTextUtils.getTranslation("jade.keg.idle").withStyle(ChatFormatting.GRAY));
        }

        FluidTank output = controller.getOutputTank();
        if (output.isEmpty()) {
            tooltip.add(HHTextUtils.getTranslation("jade.keg.output_empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(HHTextUtils.getTranslation("jade.keg.output", output.getFluid().getHoverName(), output.getFluidAmount(), output.getCapacity()).withStyle(ChatFormatting.GRAY));
        }

        Component mode = Component.translatable("container.hearthandharvest.keg." + KegBlockEntity.MODE_NAMES[controller.getMode()]);
        tooltip.add(HHTextUtils.getTranslation("jade.keg.mode", mode).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof KegBlockEntity keg)) return;
        KegBlockEntity controller = keg.controller();
        if (controller != null) data.putInt(REMAINING, controller.getRemainingSeconds());
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.KEG;
    }
}
