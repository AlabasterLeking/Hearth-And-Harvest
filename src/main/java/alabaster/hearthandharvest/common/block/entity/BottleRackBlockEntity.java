package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BottleRackBlockEntity extends DisplaySlotsBlockEntity {

    public BottleRackBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.BOTTLE_RACK.get(), pos, state, 9);
    }
}
