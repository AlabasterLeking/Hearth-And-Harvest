package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum ScarecrowProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!accessor.getBlockState().getValue(ScarecrowBlock.HAUNTED)) return;
        Component name = Component.translatable(accessor.getBlock().getDescriptionId() + ".haunted");
        tooltip.replace(JadeIds.CORE_OBJECT_NAME, IThemeHelper.get().title(name));
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.SCARECROW;
    }
}
