package alabaster.hearthandharvest.common.fluid;

import alabaster.hearthandharvest.common.item.WateringCanItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class WateringCanFluidHandler implements IFluidHandlerItem {
    private final ItemStack can;

    public WateringCanFluidHandler(ItemStack can) {
        this.can = can;
    }

    @Override
    public ItemStack getContainer() {
        return can;
    }

    private int getWater() {
        return WateringCanItem.getWater(getContainer());
    }

    protected void setWater(int water) {
        WateringCanItem.setWater(can, water);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        int water = getWater();
        return water <= 0 ? FluidStack.EMPTY : new FluidStack(Fluids.WATER, water);
    }

    @Override
    public int getTankCapacity(int tank) {
        return WateringCanItem.MAX_WATER;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.is(Fluids.WATER);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(0, resource)) return 0;
        int water = getWater();
        int filled = Math.min(WateringCanItem.MAX_WATER - water, resource.getAmount());
        if (filled > 0 && action.execute()) setWater(water + filled);
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return isFluidValid(0, resource) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        int water = getWater();
        int drained = Math.min(water, maxDrain);
        if (drained <= 0) return FluidStack.EMPTY;
        if (action.execute()) setWater(water - drained);
        return new FluidStack(Fluids.WATER, drained);
    }
}
