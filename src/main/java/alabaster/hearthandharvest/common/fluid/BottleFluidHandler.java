package alabaster.hearthandharvest.common.fluid;

import alabaster.hearthandharvest.common.registry.HHDataMaps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class BottleFluidHandler implements IFluidHandlerItem {
    private final Item bottleItem;
    private final Fluid containedFluid;
    private ItemStack container;

    public BottleFluidHandler(ItemStack stack, Fluid containedFluid) {
        this.bottleItem = stack.getItem();
        this.containedFluid = containedFluid;
        this.container = stack;
    }

    private boolean hasContents() {
        return container.getCount() == 1
                && container.getItem() == bottleItem
                && (bottleItem != Items.POTION || HHFluidHandling.isWaterBottle(container));
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return hasContents() ? new FluidStack(containedFluid, HHDataMaps.BOTTLE_VOLUME) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return HHDataMaps.BOTTLE_VOLUME;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid().isSame(containedFluid);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return isFluidValid(0, resource) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (!hasContents() || maxDrain < HHDataMaps.BOTTLE_VOLUME) return FluidStack.EMPTY;
        if (action.execute()) container = new ItemStack(Items.GLASS_BOTTLE);
        return new FluidStack(containedFluid, HHDataMaps.BOTTLE_VOLUME);
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }
}