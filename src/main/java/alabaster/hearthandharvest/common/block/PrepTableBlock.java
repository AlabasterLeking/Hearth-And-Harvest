package alabaster.hearthandharvest.common.block;

import alabaster.hearthandharvest.common.block.entity.container.PrepTableMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PrepTableBlock extends CraftingTableBlock {
    public static final MapCodec<PrepTableBlock> CODEC = simpleCodec(PrepTableBlock::new);
    private static final Component CONTAINER_TITLE = Component.translatable("container.hearthandharvest.prep_table");

    public PrepTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<PrepTableBlock> codec() {
        return CODEC;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) -> new PrepTableMenu(id, inventory, ContainerLevelAccess.create(level, pos)), CONTAINER_TITLE);
    }
}
