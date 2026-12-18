package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.common.block.MultiblockPart;
import alabaster.hearthandharvest.common.block.entity.StompingBasinBlockEntity;
import alabaster.hearthandharvest.common.crafting.StompingBasinRecipe;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum StompingBasinProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final String RESULT = "StompResult";
    private static final String FITS = "StompFits";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(RESULT)) return;
        String json = data.getString(RESULT);
        if (json.isEmpty()) {
            tooltip.add(HHTextUtils.getTranslation("jade.stomping_basin.no_recipe").withStyle(ChatFormatting.GRAY));
            return;
        }
        Component result = Component.Serializer.fromJson(json, accessor.getLevel().registryAccess());
        if (result == null) return;
        String key = data.getBoolean(FITS) ? "jade.stomping_basin.ready" : "jade.stomping_basin.full";
        tooltip.add(HHTextUtils.getTranslation(key, result).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof StompingBasinBlockEntity basin)) return;
        StompingBasinBlockEntity controller = basin.getMultiblockRole() == MultiblockPart.MEMBER ? basin.getControllerBE() : basin;
        if (controller == null) return;

        StompingBasinRecipe recipe = controller.findRecipe();
        if (recipe == null) {
            if (hasItems(controller.getItemHandler())) data.putString(RESULT, "");
            return;
        }

        FluidStack fluid = recipe.getResultFluid();
        Component name = fluid.isEmpty() ? recipe.getResultItem().getHoverName() : fluid.getHoverName();
        data.putString(RESULT, Component.Serializer.toJson(name, accessor.getLevel().registryAccess()));
        data.putBoolean(FITS, controller.canFitResult(recipe));
    }

    private static boolean hasItems(ItemStackHandler handler) {
        for (int i = 0; i < handler.getSlots(); i++) {
            if (!handler.getStackInSlot(i).isEmpty()) return true;
        }
        return false;
    }

    @Override
    public ResourceLocation getUid() {
        return JadePlugin.STOMPING_BASIN;
    }
}
