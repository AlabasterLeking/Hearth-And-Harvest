package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.common.block.tree.PlacedFruitBlock;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppleOrchardFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SPACING = 6;
    private static final int ROWS = 2;
    private static final int MIN_TREES = 3;
    private static final int APPLE_ATTEMPTS = 20;

    public AppleOrchardFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Optional<Holder.Reference<ConfiguredFeature<?, ?>>> tree = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(HHConfiguredFeatures.APPLE_TREE);
        if (tree.isEmpty() || !isGround(level, surface(level, origin))) return false;

        int columns = 2 + random.nextInt(2);
        int halfWidth = (columns - 1) * SPACING / 2;
        int halfDepth = (ROWS - 1) * SPACING / 2;
        List<BlockPos> spots = new ArrayList<>();
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < ROWS; row++) {
                BlockPos spot = surface(level, origin.offset(column * SPACING - halfWidth + random.nextInt(3) - 1, 0, row * SPACING - halfDepth + random.nextInt(3) - 1));
                if (isGround(level, spot)) spots.add(spot);
            }
        }
        if (spots.size() < MIN_TREES) return false;
        if (spots.size() > MIN_TREES && random.nextInt(3) == 0) spots.remove(random.nextInt(spots.size()));
        for (BlockPos spot : spots) {
            tree.get().value().place(level, context.chunkGenerator(), random, spot);
        }

        for (int i = 0; i < APPLE_ATTEMPTS; i++) {
            BlockPos pos = origin.offset(random.nextInt(halfWidth * 2 + 7) - halfWidth - 3, 0, random.nextInt(halfDepth * 2 + 7) - halfDepth - 3);
            placeApples(level, random, surface(level, pos), random.nextInt(4) == 0 ? 2 : 1);
        }

        Direction side = random.nextBoolean() ? Direction.EAST : Direction.WEST;
        BlockPos crate = surface(level, origin.relative(side, halfWidth + 3).offset(0, 0, random.nextInt(5) - 2));
        if (!isGround(level, crate)) return true;
        BlockState crateState = HHModBlocks.APPLE_CRATE.get().defaultBlockState();
        level.setBlock(crate, crateState, Block.UPDATE_CLIENTS);
        if (random.nextBoolean()) {
            BlockPos second = surface(level, crate.relative(random.nextBoolean() ? Direction.NORTH : Direction.SOUTH));
            if (second.getY() == crate.getY() && isGround(level, second)) level.setBlock(second, crateState, Block.UPDATE_CLIENTS);
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(3) == 0) placeApples(level, random, surface(level, crate.relative(direction)), 2 + random.nextInt(3));
        }
        return true;
    }

    private static BlockPos surface(WorldGenLevel level, BlockPos pos) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
    }

    private static boolean isGround(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.canBeReplaced() && state.getFluidState().isEmpty() && level.getBlockState(pos.below()).is(BlockTags.DIRT);
    }

    private static void placeApples(WorldGenLevel level, RandomSource random, BlockPos pos, int count) {
        if (!isGround(level, pos)) return;
        BlockState apples = HHModBlocks.PLACED_APPLE.get().defaultBlockState()
                .setValue(PlacedFruitBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random))
                .setValue(PlacedFruitBlock.COUNT, Math.min(count, PlacedFruitBlock.MAX_COUNT));
        if (apples.canSurvive(level, pos)) level.setBlock(pos, apples, Block.UPDATE_CLIENTS);
    }
}