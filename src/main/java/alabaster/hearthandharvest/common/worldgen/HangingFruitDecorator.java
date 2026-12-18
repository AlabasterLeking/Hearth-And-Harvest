package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.common.block.tree.FruitLeavesBlock;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.registry.HHModFeatures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jetbrains.annotations.Nullable;

public class HangingFruitDecorator extends TreeDecorator {
    public static final HangingFruitDecorator INSTANCE = new HangingFruitDecorator();
    public static final MapCodec<HangingFruitDecorator> CODEC = MapCodec.unit(INSTANCE);
    private static final int FRUIT_CHANCE = 4;

    @Override
    protected TreeDecoratorType<?> type() {
        return HHModFeatures.HANGING_FRUIT.get();
    }

    @Override
    public void place(Context context) {
        RandomSource random = context.random();
        for (BlockPos pos : context.leaves()) {
            BlockPos below = pos.below();
            if (random.nextInt(FRUIT_CHANCE) != 0 || !context.isAir(below)) continue;
            BlockState leaves = stateAt(context, pos);
            if (leaves == null || !(leaves.getBlock() instanceof FruitLeavesBlock fruitLeaves)) continue;
            context.setBlock(below, fruitLeaves.pickFruit(random).defaultBlockState().setValue(HangingFruitBlock.AGE, random.nextInt(HangingFruitBlock.MAX_AGE + 1)));
        }
    }

    private static @Nullable BlockState stateAt(Context context, BlockPos pos) {
        BlockState[] found = new BlockState[1];
        context.level().isStateAtPosition(pos, state -> {
            found[0] = state;
            return true;
        });
        return found[0];
    }
}
