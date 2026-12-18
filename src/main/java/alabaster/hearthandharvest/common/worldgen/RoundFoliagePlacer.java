package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.common.registry.HHModFeatures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class RoundFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<RoundFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
            .and(Codec.intRange(0, 8).fieldOf("height").forGetter(placer -> placer.height))
            .apply(instance, RoundFoliagePlacer::new));
    private static final int TRIM_CHANCE = 3;
    private final int height;

    public RoundFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset);
        this.height = height;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return HHModFeatures.ROUND_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter blockSetter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        for (int y = offset; y >= offset - foliageHeight; y--) {
            int radius = foliageRadius + attachment.radiusOffset() - (y == offset || y == offset - foliageHeight ? 1 : 0);
            placeLeavesRow(level, blockSetter, random, config, attachment.pos(), Math.max(radius, 0), y, attachment.doubleTrunk());
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.height;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        int distance = localX * localX + localZ * localZ;
        if (distance > range * range + range) return true;
        return range > 0 && distance > (range - 1) * (range - 1) + range - 1 && random.nextInt(TRIM_CHANCE) == 0;
    }
}
