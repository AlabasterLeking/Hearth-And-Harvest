package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.ArrayList;
import java.util.List;

public class HHPlacedFeatures {

    public static final List<ResourceKey<PlacedFeature>> ALL_2COLOR_PLACED_KEYS = new ArrayList<>();

    public static final ResourceKey<PlacedFeature> SALT_CAVE = registerKey("salt_cave");
    public static final ResourceKey<PlacedFeature> CINNAMON_TREE = registerKey("cinnamon_tree");
    public static final ResourceKey<PlacedFeature> APPLE_TREE = registerKey("apple_tree");
    public static final ResourceKey<PlacedFeature> FRUITING_CHERRY_TREE = registerKey("fruiting_cherry_tree");
    public static final ResourceKey<PlacedFeature> APPLE_ORCHARD = registerKey("apple_orchard");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(SALT_CAVE, new PlacedFeature(
                configuredFeatures.getOrThrow(HHConfiguredFeatures.SALT_CAVE),
                List.of(
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(-40),
                                VerticalAnchor.absolute(30)),
                        BiomeFilter.biome()
                )
        ));

        // Trees
        context.register(CINNAMON_TREE, new PlacedFeature(
                configuredFeatures.getOrThrow(HHConfiguredFeatures.CINNAMON_TREE),
                List.of(
                        PlacementUtils.countExtra(1, 0.5F, 1),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(HHModBlocks.CINNAMON_SAPLING.get())
                )
        ));

        context.register(APPLE_TREE, new PlacedFeature(
                configuredFeatures.getOrThrow(HHConfiguredFeatures.APPLE_TREE),
                List.of(
                        PlacementUtils.countExtra(0, 0.1F, 1),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(HHModBlocks.APPLE_SAPLING.get())
                )
        ));

        context.register(FRUITING_CHERRY_TREE, new PlacedFeature(
                configuredFeatures.getOrThrow(HHConfiguredFeatures.FRUITING_CHERRY_TREE),
                List.of(
                        PlacementUtils.countExtra(0, 0.25F, 1),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(HHModBlocks.FRUITING_CHERRY_SAPLING.get())
                )
        ));

        context.register(APPLE_ORCHARD, new PlacedFeature(
                configuredFeatures.getOrThrow(HHConfiguredFeatures.APPLE_ORCHARD),
                List.of(
                        RarityFilter.onAverageOnceEvery(160),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()
                )
        ));

        // Mum combinations
        for (var configKey : HHConfiguredFeatures.ALL_2COLOR_KEYS) {
            String name = configKey.location().getPath() + "_placed";
            ResourceKey<PlacedFeature> placedKey = registerKey(name);
            ALL_2COLOR_PLACED_KEYS.add(placedKey);

            Holder<ConfiguredFeature<?, ?>> featureHolder = configuredFeatures.getOrThrow(configKey);

            context.register(placedKey, new PlacedFeature(featureHolder, List.of(
                    RarityFilter.onAverageOnceEvery(120),
                    InSquarePlacement.spread(),
                    HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING),
                    BiomeFilter.biome()
            )));
        }
    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, name));
    }
}