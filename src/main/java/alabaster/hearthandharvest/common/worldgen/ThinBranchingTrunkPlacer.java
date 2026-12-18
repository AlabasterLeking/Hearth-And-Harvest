package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.common.block.tree.ThinLogBlock;
import alabaster.hearthandharvest.common.registry.HHModFeatures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class ThinBranchingTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<ThinBranchingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> trunkPlacerParts(instance)
            .and(IntProvider.codec(0, 4).fieldOf("limb_count").forGetter(placer -> placer.limbCount))
            .and(Codec.intRange(1, 16).fieldOf("limb_start").forGetter(placer -> placer.limbStart))
            .and(IntProvider.codec(0, 4).fieldOf("limb_rise").forGetter(placer -> placer.limbRise))
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("long_limb_chance").forGetter(placer -> placer.longLimbChance))
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("bend_chance").forGetter(placer -> placer.bendChance))
            .apply(instance, ThinBranchingTrunkPlacer::new));
    private static final int LIMB_TRIES = 3;
    private final IntProvider limbCount;
    private final int limbStart;
    private final IntProvider limbRise;
    private final float longLimbChance;
    private final float bendChance;

    public ThinBranchingTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider limbCount, int limbStart, IntProvider limbRise, float longLimbChance, float bendChance) {
        super(baseHeight, heightRandA, heightRandB);
        this.limbCount = limbCount;
        this.limbStart = limbStart;
        this.limbRise = limbRise;
        this.longLimbChance = longLimbChance;
        this.bendChance = bendChance;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return HHModFeatures.THIN_BRANCHING_TRUNK.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        placeDirt(level, blockSetter, random, pos.below(), config);
        Map<BlockPos, Direction.Axis> logs = new LinkedHashMap<>();
        List<FoliagePlacer.FoliageAttachment> foliage = new ArrayList<>();

        Direction bend = null;
        int bendHeight = -1;
        if (limbStart <= freeTreeHeight - 2 && random.nextFloat() < bendChance) {
            bend = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            bendHeight = Mth.nextInt(random, limbStart, Math.max(limbStart, freeTreeHeight - 3));
        }
        BlockPos column = pos;
        for (int y = 0; y < freeTreeHeight; y++) {
            logs.put(column.above(y), Direction.Axis.Y);
            if (y == bendHeight) {
                logs.put(column.above(y).relative(bend), bend.getAxis());
                column = column.relative(bend, 2);
                logs.put(column.above(y), Direction.Axis.Y);
            }
        }
        foliage.add(new FoliagePlacer.FoliageAttachment(column.above(freeTreeHeight), 0, false));

        List<BlockPos> bases = new ArrayList<>();
        for (Map.Entry<BlockPos, Direction.Axis> entry : logs.entrySet()) {
            int height = entry.getKey().getY() - pos.getY();
            if (entry.getValue() == Direction.Axis.Y && height >= limbStart && height <= freeTreeHeight - 2) bases.add(entry.getKey());
        }

        int count = limbCount.sample(random);
        int placed = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            if (placed >= count || bases.isEmpty()) break;
            if (direction == bend) continue;
            for (int attempt = 0; attempt < LIMB_TRIES; attempt++) {
                if (tryLimb(random, logs, foliage, bases.get(random.nextInt(bases.size())), direction)) {
                    placed++;
                    break;
                }
            }
        }

        for (Map.Entry<BlockPos, Direction.Axis> entry : logs.entrySet()) {
            BlockPos logPos = entry.getKey();
            Direction.Axis axis = entry.getValue();
            placeLog(level, blockSetter, random, logPos, config, state -> connect(state.setValue(ThinLogBlock.AXIS, axis), axis, logPos, logs));
        }
        return foliage;
    }

    private boolean tryLimb(RandomSource random, Map<BlockPos, Direction.Axis> logs, List<FoliagePlacer.FoliageAttachment> foliage, BlockPos base, Direction direction) {
        BlockPos first = base.relative(direction);
        Map<BlockPos, Direction.Axis> limb = new LinkedHashMap<>();
        limb.put(first, direction.getAxis());
        BlockPos tip = first;
        if (random.nextFloat() < longLimbChance) {
            BlockPos elbow = base.relative(direction, 2);
            int rise = limbRise.sample(random);
            for (int k = 0; k <= rise; k++) limb.put(elbow.above(k), Direction.Axis.Y);
            tip = elbow.above(rise);
        }
        if (!fits(logs, limb, base, first)) return false;
        logs.putAll(limb);
        foliage.add(new FoliagePlacer.FoliageAttachment(tip.above(2), 0, false));
        return true;
    }

    private static void placeDirt(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        if (!level.isStateAtPosition(pos, state -> state.is(BlockTags.DIRT))) setDirtAt(level, blockSetter, random, pos, config);
    }

    private static boolean fits(Map<BlockPos, Direction.Axis> logs, Map<BlockPos, Direction.Axis> limb, BlockPos base, BlockPos first) {
        for (BlockPos limbPos : limb.keySet()) {
            if (logs.containsKey(limbPos)) return false;
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = limbPos.relative(direction);
                if (logs.containsKey(neighbor) && !(limbPos.equals(first) && neighbor.equals(base))) return false;
            }
        }
        return true;
    }

    private static BlockState connect(BlockState state, Direction.Axis axis, BlockPos pos, Map<BlockPos, Direction.Axis> logs) {
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != axis && logs.get(pos.relative(direction)) == direction.getAxis()) {
                state = state.setValue(ThinLogBlock.connection(direction), true);
            }
        }
        return state;
    }
}