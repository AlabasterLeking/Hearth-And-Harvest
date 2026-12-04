package alabaster.hearthandharvest.common.fluid;

import alabaster.hearthandharvest.common.item.VintageHelper;
import alabaster.hearthandharvest.common.item.WineBottleItem;
import alabaster.hearthandharvest.common.registry.HHDataMaps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class EmptyBottleFluidHandler implements IFluidHandlerItem {
    private ItemStack container;

    public EmptyBottleFluidHandler(ItemStack stack) {
        this.container = stack;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return HHDataMaps.BOTTLE_VOLUME;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid().isSame(Fluids.WATER) || HHDataMaps.getBottleForFluid(stack.getFluid()) != null;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (container.getCount() != 1 || resource.isEmpty()) return 0;

        if (resource.getFluid().isSame(Fluids.WATER)) {
            if (resource.getAmount() < HHDataMaps.BOTTLE_VOLUME) return 0;
            if (action.execute()) container = HHFluidHandling.waterBottle();
            return HHDataMaps.BOTTLE_VOLUME;
        }

        Item bottle = HHDataMaps.getBottleForFluid(resource.getFluid());
        if (bottle == null) return 0;
        int glasses = bottle instanceof WineBottleItem wine
                ? Math.min(wine.getMaxGlasses(), resource.getAmount() / HHDataMaps.BOTTLE_VOLUME)
                : resource.getAmount() >= HHDataMaps.BOTTLE_VOLUME ? 1 : 0;
        if (glasses <= 0) return 0;

        if (action.execute()) {
            ItemStack filled = new ItemStack(bottle);
            if (bottle instanceof WineBottleItem wine) wine.withGlasses(filled, glasses);
            container = VintageHelper.withVintage(filled, VintageHelper.getVintage(resource));
        }
        return glasses * HHDataMaps.BOTTLE_VOLUME;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }
}