package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.tree.ThinLogBlock;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;

import java.util.ArrayList;
import java.util.List;

public class HHConfiguredFeatures {

    public static final List<ResourceKey<ConfiguredFeature<?, ?>>> ALL_2COLOR_KEYS = new ArrayList<>();

    public static final ResourceKey<ConfiguredFeature<?, ?>> SALT_CAVE = registerKey("salt_cave");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CINNAMON_TREE = registerKey("cinnamon_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> APPLE_TREE = registerKey("apple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FRUITING_CHERRY_TREE = registerKey("fruiting_cherry_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> APPLE_ORCHARD = registerKey("apple_orchard");

    private static final String[] COLOR_NAMES = {
            "yellow", "orange", "red", "blue",
            "light_blue", "purple", "pink", "white"
    };

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {

        // Salt cave pocket feature
        context.register(SALT_CAVE, new ConfiguredFeature<>(
                HHModFeatures.SALT_CAVE.get(), NoneFeatureConfiguration.INSTANCE));

        // Trees
        context.register(CINNAMON_TREE, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(HHModBlocks.CINNAMON_LOG.get().defaultBlockState().setValue(ThinLogBlock.NATURAL, true)),
                new ThinBranchingTrunkPlacer(5, 1, 0, UniformInt.of(2, 3), 2, UniformInt.of(1, 2), 0.4F, 0.2F),
                BlockStateProvider.simple(HHModBlocks.CINNAMON_LEAVES.get()),
                new RoundFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().decorators(List.of(ThinLogBranchDecorator.INSTANCE)).build()));

        context.register(APPLE_TREE, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(HHModBlocks.APPLE_LOG.get().defaultBlockState().setValue(ThinLogBlock.NATURAL, true)),
                new ThinBranchingTrunkPlacer(4, 1, 0, UniformInt.of(2, 3), 2, UniformInt.of(0, 1), 0.4F, 0.3F),
                fruitLeaves(Blocks.OAK_LEAVES, HHModBlocks.APPLE_LEAVES.get()),
                new RoundFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().decorators(List.of(ThinLogBranchDecorator.INSTANCE, HangingFruitDecorator.INSTANCE)).build()));

        context.register(FRUITING_CHERRY_TREE, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(HHModBlocks.FRUITING_CHERRY_LOG.get().defaultBlockState().setValue(ThinLogBlock.NATURAL, true)),
                new ThinBranchingTrunkPlacer(4, 1, 0, UniformInt.of(2, 3), 2, UniformInt.of(0, 1), 0.7F, 0.4F),
                fruitLeaves(Blocks.CHERRY_LEAVES, HHModBlocks.FRUITING_CHERRY_LEAVES.get()),
                new RoundFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().decorators(List.of(ThinLogBranchDecorator.INSTANCE, HangingFruitDecorator.INSTANCE)).build()));

        context.register(APPLE_ORCHARD, new ConfiguredFeature<>(
                HHModFeatures.APPLE_ORCHARD.get(), NoneFeatureConfiguration.INSTANCE));

        // Mum flower 2-color combinations
        List<BlockState> COLORS = List.of(
                HHModBlocks.YELLOW_MUM.get().defaultBlockState(),
                HHModBlocks.ORANGE_MUM.get().defaultBlockState(),
                HHModBlocks.RED_MUM.get().defaultBlockState(),
                HHModBlocks.BLUE_MUM.get().defaultBlockState(),
                HHModBlocks.LIGHT_BLUE_MUM.get().defaultBlockState(),
                HHModBlocks.PURPLE_MUM.get().defaultBlockState(),
                HHModBlocks.PINK_MUM.get().defaultBlockState(),
                HHModBlocks.WHITE_MUM.get().defaultBlockState()
        );

        for (int i = 0; i < COLORS.size(); i++) {
            for (int j = i + 1; j < COLORS.size(); j++) {
                BlockState color1 = COLORS.get(i);
                BlockState color2 = COLORS.get(j);

                String name = COLOR_NAMES[i] + "_" + COLOR_NAMES[j] + "_mums";
                ResourceKey<ConfiguredFeature<?, ?>> key = registerKey(name);
                ALL_2COLOR_KEYS.add(key);

                SimpleWeightedRandomList.Builder<BlockState> builder = SimpleWeightedRandomList.builder();
                builder.add(color1, 1);
                builder.add(color2, 1);
                WeightedStateProvider weightedProvider = new WeightedStateProvider(builder);

                RandomPatchConfiguration config = new RandomPatchConfiguration(
                        50, 4, 3,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(weightedProvider))
                );

                context.register(key, new ConfiguredFeature<>(Feature.FLOWER, config));
            }
        }
    }

    private static BlockStateProvider fruitLeaves(Block leaves, Block fruitLeaves) {
        return new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(leaves.defaultBlockState(), 2)
                .add(fruitLeaves.defaultBlockState(), 1));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, name));
    }
}