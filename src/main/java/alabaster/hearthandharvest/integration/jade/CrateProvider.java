package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.CrateBlock;
import alabaster.hearthandharvest.common.block.entity.CrateBlockEntity;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.properties.SlabType;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum CrateProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CrateBlockEntity crate)) return;
        Item item = accessor.getBlock().asItem();

        Component name = halfName(item, crate, 0);
        if (accessor.getBlockState().getValue(CrateBlock.TYPE) == SlabType.DOUBLE) {
            Component top = halfName(item, crate, CrateBlockEntity.SLOTS_PER_HALF);
            if (!top.getString().equals(name.getString())) name = HHTextUtils.getTranslation("jade.crate.double", top, name);
        }
        tooltip.replace(JadeIds.CORE_OBJECT_NAME, IThemeHelper.get().title(name));
    }

    private static Component halfName(Item item, CrateBlockEntity crate, int offset) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(crate.getItems().subList(offset, offset + CrateBlockEntity.SLOTS_PER_HALF)));
        return stack.getHoverName();
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.CRATE;
    }
}
