package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.block.CrateBlock;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CrateBlockEntity extends DisplaySlotsBlockEntity {

    public static final int SLOTS_PER_HALF = 9;
    public static final int TOTAL_SLOTS = SLOTS_PER_HALF * 2;

    public CrateBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.CRATE.get(), pos, state, TOTAL_SLOTS);
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? extractHandler : insertHandler;
    }

    private int activeSlots() {
        BlockState state = getBlockState();
        if (state.hasProperty(CrateBlock.TYPE)
                && state.getValue(CrateBlock.TYPE) == SlabType.DOUBLE) {
            return TOTAL_SLOTS;
        }
        return SLOTS_PER_HALF;
    }

    private final IItemHandler insertHandler = new IItemHandler() {
        @Override public int getSlots() { return activeSlots(); }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < getSlots() ? items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= getSlots() || !isItemValid(slot, stack)) return stack;
            if (!items.get(slot).isEmpty()) return stack;

            if (!simulate) {
                items.set(slot, stack.copyWithCount(1));
                setChanged();
            }
            if (stack.getCount() == 1) return ItemStack.EMPTY;
            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override public int getSlotLimit(int slot) { return 1; }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(HHModTags.BOTTLES) || stack.is(HHModTags.CRATEABLE_ITEMS);
        }
    };

    private final IItemHandler extractHandler = new IItemHandler() {
        @Override public int getSlots() { return SLOTS_PER_HALF; }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < SLOTS_PER_HALF ? items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= SLOTS_PER_HALF) return ItemStack.EMPTY;
            ItemStack current = items.get(slot);
            if (current.isEmpty()) return ItemStack.EMPTY;

            int taken = Math.min(amount, current.getCount());
            ItemStack result = current.copyWithCount(taken);
            if (!simulate) {
                items.set(slot, current.getCount() > taken
                        ? current.copyWithCount(current.getCount() - taken)
                        : ItemStack.EMPTY);
                setChanged();
            }
            return result;
        }

        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack s) { return false; }
    };

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return index < activeSlots()
                && items.get(index).isEmpty()
                && (stack.is(HHModTags.BOTTLES) || stack.is(HHModTags.CRATEABLE_ITEMS));
    }

    @Override public int getContainerSize() {
        return activeSlots();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        syncToClient();
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        ItemContainerContents contents = input.get(DataComponents.CONTAINER);
        if (contents == null) return;
        NonNullList<ItemStack> half = NonNullList.withSize(SLOTS_PER_HALF, ItemStack.EMPTY);
        contents.copyInto(half);
        for (int i = 0; i < SLOTS_PER_HALF; i++) items.set(i, half.get(i));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        List<ItemStack> half = items.subList(0, SLOTS_PER_HALF);
        if (half.stream().anyMatch(stack -> !stack.isEmpty())) components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(half));
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Items");
    }
}