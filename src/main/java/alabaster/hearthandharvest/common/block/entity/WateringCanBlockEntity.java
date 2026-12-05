package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WateringCanBlockEntity extends BlockEntity {
    private ItemStack can = ItemStack.EMPTY;

    public WateringCanBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.WATERING_CAN.get(), pos, state);
    }

    public ItemStack getCan() {
        return can.isEmpty() ? new ItemStack(HHModItems.WATERING_CAN.get()) : can.copy();
    }

    public void setCan(ItemStack stack) {
        can = stack.copyWithCount(1);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!can.isEmpty()) tag.put("Can", can.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        can = ItemStack.parseOptional(registries, tag.getCompound("Can"));
    }
}
