package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.item.WateringCanItem;
import alabaster.hearthandharvest.common.item.WateringCans;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WateringCanBlockEntity extends BlockEntity {
    private ItemStack can = ItemStack.EMPTY;

    public WateringCanBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.WATERING_CAN.get(), pos, state);
    }

    public ItemStack getCan() {
        return can.isEmpty() ? new ItemStack(WateringCans.itemFor(getBlockState().getBlock())) : can.copy();
    }

    public void setCan(ItemStack stack) {
        can = stack.copyWithCount(1);
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        Item item = WateringCans.itemFor(state.getBlock());
        if (!can.isEmpty() && !can.is(item)) can = can.transmuteCopy(item, 1);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WateringCanBlockEntity be) {
        if (level.getGameTime() % WateringCanItem.RAIN_FILL_INTERVAL != 0 || !level.isRainingAt(pos.above())) return;
        ItemStack stack = be.getCan();
        if (WateringCanItem.addWater(stack, 1)) be.setCan(stack);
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

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
