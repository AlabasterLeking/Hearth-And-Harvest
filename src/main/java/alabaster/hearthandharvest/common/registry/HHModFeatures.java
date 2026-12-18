package alabaster.hearthandharvest.common.registry;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.worldgen.AppleOrchardFeature;
import alabaster.hearthandharvest.common.worldgen.HangingFruitDecorator;
import alabaster.hearthandharvest.common.worldgen.NestFeature;
import alabaster.hearthandharvest.common.worldgen.RoundFoliagePlacer;
import alabaster.hearthandharvest.common.worldgen.SaltCaveFeature;
import alabaster.hearthandharvest.common.worldgen.ThinBranchingTrunkPlacer;
import alabaster.hearthandharvest.common.worldgen.ThinLogBranchDecorator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class HHModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, HearthAndHarvest.MODID);

    public static final Supplier<Feature<NoneFeatureConfiguration>> SALT_CAVE =
            FEATURES.register("salt_cave", () -> new SaltCaveFeature(NoneFeatureConfiguration.CODEC));

    public static final Supplier<Feature<NoneFeatureConfiguration>> NEST =
            FEATURES.register("nest", () -> new NestFeature(NoneFeatureConfiguration.CODEC));

    public static final Supplier<Feature<NoneFeatureConfiguration>> APPLE_ORCHARD =
            FEATURES.register("apple_orchard", () -> new AppleOrchardFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS =
            DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, HearthAndHarvest.MODID);

    public static final Supplier<TreeDecoratorType<ThinLogBranchDecorator>> THIN_LOG_BRANCHES =
            TREE_DECORATORS.register("thin_log_branches", () -> new TreeDecoratorType<>(ThinLogBranchDecorator.CODEC));

    public static final Supplier<TreeDecoratorType<HangingFruitDecorator>> HANGING_FRUIT =
            TREE_DECORATORS.register("hanging_fruit", () -> new TreeDecoratorType<>(HangingFruitDecorator.CODEC));

    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS =
            DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, HearthAndHarvest.MODID);

    public static final Supplier<TrunkPlacerType<ThinBranchingTrunkPlacer>> THIN_BRANCHING_TRUNK =
            TRUNK_PLACERS.register("thin_branching_trunk", () -> new TrunkPlacerType<>(ThinBranchingTrunkPlacer.CODEC));

    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS =
            DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, HearthAndHarvest.MODID);

    public static final Supplier<FoliagePlacerType<RoundFoliagePlacer>> ROUND_FOLIAGE =
            FOLIAGE_PLACERS.register("round_foliage", () -> new FoliagePlacerType<>(RoundFoliagePlacer.CODEC));
}