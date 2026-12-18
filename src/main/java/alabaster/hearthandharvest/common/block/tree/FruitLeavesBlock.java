package alabaster.hearthandharvest.common.block.tree;

import alabaster.hearthandharvest.integration.SereneSeasonsCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class FruitLeavesBlock extends LeavesBlock {
    private static final int FRUIT_CHANCE = 20;
    private final Supplier<Block> fruit;
    @Nullable
    private final Supplier<Block> rareFruit;
    private final int rareChance;

    public FruitLeavesBlock(Supplier<Block> fruit, Properties properties) {
        this(fruit, null, 0, properties);
    }

    public FruitLeavesBlock(Supplier<Block> fruit, @Nullable Supplier<Block> rareFruit, int rareChance, Properties properties) {
        super(properties);
        this.fruit = fruit;
        this.rareFruit = rareFruit;
        this.rareChance = rareChance;
    }

    public Block pickFruit(RandomSource random) {
        if (rareFruit != null && random.nextInt(rareChance) == 0) return rareFruit.get();
        return fruit.get();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(PERSISTENT);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (decaying(state)) {
            super.randomTick(state, level, pos, random);
            return;
        }
        if (random.nextInt(FRUIT_CHANCE) != 0 || !SereneSeasonsCompat.isSpring(level)) return;
        BlockPos below = pos.below();
        if (level.isEmptyBlock(below)) level.setBlock(below, pickFruit(random).defaultBlockState(), Block.UPDATE_ALL);
    }
}