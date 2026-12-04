package alabaster.hearthandharvest.common.fluid;

import alabaster.hearthandharvest.common.item.VintageHelper;
import alabaster.hearthandharvest.common.item.WineBottleItem;
import alabaster.hearthandharvest.common.registry.HHDataMaps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class WineBottleFluidHandler implements IFluidHandlerItem {
    private final WineBottleItem bottle;
    private final Fluid containedFluid;
    private ItemStack container;

    public WineBottleFluidHandler(ItemStack stack, WineBottleItem bottle, Fluid containedFluid) {
        this.bottle = bottle;
        this.containedFluid = containedFluid;
        this.container = stack;
    }

    private int glasses() {
        return container.getCount() == 1 && container.getItem() == bottle ? bottle.getGlasses(container) : 0;
    }

    private FluidStack contents(int glasses) {
        FluidStack stack = new FluidStack(containedFluid, glasses * HHDataMaps.BOTTLE_VOLUME);
        return VintageHelper.withVintage(stack, VintageHelper.getVintage(container));
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        int glasses = glasses();
        return glasses > 0 ? contents(glasses) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return bottle.getMaxGlasses() * HHDataMaps.BOTTLE_VOLUME;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid().isSame(containedFluid) && VintageHelper.getVintage(stack) == VintageHelper.getVintage(container);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        int glasses = glasses();
        if (glasses <= 0 || !isFluidValid(0, resource)) return 0;
        int added = Math.min(bottle.getMaxGlasses() - glasses, resource.getAmount() / HHDataMaps.BOTTLE_VOLUME);
        if (added <= 0) return 0;
        if (action.execute()) container = bottle.withGlasses(container.copy(), glasses + added);
        return added * HHDataMaps.BOTTLE_VOLUME;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return isFluidValid(0, resource) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        int glasses = glasses();
        int taken = Math.min(glasses, maxDrain / HHDataMaps.BOTTLE_VOLUME);
        if (taken <= 0) return FluidStack.EMPTY;
        FluidStack drained = contents(taken);
        if (action.execute()) {
            int remaining = glasses - taken;
            container = remaining > 0 ? bottle.withGlasses(container.copy(), remaining) : new ItemStack(Items.GLASS_BOTTLE);
        }
        return drained;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }
}