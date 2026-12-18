package alabaster.hearthandharvest.data;

import alabaster.hearthandharvest.common.registry.HHDataMaps;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModFluids;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.data.DataMapProvider;
import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.resources.ResourceLocation;
import alabaster.hearthandharvest.common.data.VintageStyle;
import alabaster.hearthandharvest.integration.HHCompat;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.Oxidizable;
import net.neoforged.neoforge.registries.datamaps.builtin.Waxable;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.concurrent.CompletableFuture;

public class DataMaps extends DataMapProvider
{
    protected DataMaps(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {

        // Watering can weathering
        builder(NeoForgeDataMaps.OXIDIZABLES)
                .add(HHModBlocks.WATERING_CAN.get().builtInRegistryHolder(), new Oxidizable(HHModBlocks.EXPOSED_WATERING_CAN.get()), false)
                .add(HHModBlocks.EXPOSED_WATERING_CAN.get().builtInRegistryHolder(), new Oxidizable(HHModBlocks.WEATHERED_WATERING_CAN.get()), false)
                .add(HHModBlocks.WEATHERED_WATERING_CAN.get().builtInRegistryHolder(), new Oxidizable(HHModBlocks.OXIDIZED_WATERING_CAN.get()), false);

        builder(NeoForgeDataMaps.WAXABLES)
                .add(HHModBlocks.WATERING_CAN.get().builtInRegistryHolder(), new Waxable(HHModBlocks.WAXED_WATERING_CAN.get()), false)
                .add(HHModBlocks.EXPOSED_WATERING_CAN.get().builtInRegistryHolder(), new Waxable(HHModBlocks.WAXED_EXPOSED_WATERING_CAN.get()), false)
                .add(HHModBlocks.WEATHERED_WATERING_CAN.get().builtInRegistryHolder(), new Waxable(HHModBlocks.WAXED_WEATHERED_WATERING_CAN.get()), false)
                .add(HHModBlocks.OXIDIZED_WATERING_CAN.get().builtInRegistryHolder(), new Waxable(HHModBlocks.WAXED_OXIDIZED_WATERING_CAN.get()), false);

        // Composter
        builder(NeoForgeDataMaps.COMPOSTABLES)
                // 30% chance
                .add(HHModItems.CORN_HUSK.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.HAY_RUG.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.COTTON_SEEDS.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.SUNFLOWER_SEEDS.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.BLUEBERRIES.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.RASPBERRY.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.CORN.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.CORN_KERNELS.get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.CINNAMON_LEAVES.get().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.CINNAMON_SAPLING.get().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.APPLE_LEAVES.get().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.APPLE_SAPLING.get().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.FRUITING_CHERRY_LEAVES.get().builtInRegistryHolder(), new Compostable(0.3F), false)
                .add(HHModItems.FRUITING_CHERRY_SAPLING.get().builtInRegistryHolder(), new Compostable(0.3F), false)

                // 50% chance
                .add(HHModItems.CORN_HUSK_BUNDLE.get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false)
                .add(HHModItems.COTTON_BALE.get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false)
                .add(HHModItems.STICK_BRUSH.get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false)
                .add(HHModItems.SUGAR_CANE_BUNDLE.get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false)

                // 65% chance
                .add(HHModItems.YELLOW_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.ORANGE_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.RED_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.BLUE_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.LIGHT_BLUE_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.PURPLE_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.PINK_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WHITE_MUM.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WILD_COTTON.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WILD_PEANUTS.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WILD_GREEN_GRAPES.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WILD_RED_GRAPES.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.WILD_HOPS.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.GREEN_GRAPES.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.RED_GRAPES.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.HOPS.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.COTTON.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.PEANUT.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)
                .add(HHModItems.CHERRY.get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false)

                // 85% chance
                .add(HHModItems.BLUEBERRY_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.RASPBERRY_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.GRAPE_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.PEANUT_BUTTER_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.CHICKEN_POT_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.CARROT_CAKE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.CHERRY_PIE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.CHOCOLATE_CAKE_SLICE.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)
                .add(HHModItems.CINNAMON_ROLL.get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false)

                // 100% chance
                .add(HHModItems.BLUEBERRY_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.RASPBERRY_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.GRAPE_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.PEANUT_BUTTER_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.CHICKEN_POT_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.CARROT_CAKE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.CHERRY_PIE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
                .add(HHModItems.CHOCOLATE_CAKE.get().asItem().builtInRegistryHolder(), new Compostable(1.0F), false)
        ;

        // Furnace Fuels
        builder(NeoForgeDataMaps.FURNACE_FUELS)
                // Half-Cabinets
                .add(HHModItems.OAK_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.CINNAMON_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.CINNAMON_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.CINNAMON_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.SPRUCE_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.BIRCH_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.JUNGLE_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.ACACIA_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.DARK_OAK_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.MANGROVE_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.CHERRY_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.BAMBOO_HALF_CABINET.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)

                // Bottle Racks
                .add(HHModItems.OAK_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.SPRUCE_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.BIRCH_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.JUNGLE_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.ACACIA_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.DARK_OAK_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.MANGROVE_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.CHERRY_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)
                .add(HHModItems.BAMBOO_BOTTLE_RACK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(300), false)

                // Crabbers Delight Compat
                .add(mark("palm_half_cabinet"), new FurnaceFuel(300), false, new ModLoadedCondition("crabbersdelight"))
                .add(mark("palm_bottle_rack"), new FurnaceFuel(300), false, new ModLoadedCondition("crabbersdelight"))

                // Blocks
                .add(HHModItems.MULCH.get().asItem().builtInRegistryHolder(), new FurnaceFuel(1000), false)
                .add(HHModItems.STICK_BRUSH.get().asItem().builtInRegistryHolder(), new FurnaceFuel(1000), false)
                .add(HHModItems.MANURE_BLOCK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(1000), false)
                .add(HHModItems.CORN_HUSK_BUNDLE.get().asItem().builtInRegistryHolder(), new FurnaceFuel(4000), false)
                .add(HHModItems.CHARCOAL_BLOCK.get().asItem().builtInRegistryHolder(), new FurnaceFuel(16000), false)
        ;

        // Fluids to Bottles
        builder(HHDataMaps.FLUID_BOTTLE)
                .add(HHModFluids.GOAT_MILK.source().get().builtInRegistryHolder(), HHModItems.GOAT_MILK_BOTTLE.get().asItem(), false)
                .add(NeoForgeMod.MILK.value().builtInRegistryHolder(), ModItems.MILK_BOTTLE.get().asItem(), false)
                .add(HHModFluids.COOKING_OIL.source().get().builtInRegistryHolder(), HHModItems.COOKING_OIL.get().asItem(), false)
                .add(HHModFluids.SYRUP.source().get().builtInRegistryHolder(), HHModItems.SYRUP_BOTTLE.get().asItem(), false)
                .add(HHModFluids.BRINE.source().get().builtInRegistryHolder(), HHModItems.BRINE_BOTTLE.get().asItem(), false)
                .add(HHModFluids.APPLE_CIDER.source().get().builtInRegistryHolder(), ModItems.APPLE_CIDER.get().asItem(), false)
                .add(HHModFluids.HARD_CIDER.source().get().builtInRegistryHolder(), HHModItems.HARD_CIDER.get().asItem(), false)
                .add(HHModFluids.ROOT_BEER.source().get().builtInRegistryHolder(), HHModItems.ROOT_BEER.get().asItem(), false)
                .add(HHModFluids.BEER.source().get().builtInRegistryHolder(), HHModItems.BEER.get().asItem(), false)
                .add(HHModFluids.MEAD.source().get().builtInRegistryHolder(), HHModItems.MEAD.get().asItem(), false)
                .add(HHModFluids.MOONSHINE.source().get().builtInRegistryHolder(), HHModItems.MOONSHINE.get().asItem(), false)
                .add(HHModFluids.BLUEBERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.BLUEBERRY_JUICE.get().asItem(), false)
                .add(HHModFluids.CHERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.CHERRY_JUICE.get().asItem(), false)
                .add(HHModFluids.GREEN_GRAPE_JUICE.source().get().builtInRegistryHolder(), HHModItems.GREEN_GRAPE_JUICE.get().asItem(), false)
                .add(HHModFluids.RASPBERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.RASPBERRY_JUICE.get().asItem(), false)
                .add(HHModFluids.RED_GRAPE_JUICE.source().get().builtInRegistryHolder(), HHModItems.RED_GRAPE_JUICE.get().asItem(), false)
                .add(HHModFluids.SWEET_BERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.SWEET_BERRY_JUICE.get().asItem(), false)
                .add(HHModFluids.MELON_JUICE.source().get().builtInRegistryHolder(), ModItems.MELON_JUICE.get().asItem(), false)
                .add(HHModFluids.GLOW_BERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.GLOW_BERRY_JUICE.get().asItem(), false)
                .add(HHModFluids.BLUEBERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.BLUEBERRY_WINE.get().asItem(), false)
                .add(HHModFluids.CHERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.CHERRY_WINE.get().asItem(), false)
                .add(HHModFluids.GREEN_GRAPE_WINE.source().get().builtInRegistryHolder(), HHModItems.GREEN_GRAPE_WINE.get().asItem(), false)
                .add(HHModFluids.RASPBERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.RASPBERRY_WINE.get().asItem(), false)
                .add(HHModFluids.RED_GRAPE_WINE.source().get().builtInRegistryHolder(), HHModItems.RED_GRAPE_WINE.get().asItem(), false)
                .add(HHModFluids.SWEET_BERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.SWEET_BERRY_WINE.get().asItem(), false)
                .add(HHModFluids.GLOW_BERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.GLOW_BERRY_WINE.get().asItem(), false)
                .add(HHModFluids.MELON_WINE.source().get().builtInRegistryHolder(), HHModItems.MELON_WINE.get().asItem(), false)
                .add(HHModFluids.PLUM_JUICE.source().get().builtInRegistryHolder(), HHModItems.PLUM_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.ENVIRONMENTAL))
                .add(HHModFluids.MULBERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.MULBERRY_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.UPGRADE_AQUATIC))
                .add(HHModFluids.CURRANT_JUICE.source().get().builtInRegistryHolder(), HHModItems.CURRANT_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.ORANGE_JUICE.source().get().builtInRegistryHolder(), HHModItems.ORANGE_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.STRAWBERRY_JUICE.source().get().builtInRegistryHolder(), HHModItems.STRAWBERRY_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.NEAPOLITAN))
                .add(HHModFluids.PASSION_FRUIT_JUICE.source().get().builtInRegistryHolder(), HHModItems.PASSION_FRUIT_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.DRAGON_FRUIT_JUICE.source().get().builtInRegistryHolder(), HHModItems.DRAGON_FRUIT_JUICE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.PLUM_WINE.source().get().builtInRegistryHolder(), HHModItems.PLUM_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.ENVIRONMENTAL))
                .add(HHModFluids.MULBERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.MULBERRY_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.UPGRADE_AQUATIC))
                .add(HHModFluids.CURRANT_WINE.source().get().builtInRegistryHolder(), HHModItems.CURRANT_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.ORANGE_WINE.source().get().builtInRegistryHolder(), HHModItems.ORANGE_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.STRAWBERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.STRAWBERRY_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.NEAPOLITAN))
                .add(HHModFluids.PASSION_FRUIT_WINE.source().get().builtInRegistryHolder(), HHModItems.PASSION_FRUIT_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.DRAGON_FRUIT_WINE.source().get().builtInRegistryHolder(), HHModItems.DRAGON_FRUIT_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModFluids.FOUL_BERRY_WINE.source().get().builtInRegistryHolder(), HHModItems.FOUL_BERRY_WINE.get().asItem(), false, new ModLoadedCondition(HHCompat.AUTUMNITY))
        ;

        // Vintage Data
        VintageStyle bottle = new VintageStyle(true, false, "bottle", true);
        VintageStyle jar = new VintageStyle(true, true, "jar", true);
        VintageStyle cheese = new VintageStyle(true, false, VintageStyle.NO_OVERLAY, false);
        builder(HHDataMaps.VINTAGE_STYLE)
                // Bottles
                .add(HHModItems.MEAD.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/mead")), false)
                .add(HHModItems.HARD_CIDER.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/hard_cider")), false)
                .add(HHModItems.ROOT_BEER.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/root_beer")), false)
                .add(HHModItems.BEER.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/beer")), false)
                .add(HHModItems.BLUEBERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/blueberry_wine")), false)
                .add(HHModItems.CHERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/cherry_wine")), false)
                .add(HHModItems.RASPBERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/raspberry_wine")), false)
                .add(HHModItems.RED_GRAPE_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/red_grape_wine")), false)
                .add(HHModItems.GREEN_GRAPE_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/green_grape_wine")), false)
                .add(HHModItems.SWEET_BERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/sweet_berry_wine")), false)
                .add(HHModItems.GLOW_BERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/glow_berry_wine")), false)
                .add(HHModItems.MELON_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/melon_wine")), false)
                .add(HHModItems.MOONSHINE.get().asItem().builtInRegistryHolder(), bottle, false)
                .add(HHModItems.PLUM_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/plum_wine")), false, new ModLoadedCondition(HHCompat.ENVIRONMENTAL))
                .add(HHModItems.MULBERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/mulberry_wine")), false, new ModLoadedCondition(HHCompat.UPGRADE_AQUATIC))
                .add(HHModItems.CURRANT_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/currant_wine")), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModItems.ORANGE_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/orange_wine")), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModItems.STRAWBERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/strawberry_wine")), false, new ModLoadedCondition(HHCompat.NEAPOLITAN))
                .add(HHModItems.PASSION_FRUIT_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/passion_fruit_wine")), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModItems.DRAGON_FRUIT_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/dragon_fruit_wine")), false, new ModLoadedCondition(HHCompat.ATMOSPHERIC))
                .add(HHModItems.FOUL_BERRY_WINE.get().asItem().builtInRegistryHolder(), bottle.withMark(mark("item/vintage/foul_berry_wine")), false, new ModLoadedCondition(HHCompat.AUTUMNITY))

                // Jars
                .add(HHModItems.PICKLED_BEETROOTS.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false)
                .add(HHModItems.PICKLED_CABBAGE.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false)
                .add(HHModItems.PICKLED_CARROTS.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false)
                .add(HHModItems.PICKLED_ONIONS.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false)
                .add(HHModItems.PICKLED_POTATOES.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false)
                .add(HHModItems.PICKLED_BULLET_PEPPERS.get().asItem().builtInRegistryHolder(), jar.withMark(mark("item/vintage/jar")), false, new ModLoadedCondition(HHCompat.MY_NETHERS_DELIGHT))

                // Cheese
                .add(HHModItems.CHEESE_WHEEL.get().asItem().builtInRegistryHolder(), cheese, false)
                .add(HHModItems.GOAT_CHEESE_WHEEL.get().asItem().builtInRegistryHolder(), cheese, false)
        ;
    }

    private static ResourceLocation mark(String path) {
        return ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path);
    }
}