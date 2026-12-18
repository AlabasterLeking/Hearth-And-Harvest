package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.common.block.tree.ThinLogBlock;
import alabaster.hearthandharvest.common.registry.HHModFeatures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ThinLogBranchDecorator extends TreeDecorator {
    public static final ThinLogBranchDecorator INSTANCE = new ThinLogBranchDecorator();
    public static final MapCodec<ThinLogBranchDecorator> CODEC = MapCodec.unit(INSTANCE);
    private static final int MAX_BRANCHES = 2;
    private static final int BRANCH_CHANCE = 3;

    @Override
    protected TreeDecoratorType<?> type() {
        return HHModFeatures.THIN_LOG_BRANCHES.get();
    }

    @Override
    public void place(Context context) {
        List<BlockPos> logs = new ArrayList<>(context.logs());
        logs.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()).reversed());
        RandomSource random = context.random();
        int branches = 0;
        for (BlockPos pos : logs) {
            BlockState log = stateAt(context, pos);
            if (log == null || !(log.getBlock() instanceof ThinLogBlock) || log.getValue(ThinLogBlock.AXIS) != Direction.Axis.Y) continue;
            for (Direction direction : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                if (branches >= MAX_BRANCHES || random.nextInt(BRANCH_CHANCE) != 0) continue;
                BlockPos branchPos = pos.relative(direction);
                BlockState leaves = stateAt(context, branchPos);
                if (leaves == null || !leaves.is(BlockTags.LEAVES)) continue;
                context.setBlock(branchPos, log.getBlock().defaultBlockState().setValue(ThinLogBlock.AXIS, direction.getAxis()).setValue(ThinLogBlock.NATURAL, log.getValue(ThinLogBlock.NATURAL)));
                log = log.setValue(ThinLogBlock.connection(direction), true);
                if (leaves.hasProperty(LeavesBlock.DISTANCE)) {
                    for (Direction side : Direction.values()) {
                        BlockPos cover = branchPos.relative(side);
                        if (side != direction.getOpposite() && context.isAir(cover)) {
                            context.setBlock(cover, leaves.setValue(LeavesBlock.DISTANCE, 1));
                        }
                    }
                }
                branches++;
            }
            context.setBlock(pos, ThinLogBlock.withBranches(log, direction -> context.level().isStateAtPosition(pos.relative(direction), state -> state.is(BlockTags.LEAVES))));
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