package alabaster.hearthandharvest.common.registry;

import alabaster.hearthandharvest.integration.HHCompat;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.HHBoatTypes;
import alabaster.hearthandharvest.common.HHFoodValues;
import alabaster.hearthandharvest.common.block.trellis.TrellisMaterial;
import alabaster.hearthandharvest.common.item.GoatMilkBucketItem;
import alabaster.hearthandharvest.common.item.*;
import com.google.common.collect.Sets;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.item.*;
import vectorwing.farmersdelight.common.registry.ModMaterials;

import java.util.LinkedHashSet;
import java.util.function.Supplier;

public class HHModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, HearthAndHarvest.MODID);
    public static LinkedHashSet<Supplier<Item>> CREATIVE_TAB_ITEMS = Sets.newLinkedHashSet();
    public static LinkedHashSet<Supplier<Item>> CREATIVE_TAB_BLOCKS = Sets.newLinkedHashSet();

    public static Supplier<Item> registerWithTab(String name, Supplier<Item> supplier) {
        Supplier<Item> item = ITEMS.register(name, supplier);
        CREATIVE_TAB_ITEMS.add(item);
        return item;
    }

    public static Supplier<Item> registerWithBlockTab(String name, Supplier<Item> supplier) {
        Supplier<Item> item = ITEMS.register(name, supplier);
        CREATIVE_TAB_BLOCKS.add(item);
        return item;
    }

    public static Supplier<Item> registerWithNoTab(String name, Supplier<Item> supplier) {
        return ITEMS.register(name, supplier);
    }

    // Helper methods
    public static Item.Properties basicItem() {
        return (new Item.Properties());
    }

    public static Item.Properties cleaverItem(Tier tier) {
        return new Item.Properties().attributes(CleaverItem.createAttributes(tier, 2.0F, -3.0F));
    }

    public static Item.Properties foodItem(FoodProperties food) {
        return new Item.Properties().food(food);
    }

    public static Item.Properties bowlFoodItem(FoodProperties food) {
        return new Item.Properties().food(food).craftRemainder(Items.BOWL).stacksTo(16);
    }

    public static Item.Properties drinkItem() {
        return new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16);
    }

    public static Item.Properties jarItem(FoodProperties food) {
        return new Item.Properties().food(food).craftRemainder(HHModItems.JAR.get()).stacksTo(16);
    }


    // Workstations
    public static final Supplier<Item> TREE_TAPPER = registerWithTab("tree_tapper",
            () -> new BlockItem(HHModBlocks.TREE_TAPPER.get(), basicItem()));
    public static final Supplier<Item> CASK = registerWithTab("cask",
            () -> new CaskBlockItem(HHModBlocks.CASK.get(), basicItem()));
    public static final Supplier<Item> KEG = registerWithTab("keg",
            () -> new KegBlockItem(HHModBlocks.KEG.get(), basicItem()));
    public static final Supplier<Item> STOMPING_BASIN = registerWithTab("stomping_basin",
            () -> new BlockItem(HHModBlocks.STOMPING_BASIN.get(), basicItem()));
    public static final Supplier<Item> JUG = registerWithTab("jug",
            () -> new JugBlockItem(HHModBlocks.JUG.get(), basicItem()));
    public static final Supplier<Item> TROUGH = registerWithTab("trough",
            () -> new BlockItem(HHModBlocks.TROUGH.get(), basicItem()));
    public static final Supplier<Item> SPRINKLER = registerWithTab("sprinkler",
            () -> new BlockItem(HHModBlocks.SPRINKLER.get(), basicItem()));

    // Tools
    public static final Supplier<Item> FLINT_CLEAVER = registerWithTab("flint_cleaver",
            () -> new CleaverItem(ModMaterials.FLINT, cleaverItem(ModMaterials.FLINT)));
    public static final Supplier<Item> IRON_CLEAVER = registerWithTab("iron_cleaver",
            () -> new CleaverItem(Tiers.IRON, cleaverItem(Tiers.IRON)));
    public static final Supplier<Item> GOLDEN_CLEAVER = registerWithTab("golden_cleaver",
            () -> new CleaverItem(Tiers.GOLD, cleaverItem(Tiers.GOLD)));
    public static final Supplier<Item> DIAMOND_CLEAVER = registerWithTab("diamond_cleaver",
            () -> new CleaverItem(Tiers.DIAMOND, cleaverItem(Tiers.DIAMOND)));
    public static final Supplier<Item> NETHERITE_CLEAVER = registerWithTab("netherite_cleaver",
            () -> new CleaverItem(Tiers.NETHERITE, cleaverItem(Tiers.NETHERITE).fireResistant()));
    public static final Supplier<Item> PITCHFORK = registerWithTab("pitchfork",
            () -> new PitchforkItem(new Item.Properties()
                    .durability(250)
                    .attributes(PitchforkItem.createAttributes())));
    public static final Supplier<Item> WATERING_CAN = registerWithTab("watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> EXPOSED_WATERING_CAN = registerWithTab("exposed_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> WEATHERED_WATERING_CAN = registerWithTab("weathered_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> OXIDIZED_WATERING_CAN = registerWithTab("oxidized_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> WAXED_WATERING_CAN = ITEMS.register("waxed_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> WAXED_EXPOSED_WATERING_CAN = ITEMS.register("waxed_exposed_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> WAXED_WEATHERED_WATERING_CAN = ITEMS.register("waxed_weathered_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> WAXED_OXIDIZED_WATERING_CAN = ITEMS.register("waxed_oxidized_watering_can",
            () -> new WateringCanItem(basicItem()));
    public static final Supplier<Item> SEED_POUCH = registerWithTab("seed_pouch",
            () -> new SeedPouchItem(basicItem().stacksTo(1)));
    public static final Supplier<Item> FERTILIZER_BAG = registerWithTab("fertilizer_bag",
            () -> new FertilizerBagItem(basicItem().stacksTo(1).component(HHModDataComponents.FERTILIZER_CHARGES, FertilizerBagItem.MAX_CHARGES)));
    public static final Supplier<Item> FARMERS_HAT = registerWithTab("farmers_hat",
            () -> new FarmersHatItem(basicItem().stacksTo(1)));
    public static final Supplier<Item> HORSESHOE = registerWithTab("horseshoe",
            () -> new HorseshoeItem (basicItem()));

    // Spawn Eggs
    public static final Supplier<Item> CROW_SPAWN_EGG = registerWithTab("crow_spawn_egg",
            () -> new DeferredSpawnEggItem(HHModEntities.CROW, 0x1c2030,0x0d111c,
                    new Item.Properties()));

    // Crops
    public static final Supplier<Item> BLUEBERRIES = ModList.get().isLoaded("berry_good")
            ? registerWithTab("blueberries", () -> new Item(foodItem(HHFoodValues.BLUEBERRIES)))
            : registerWithTab("blueberries", () -> new ItemNameBlockItem(HHModBlocks.BLUEBERRY_BUSH.get(), foodItem(HHFoodValues.BLUEBERRIES)));
    public static final Supplier<Item> BLUEBERRY_PIPS = ModList.get().isLoaded("berry_good")
            ? registerWithTab("blueberry_pips",
            () -> new ItemNameBlockItem(HHModBlocks.BLUEBERRY_BUSH.get(), basicItem()))
            : null;
    public static final Supplier<Item> RASPBERRY = ModList.get().isLoaded("berry_good")
            ? registerWithTab("raspberry", () -> new Item(foodItem(HHFoodValues.RASPBERRY)))
            :  registerWithTab("raspberry", () -> new ItemNameBlockItem(HHModBlocks.RASPBERRY_BUSH.get(), foodItem(HHFoodValues.RASPBERRY)));
    public static final Supplier<Item> RASPBERRY_PIPS = ModList.get().isLoaded("berry_good")
            ? registerWithTab("raspberry_pips",
            () -> new ItemNameBlockItem(HHModBlocks.RASPBERRY_BUSH.get(), basicItem()))
            : null;
    public static final Supplier<Item> CHERRY = registerWithTab("cherry",
            () -> new Item(foodItem(HHFoodValues.CHERRY)));
    public static final Supplier<Item> RED_GRAPES = registerWithTab("red_grapes",
            () -> new Item(foodItem(HHFoodValues.GRAPES)));
    public static final Supplier<Item> GREEN_GRAPES = registerWithTab("green_grapes",
            () -> new Item(foodItem(HHFoodValues.GRAPES)));
    public static final Supplier<Item> HOPS = registerWithTab("hops",
            () -> new Item(basicItem()));
    public static final Supplier<Item> CORN = registerWithTab("corn",
            () -> new ConsumableItem(foodItem(HHFoodValues.CORN)));
    public static final Supplier<Item> CORN_KERNELS = registerWithTab("corn_kernels",
            () -> new ItemNameBlockItem(HHModBlocks.CORN_STALK.get(), basicItem()));
    public static final Supplier<Item> CORN_HUSK = registerWithTab("corn_husk",
            () -> new Item(basicItem()));
    public static final Supplier<Item> PEANUT = registerWithTab("peanut",
            () -> new ItemNameBlockItem(HHModBlocks.PEANUT_CROP.get(), foodItem(HHFoodValues.PEANUT)));
    public static final Supplier<Item> COTTON_SEEDS = registerWithTab("cotton_seeds",
            () -> new ItemNameBlockItem(HHModBlocks.COTTON_CROP.get(), basicItem()));
    public static final Supplier<Item> COTTON = registerWithTab("cotton",
            () -> new Item(basicItem()));

    // Wild Crops
    public static final Supplier<Item> WILD_RED_GRAPES = registerWithTab("wild_red_grapes",
            () -> new BlockItem(HHModBlocks.WILD_RED_GRAPES.get(), basicItem()));
    public static final Supplier<Item> WILD_GREEN_GRAPES = registerWithTab("wild_green_grapes",
            () -> new BlockItem(HHModBlocks.WILD_GREEN_GRAPES.get(), basicItem()));
    public static final Supplier<Item> WILD_HOPS = registerWithTab("wild_hops",
            () -> new BlockItem(HHModBlocks.WILD_HOPS.get(), basicItem()));
    public static final Supplier<Item> WILD_PEANUTS = registerWithTab("wild_peanuts",
            () -> new BlockItem(HHModBlocks.WILD_PEANUTS.get(), basicItem()));
    public static final Supplier<Item> WILD_COTTON = registerWithTab("wild_cotton",
            () -> new BlockItem(HHModBlocks.WILD_COTTON.get(), basicItem()));

    // Cinnamon Tree
    public static final Supplier<Item> CINNAMON_SAPLING = registerWithTab("cinnamon_sapling",
            () -> new BlockItem(HHModBlocks.CINNAMON_SAPLING.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_LEAVES = registerWithTab("cinnamon_leaves",
            () -> new BlockItem(HHModBlocks.CINNAMON_LEAVES.get(), basicItem()));

    // Apple Tree
    public static final Supplier<Item> APPLE_SAPLING = registerWithTab("apple_sapling",
            () -> new BlockItem(HHModBlocks.APPLE_SAPLING.get(), basicItem()));
    public static final Supplier<Item> APPLE_LEAVES = registerWithTab("apple_leaves",
            () -> new BlockItem(HHModBlocks.APPLE_LEAVES.get(), basicItem()));

    // Fruiting Cherry Tree
    public static final Supplier<Item> FRUITING_CHERRY_SAPLING = registerWithTab("fruiting_cherry_sapling",
            () -> new BlockItem(HHModBlocks.FRUITING_CHERRY_SAPLING.get(), basicItem()));
    public static final Supplier<Item> FRUITING_CHERRY_LEAVES = registerWithTab("fruiting_cherry_leaves",
            () -> new BlockItem(HHModBlocks.FRUITING_CHERRY_LEAVES.get(), basicItem()));

    // Flowers
    public static final Supplier<Item> WHITE_MUM = registerWithTab("white_mum",
            () -> new BlockItem(HHModBlocks.WHITE_MUM.get(), basicItem()));
    public static final Supplier<Item> RED_MUM = registerWithTab("red_mum",
            () -> new BlockItem(HHModBlocks.RED_MUM.get(), basicItem()));
    public static final Supplier<Item> ORANGE_MUM = registerWithTab("orange_mum",
            () -> new BlockItem(HHModBlocks.ORANGE_MUM.get(), basicItem()));
    public static final Supplier<Item> YELLOW_MUM = registerWithTab("yellow_mum",
            () -> new BlockItem(HHModBlocks.YELLOW_MUM.get(), basicItem()));
    public static final Supplier<Item> LIGHT_BLUE_MUM = registerWithTab("light_blue_mum",
            () -> new BlockItem(HHModBlocks.LIGHT_BLUE_MUM.get(), basicItem()));
    public static final Supplier<Item> BLUE_MUM = registerWithTab("blue_mum",
            () -> new BlockItem(HHModBlocks.BLUE_MUM.get(), basicItem()));
    public static final Supplier<Item> PURPLE_MUM = registerWithTab("purple_mum",
            () -> new BlockItem(HHModBlocks.PURPLE_MUM.get(), basicItem()));
    public static final Supplier<Item> PINK_MUM = registerWithTab("pink_mum",
            () -> new BlockItem(HHModBlocks.PINK_MUM.get(), basicItem()));

    // Animal Products
    public static final Supplier<Item> CROW_FEATHER = registerWithTab("crow_feather",
            () -> new Item(basicItem()));
    public static final Supplier<Item> MANURE = registerWithTab("manure",
            () -> new ManureItem(basicItem()));
    public static final Supplier<Item> WET_MANURE_BRICK = registerWithTab("wet_manure_brick",
            () -> new Item(basicItem()));
    public static final Supplier<Item> MANURE_BRICK = registerWithTab("manure_brick",
            () -> new Item(basicItem()));
    public static final Supplier<Item> UNIVERSAL_FEED = registerWithTab("universal_feed",
            () -> new UniversalFeedItem(basicItem()));

    // Ingredients
    public static final Supplier<Item> SALT = registerWithTab("salt",
            () -> new Item(basicItem()));
    public static final Supplier<Item> FLOUR = registerWithTab("flour",
            () -> new Item(basicItem()));
    public static final Supplier<Item> CORN_MEAL = registerWithTab("corn_meal",
            () -> new Item(basicItem()));
    public static final Supplier<Item> CINNAMON_STICK = registerWithTab("cinnamon_stick",
            () -> new Item(basicItem()));
    public static final Supplier<Item> GROUND_CINNAMON = registerWithTab("ground_cinnamon",
            () -> new Item(basicItem()));
    public static final Supplier<Item> BUTTER = registerWithTab("butter",
            () -> new Item(basicItem()));
    public static final Supplier<Item> COOKING_OIL = registerWithTab("cooking_oil",
            () -> new BucketItem(HHModFluids.COOKING_OIL.source().get(), basicItem().craftRemainder(Items.GLASS_BOTTLE)));
    public static final Supplier<Item> BATTER = registerWithTab("batter",
            () -> new ConsumableItem(basicItem().craftRemainder(Items.BOWL)));
    public static final Supplier<Item> TORTILLA = registerWithTab("tortilla",
            () -> new ConsumableItem(foodItem(HHFoodValues.TORTILLA)));
    public static final Supplier<Item> SUGAR_CUBES = registerWithTab("sugar_cubes",
            () -> new SugarCubesItem(foodItem(HHFoodValues.SUGAR_CUBES)));
    public static final Supplier<Item> CARAMEL = registerWithTab("caramel",
            () -> new ConsumableItem(foodItem(HHFoodValues.CARAMEL)));
    public static final Supplier<Item> SAP_BUCKET = registerWithTab("sap_bucket",
            () -> new BucketItem(HHModFluids.SAP.source().get(), basicItem().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final Supplier<Item> SYRUP_BOTTLE = registerWithTab("syrup_bottle",
            () -> new Item(basicItem().craftRemainder(Items.GLASS_BOTTLE)));
    public static final Supplier<Item> BRINE_BUCKET = registerWithTab("brine_bucket",
            () -> new BucketItem(HHModFluids.BRINE.source().get(), basicItem().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final Supplier<Item> BRINE_BOTTLE = registerWithTab("brine_bottle",
            () -> new Item(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));
    public static final Supplier<Item> GOAT_MILK_BUCKET = registerWithTab("goat_milk_bucket",
            () -> new GoatMilkBucketItem(() -> HHModFluids.GOAT_MILK.source().get(), basicItem().craftRemainder(Items.BUCKET).stacksTo(1)));

    // Cheese
    public static final Supplier<Item> UNRIPE_CHEESE_WHEEL = registerWithTab("unripe_cheese_wheel",
            () -> new BlockItem(HHModBlocks.UNRIPE_CHEESE_WHEEL.get(), basicItem()));
    public static final Supplier<Item> CHEESE_WHEEL = registerWithTab("cheese_wheel",
            () -> new VintageBlockItem(HHModBlocks.CHEESE_WHEEL.get(), basicItem()));
    public static final Supplier<Item> CHEESE_SLICE = registerWithTab("cheese_slice",
            () -> new CheeseSliceItem(foodItem(HHFoodValues.CHEESE_SLICE)));
    public static final Supplier<Item> UNRIPE_GOAT_CHEESE_WHEEL = registerWithTab("unripe_goat_cheese_wheel",
            () -> new BlockItem(HHModBlocks.UNRIPE_GOAT_CHEESE_WHEEL.get(), basicItem()));
    public static final Supplier<Item> GOAT_CHEESE_WHEEL = registerWithTab("goat_cheese_wheel",
            () -> new VintageBlockItem(HHModBlocks.GOAT_CHEESE_WHEEL.get(), basicItem()));
    public static final Supplier<Item> GOAT_CHEESE_SLICE = registerWithTab("goat_cheese_slice",
            () -> new CheeseSliceItem(foodItem(HHFoodValues.GOAT_CHEESE_SLICE)));

    // Drinks
    public static final Supplier<Item> GOAT_MILK_BOTTLE = registerWithTab("goat_milk_bottle",
            () -> new MilkBottleItem(drinkItem().food(HHFoodValues.GOAT_MILK_BOTTLE)));
    public static final Supplier<Item> CHOCOLATE_MILK_BOTTLE = registerWithTab("chocolate_milk_bottle",
            () -> new MilkBottleItem(drinkItem().food(HHFoodValues.CHOCOLATE_MILK_BOTTLE)));
    public static final Supplier<Item> EGGNOG = registerWithTab("eggnog",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.EGGNOG), true, false));
    public static final Supplier<Item> BLUEBERRY_JUICE = registerWithTab("blueberry_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.BLUEBERRY_JUICE), true, false));
    public static final Supplier<Item> RASPBERRY_JUICE = registerWithTab("raspberry_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.RASPBERRY_JUICE), true, false));
    public static final Supplier<Item> CHERRY_JUICE = registerWithTab("cherry_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.CHERRY_JUICE), true, false));
    public static final Supplier<Item> RED_GRAPE_JUICE = registerWithTab("red_grape_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.RED_GRAPE_JUICE), true, false));
    public static final Supplier<Item> GREEN_GRAPE_JUICE = registerWithTab("green_grape_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.GREEN_GRAPE_JUICE), true, false));
    public static final Supplier<Item> SWEET_BERRY_JUICE = registerWithTab("sweet_berry_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.SWEET_BERRY_JUICE), true, false));
    public static final Supplier<Item> GLOW_BERRY_JUICE = registerWithTab("glow_berry_juice",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.GLOW_BERRY_JUICE), true, false));
    public static final Supplier<Item> PLUM_JUICE = HHCompat.isLoaded(HHCompat.ENVIRONMENTAL)
            ? registerWithTab("plum_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.PLUM_JUICE), true, false))
            : null;
    public static final Supplier<Item> MULBERRY_JUICE = HHCompat.isLoaded(HHCompat.UPGRADE_AQUATIC)
            ? registerWithTab("mulberry_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.MULBERRY_JUICE), true, false))
            : null;
    public static final Supplier<Item> CURRANT_JUICE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("currant_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.CURRANT_JUICE), true, false))
            : null;
    public static final Supplier<Item> ORANGE_JUICE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("orange_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.ORANGE_JUICE), true, false))
            : null;
    public static final Supplier<Item> STRAWBERRY_JUICE = HHCompat.isLoaded(HHCompat.NEAPOLITAN)
            ? registerWithTab("strawberry_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.STRAWBERRY_JUICE), true, false))
            : null;
    public static final Supplier<Item> PASSION_FRUIT_JUICE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("passion_fruit_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.PASSION_FRUIT_JUICE), true, false))
            : null;
    public static final Supplier<Item> DRAGON_FRUIT_JUICE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("dragon_fruit_juice", () -> new DrinkableItem(drinkItem().food(HHFoodValues.DRAGON_FRUIT_JUICE), true, false))
            : null;
    public static final Supplier<Item> MULLED_WINE = registerWithTab("mulled_wine",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.MULLED_WINE), true, false));
    public static final Supplier<Item> MULLED_CIDER = registerWithTab("mulled_cider",
            () -> new DrinkableItem(drinkItem().food(HHFoodValues.MULLED_CIDER), true, false));

    // Wines and Brews
    public static final Supplier<Item> BLUEBERRY_WINE = registerWithTab("blueberry_wine",
            () -> new WineBottleItem(HHModFluids.BLUEBERRY_WINE.source()::get, drinkItem().food(HHFoodValues.BLUEBERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> RASPBERRY_WINE = registerWithTab("raspberry_wine",
            () -> new WineBottleItem(HHModFluids.RASPBERRY_WINE.source()::get, drinkItem().food(HHFoodValues.RASPBERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> CHERRY_WINE = registerWithTab("cherry_wine",
            () -> new WineBottleItem(HHModFluids.CHERRY_WINE.source()::get, drinkItem().food(HHFoodValues.CHERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> RED_GRAPE_WINE = registerWithTab("red_grape_wine",
            () -> new WineBottleItem(HHModFluids.RED_GRAPE_WINE.source()::get, drinkItem().food(HHFoodValues.RED_GRAPE_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> GREEN_GRAPE_WINE = registerWithTab("green_grape_wine",
            () -> new WineBottleItem(HHModFluids.GREEN_GRAPE_WINE.source()::get, drinkItem().food(HHFoodValues.GREEN_GRAPE_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> SWEET_BERRY_WINE = registerWithTab("sweet_berry_wine",
            () -> new WineBottleItem(HHModFluids.SWEET_BERRY_WINE.source()::get, drinkItem().food(HHFoodValues.SWEET_BERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> GLOW_BERRY_WINE = registerWithTab("glow_berry_wine",
            () -> new WineBottleItem(HHModFluids.GLOW_BERRY_WINE.source()::get, drinkItem().food(HHFoodValues.GLOW_BERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> MELON_WINE = registerWithTab("melon_wine",
            () -> new WineBottleItem(HHModFluids.MELON_WINE.source()::get, drinkItem().food(HHFoodValues.MELON_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> PLUM_WINE = HHCompat.isLoaded(HHCompat.ENVIRONMENTAL)
            ? registerWithTab("plum_wine", () -> new WineBottleItem(HHModFluids.PLUM_WINE.source()::get, drinkItem().food(HHFoodValues.PLUM_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> MULBERRY_WINE = HHCompat.isLoaded(HHCompat.UPGRADE_AQUATIC)
            ? registerWithTab("mulberry_wine", () -> new WineBottleItem(HHModFluids.MULBERRY_WINE.source()::get, drinkItem().food(HHFoodValues.MULBERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> CURRANT_WINE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("currant_wine", () -> new WineBottleItem(HHModFluids.CURRANT_WINE.source()::get, drinkItem().food(HHFoodValues.CURRANT_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> ORANGE_WINE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("orange_wine", () -> new WineBottleItem(HHModFluids.ORANGE_WINE.source()::get, drinkItem().food(HHFoodValues.ORANGE_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> STRAWBERRY_WINE = HHCompat.isLoaded(HHCompat.NEAPOLITAN)
            ? registerWithTab("strawberry_wine", () -> new WineBottleItem(HHModFluids.STRAWBERRY_WINE.source()::get, drinkItem().food(HHFoodValues.STRAWBERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> PASSION_FRUIT_WINE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("passion_fruit_wine", () -> new WineBottleItem(HHModFluids.PASSION_FRUIT_WINE.source()::get, drinkItem().food(HHFoodValues.PASSION_FRUIT_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> DRAGON_FRUIT_WINE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("dragon_fruit_wine", () -> new WineBottleItem(HHModFluids.DRAGON_FRUIT_WINE.source()::get, drinkItem().food(HHFoodValues.DRAGON_FRUIT_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> FOUL_BERRY_WINE = HHCompat.isLoaded(HHCompat.AUTUMNITY)
            ? registerWithTab("foul_berry_wine", () -> new WineBottleItem(HHModFluids.FOUL_BERRY_WINE.source()::get, drinkItem().food(HHFoodValues.FOUL_BERRY_WINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4))
            : null;
    public static final Supplier<Item> HARD_CIDER = registerWithTab("hard_cider",
            () -> new WineBottleItem(HHModFluids.HARD_CIDER.source()::get, drinkItem().food(HHFoodValues.HARD_CIDER).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> MEAD = registerWithTab("mead",
            () -> new WineBottleItem(HHModFluids.MEAD.source()::get, drinkItem().food(HHFoodValues.MEAD).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> BEER = registerWithTab("beer",
            () -> new WineBottleItem(HHModFluids.BEER.source()::get, drinkItem().food(HHFoodValues.BEER).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> ROOT_BEER = registerWithTab("root_beer",
            () -> new WineBottleItem(HHModFluids.ROOT_BEER.source()::get, drinkItem().food(HHFoodValues.ROOT_BEER).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));
    public static final Supplier<Item> MOONSHINE = registerWithTab("moonshine",
            () -> new WineBottleItem(HHModFluids.MOONSHINE.source()::get, drinkItem().food(HHFoodValues.MOONSHINE).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE), true, false).glasses(4));

    // Jar Items
    public static final Supplier<Item> JAR = registerWithTab("jar",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.JAR.get(), basicItem()));
    public static final Supplier<Item> BLUEBERRY_JAM = registerWithTab("blueberry_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.BLUEBERRY_JAM.get(), jarItem(HHFoodValues.BLUEBERRY_JAM)));
    public static final Supplier<Item> RASPBERRY_JAM = registerWithTab("raspberry_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.RASPBERRY_JAM.get(), jarItem(HHFoodValues.RASPBERRY_JAM)));
    public static final Supplier<Item> CHERRY_JAM = registerWithTab("cherry_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.CHERRY_JAM.get(), jarItem(HHFoodValues.CHERRY_JAM)));
    public static final Supplier<Item> GRAPE_JAM = registerWithTab("grape_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.GRAPE_JAM.get(), jarItem(HHFoodValues.GRAPE_JAM)));
    public static final Supplier<Item> APPLE_JAM = registerWithTab("apple_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.APPLE_JAM.get(), jarItem(HHFoodValues.APPLE_JAM)));
    public static final Supplier<Item> SWEET_BERRY_JAM = registerWithTab("sweet_berry_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.SWEET_BERRY_JAM.get(), jarItem(HHFoodValues.SWEET_BERRY_JAM)));
    public static final Supplier<Item> GLOW_BERRY_JAM = registerWithTab("glow_berry_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.GLOW_BERRY_JAM.get(), jarItem(HHFoodValues.GLOW_BERRY_JAM)));
    public static final Supplier<Item> MELON_JAM = registerWithTab("melon_jam",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.MELON_JAM.get(), jarItem(HHFoodValues.MELON_JAM)));
    public static final Supplier<Item> PLUM_JAM = HHCompat.isLoaded(HHCompat.ENVIRONMENTAL)
            ? registerWithTab("plum_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PLUM_JAM.get(), jarItem(HHFoodValues.PLUM_JAM)))
            : null;
    public static final Supplier<Item> CURRANT_JAM = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("currant_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.CURRANT_JAM.get(), jarItem(HHFoodValues.CURRANT_JAM)))
            : null;
    public static final Supplier<Item> ORANGE_MARMALADE = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("orange_marmalade", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.ORANGE_MARMALADE.get(), jarItem(HHFoodValues.ORANGE_MARMALADE)))
            : null;
    public static final Supplier<Item> STRAWBERRY_JAM = HHCompat.isLoaded(HHCompat.NEAPOLITAN)
            ? registerWithTab("strawberry_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.STRAWBERRY_JAM.get(), jarItem(HHFoodValues.STRAWBERRY_JAM)))
            : null;
    public static final Supplier<Item> PASSION_FRUIT_JAM = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("passion_fruit_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PASSION_FRUIT_JAM.get(), jarItem(HHFoodValues.PASSION_FRUIT_JAM)))
            : null;
    public static final Supplier<Item> DRAGON_FRUIT_JAM = HHCompat.isLoaded(HHCompat.ATMOSPHERIC)
            ? registerWithTab("dragon_fruit_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.DRAGON_FRUIT_JAM.get(), jarItem(HHFoodValues.DRAGON_FRUIT_JAM)))
            : null;
    public static final Supplier<Item> BANANA_JAM = HHCompat.isLoaded(HHCompat.NEAPOLITAN)
            ? registerWithTab("banana_jam", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.BANANA_JAM.get(), jarItem(HHFoodValues.BANANA_JAM)))
            : null;
    public static final Supplier<Item> PEANUT_BUTTER = registerWithTab("peanut_butter",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PEANUT_BUTTER.get(), jarItem(HHFoodValues.PEANUT_BUTTER)));
    public static final Supplier<Item> PICKLED_BEETROOTS = registerWithTab("pickled_beetroots",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_BEETROOTS.get(), jarItem(HHFoodValues.PICKLED_BEETROOTS))
                    .cures(MobEffects.HUNGER, MobEffects.CONFUSION, MobEffects.POISON)
    );
    public static final Supplier<Item> PICKLED_CABBAGE = registerWithTab("pickled_cabbage",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_CABBAGE.get(), jarItem(HHFoodValues.PICKLED_CABBAGE)));
    public static final Supplier<Item> PICKLED_CARROTS = registerWithTab("pickled_carrots",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_CARROTS.get(), jarItem(HHFoodValues.PICKLED_CARROTS)));
    public static final Supplier<Item> PICKLED_ONIONS = registerWithTab("pickled_onions",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_ONIONS.get(), jarItem(HHFoodValues.PICKLED_ONIONS)));
    public static final Supplier<Item> PICKLED_POTATOES = registerWithTab("pickled_potatoes",
            () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_POTATOES.get(), jarItem(HHFoodValues.PICKLED_POTATOES)));
    public static final Supplier<Item> PICKLED_BULLET_PEPPERS = HHCompat.isLoaded(HHCompat.MY_NETHERS_DELIGHT)
            ? registerWithTab("pickled_bullet_peppers", () -> new JarBlockItem(HHModBlocks.EMPTY_JAR_DISPLAY.get(), HHModBlocks.PICKLED_BULLET_PEPPERS.get(), jarItem(HHFoodValues.PICKLED_BULLET_PEPPERS)))
            : null;

    // Snacks and Sweets
    public static final Supplier<Item> RAISINS = registerWithTab("raisins",
            () -> new ConsumableItem(foodItem(HHFoodValues.RAISINS)));
    public static final Supplier<Item> SUNFLOWER_SEEDS = registerWithTab("sunflower_seeds",
            () -> new SunflowerSeedItem(foodItem(HHFoodValues.SUNFLOWER_SEEDS)));
    public static final Supplier<Item> ROASTED_PEANUTS = registerWithTab("roasted_peanuts",
            () -> new ConsumableItem(foodItem(HHFoodValues.ROASTED_PEANUTS)));
    public static final Supplier<Item> TRAIL_MIX = registerWithTab("trail_mix",
            () -> new ConsumableItem(foodItem(HHFoodValues.TRAIL_MIX)));
    public static final Supplier<Item> POPCORN = registerWithTab("popcorn",
            () -> new ConsumableItem(foodItem(HHFoodValues.POPCORN)));
    public static final Supplier<Item> JERKY = registerWithTab("jerky",
            () -> new ConsumableItem(foodItem(HHFoodValues.JERKY)));
    public static final Supplier<Item> BAKED_APPLE = registerWithTab("baked_apple",
            () -> new ConsumableItem(foodItem(HHFoodValues.CIDER_DONUT)));
    public static final Supplier<Item> CARAMEL_APPLE = registerWithTab("caramel_apple",
            () -> new ConsumableItem(foodItem(HHFoodValues.CARAMEL_APPLE)));
    public static final Supplier<Item> CANDY_CORN = registerWithTab("candy_corn",
            () -> new ConsumableItem(foodItem(HHFoodValues.CANDY_CORN)));
    public static final Supplier<Item> COTTON_CANDY = registerWithTab("cotton_candy",
            () -> new ConsumableItem(foodItem(HHFoodValues.COTTON_CANDY)));
    public static final Supplier<Item> CHOCOLATE_BAR = registerWithTab("chocolate_bar",
            () -> new ConsumableItem(foodItem(HHFoodValues.CHOCOLATE_BAR)));
    public static final Supplier<Item> MARSHMALLOW_STICK = registerWithTab("marshmallow_stick",
            () -> new RoastableItem(
                    foodItem(HHFoodValues.MARSHMALLOW_STICK).craftRemainder(Items.STICK),
                    HHModItems.ROASTED_MARSHMALLOW_STICK,
                    5,
                    Component.translatable("tooltip.hearthandharvest.roastable").withStyle(ChatFormatting.GRAY))
    );
    public static final Supplier<Item> ROASTED_MARSHMALLOW_STICK = registerWithTab("roasted_marshmallow_stick",
            () -> new RoastableItem(foodItem(HHFoodValues.ROASTED_MARSHMALLOW_STICK).craftRemainder(Items.STICK),
                    HHModItems.CHARRED_MARSHMALLOW_STICK,
                    10,
                    Component.translatable("tooltip.hearthandharvest.roasted_marshmallow_stick").withStyle(ChatFormatting.GOLD))
    );
    public static final Supplier<Item> CHARRED_MARSHMALLOW_STICK = registerWithTab("charred_marshmallow_stick",
            () -> new RoastableItem(
                    foodItem(HHFoodValues.CHARRED_MARSHMALLOW_STICK).craftRemainder(Items.STICK),
                    null,
                    5,
                    Component.translatable("tooltip.hearthandharvest.charred_marshmallow_stick").withStyle(ChatFormatting.DARK_GRAY))
    );
    public static final Supplier<Item> SMORE = registerWithTab("smore",
            () -> new ConsumableItem(foodItem(HHFoodValues.SMORE)));

    // Baked Goods
    public static final Supplier<Item> CORN_BREAD = registerWithTab("corn_bread",
            () -> new ConsumableItem(foodItem(HHFoodValues.CORN_BREAD)));
    public static final Supplier<Item> BLUEBERRY_MUFFIN = registerWithTab("blueberry_muffin",
            () -> new ConsumableItem(foodItem(HHFoodValues.BLUEBERRY_MUFFIN)));
    public static final Supplier<Item> RASPBERRY_SCONE = registerWithTab("raspberry_scone",
            () -> new ConsumableItem(foodItem(HHFoodValues.BLUEBERRY_MUFFIN)));
    public static final Supplier<Item> CROISSANT = registerWithTab("croissant",
            () -> new ConsumableItem(foodItem(HHFoodValues.CROISSANT)));
    public static final Supplier<Item> CIDER_DONUT = registerWithTab("cider_donut",
            () -> new ConsumableItem(foodItem(HHFoodValues.CIDER_DONUT)));
    public static final Supplier<Item> CINNAMON_ROLL = registerWithTab("cinnamon_roll",
            () -> new ConsumableItem(foodItem(HHFoodValues.CINNAMON_ROLL)));
    public static final Supplier<Item> PEANUT_BUTTER_COOKIE = registerWithTab("peanut_butter_cookie",
            () -> new ConsumableItem(foodItem(HHFoodValues.PEANUT_BUTTER_COOKIE)));
    public static final Supplier<Item> MAPLE_COOKIE = registerWithTab("maple_cookie",
            () -> new ConsumableItem(foodItem(HHFoodValues.MAPLE_COOKIE)));
    public static final Supplier<Item> RAISIN_COOKIE = registerWithTab("raisin_cookie",
            () -> new ConsumableItem(foodItem(HHFoodValues.RAISIN_COOKIE)));
    public static final Supplier<Item> WAFFLE = registerWithTab("waffle",
            () -> new BlockItem(HHModBlocks.WAFFLE.get(), foodItem(HHFoodValues.WAFFLE)));
    public static final Supplier<Item> PANCAKE = registerWithTab("pancake",
            () -> new BlockItem(HHModBlocks.PANCAKE.get(), foodItem(HHFoodValues.PANCAKE)));

    // Pies and Cakes
    public static final Supplier<Item> BLUEBERRY_PIE = registerWithTab("blueberry_pie",
            () -> new BlockItem(HHModBlocks.BLUEBERRY_PIE.get(), basicItem()));
    public static final Supplier<Item> BLUEBERRY_PIE_SLICE = registerWithTab("blueberry_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.BLUEBERRY_PIE_SLICE)));
    public static final Supplier<Item> RASPBERRY_PIE = registerWithTab("raspberry_pie",
            () -> new BlockItem(HHModBlocks.RASPBERRY_PIE.get(), basicItem()));
    public static final Supplier<Item> RASPBERRY_PIE_SLICE = registerWithTab("raspberry_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.RASPBERRY_PIE_SLICE)));
    public static final Supplier<Item> CHERRY_PIE = registerWithTab("cherry_pie",
            () -> new BlockItem(HHModBlocks.CHERRY_PIE.get(), basicItem()));
    public static final Supplier<Item> CHERRY_PIE_SLICE = registerWithTab("cherry_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.CHERRY_PIE_SLICE)));
    public static final Supplier<Item> GRAPE_PIE = registerWithTab("grape_pie",
            () -> new BlockItem(HHModBlocks.GRAPE_PIE.get(), basicItem()));
    public static final Supplier<Item> GRAPE_PIE_SLICE = registerWithTab("grape_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.GRAPE_PIE_SLICE)));
    public static final Supplier<Item> PEANUT_BUTTER_PIE = registerWithTab("peanut_butter_pie",
            () -> new BlockItem(HHModBlocks.PEANUT_BUTTER_PIE.get(), basicItem()));
    public static final Supplier<Item> PEANUT_BUTTER_PIE_SLICE = registerWithTab("peanut_butter_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.PEANUT_BUTTER_PIE_SLICE)));
    public static final Supplier<Item> CHICKEN_POT_PIE = registerWithTab("chicken_pot_pie",
            () -> new BlockItem(HHModBlocks.CHICKEN_POT_PIE.get(), basicItem()));
    public static final Supplier<Item> CHICKEN_POT_PIE_SLICE = registerWithTab("chicken_pot_pie_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.CHICKEN_POT_PIE_SLICE)));
    public static final Supplier<Item> CARROT_CAKE = registerWithTab("carrot_cake",
            () -> new BlockItem(HHModBlocks.CARROT_CAKE.get(), basicItem()));
    public static final Supplier<Item> CARROT_CAKE_SLICE = registerWithTab("carrot_cake_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.CARROT_CAKE_SLICE)));
    public static final Supplier<Item> CHOCOLATE_CAKE = registerWithTab("chocolate_cake",
            () -> new BlockItem(HHModBlocks.CHOCOLATE_CAKE.get(), basicItem()));
    public static final Supplier<Item> CHOCOLATE_CAKE_SLICE = registerWithTab("chocolate_cake_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.CHOCOLATE_CAKE_SLICE)));

    // Pizzas
    public static final Supplier<Item> PIZZA = registerWithTab("pizza",
            () -> new BlockItem(HHModBlocks.PIZZA.get(), basicItem()));
    public static final Supplier<Item> PIZZA_SLICE = registerWithTab("pizza_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.PIZZA_SLICE)));
    public static final Supplier<Item> CHEESE_PIZZA = registerWithTab("cheese_pizza",
            () -> new BlockItem(HHModBlocks.CHEESE_PIZZA.get(), basicItem()));
    public static final Supplier<Item> CHEESE_PIZZA_SLICE = registerWithTab("cheese_pizza_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.CHEESE_PIZZA_SLICE)));
    public static final Supplier<Item> MEAT_PIZZA = registerWithTab("meat_pizza",
            () -> new BlockItem(HHModBlocks.MEAT_PIZZA.get(), basicItem()));
    public static final Supplier<Item> MEAT_PIZZA_SLICE = registerWithTab("meat_pizza_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.MEAT_PIZZA_SLICE)));
    public static final Supplier<Item> VEGGIE_PIZZA = registerWithTab("veggie_pizza",
            () -> new BlockItem(HHModBlocks.VEGGIE_PIZZA.get(), basicItem()));
    public static final Supplier<Item> VEGGIE_PIZZA_SLICE = registerWithTab("veggie_pizza_slice",
            () -> new ConsumableItem(foodItem(HHFoodValues.VEGGIE_PIZZA_SLICE)));

    // Foods
    public static final Supplier<Item> RAW_SAUSAGE = registerWithTab("raw_sausage",
            () -> new ConsumableItem(foodItem(HHFoodValues.RAW_SAUSAGE)));
    public static final Supplier<Item> COOKED_SAUSAGE = registerWithTab("cooked_sausage",
            () -> new ConsumableItem(foodItem(HHFoodValues.COOKED_SAUSAGE)));
    public static final Supplier<Item> RAW_SKEWERED_SAUSAGE = registerWithTab("raw_skewered_sausage",
            () -> new RoastableItem(foodItem(HHFoodValues.RAW_SKEWERED_SAUSAGE).craftRemainder(Items.STICK),
                    HHModItems.SKEWERED_SAUSAGE,
                    10,
                    Component.translatable("tooltip.hearthandharvest.roastable").withStyle(ChatFormatting.GRAY))
    );
    public static final Supplier<Item> SKEWERED_SAUSAGE = registerWithTab("skewered_sausage",
            () -> new ConsumableItem(foodItem(HHFoodValues.SKEWERED_SAUSAGE).craftRemainder(Items.STICK)));
    public static final Supplier<Item> HOT_DOG = registerWithTab("hot_dog",
            () -> new ConsumableItem(foodItem(HHFoodValues.HOT_DOG)));
    public static final Supplier<Item> UNCOOKED_CORN_ON_THE_COB = registerWithTab("uncooked_corn_on_the_cob",
            () -> new RoastableItem(foodItem(HHFoodValues.UNCOOKED_CORN_ON_THE_COB).craftRemainder(Items.STICK),
                    HHModItems.COOKED_CORN_ON_THE_COB,
                    10,
                    Component.translatable("tooltip.hearthandharvest.roastable").withStyle(ChatFormatting.GRAY))
    );
    public static final Supplier<Item> COOKED_CORN_ON_THE_COB = registerWithTab("cooked_corn_on_the_cob",
            () -> new RoastableItem(
                    foodItem(HHFoodValues.COOKED_CORN_ON_THE_COB).craftRemainder(Items.STICK),
                    null,
                    0,
                    Component.translatable("tooltip.hearthandharvest.cooked_corn_on_the_cob").withStyle(ChatFormatting.GOLD))
    );
    public static final Supplier<Item> STREET_CORN = registerWithTab("street_corn",
            () -> new ConsumableItem(foodItem(HHFoodValues.STREET_CORN).stacksTo(1).craftRemainder(Items.STICK)));
    public static final Supplier<Item> TACO = registerWithTab("taco",
            () -> new ConsumableItem(foodItem(HHFoodValues.TACO)));
    public static final Supplier<Item> TAMALE = registerWithTab("tamale",
            () -> new ConsumableItem(foodItem(HHFoodValues.TAMALE)));
    public static final Supplier<Item> PEANUT_BUTTER_AND_JELLY_SANDWICH = registerWithTab("peanut_butter_and_jelly_sandwich",
            () -> new ConsumableItem(foodItem(HHFoodValues.PEANUT_BUTTER_AND_JELLY_SANDWICH)));

    // Meals
    public static final Supplier<Item> CORN_STEW = registerWithTab("corn_stew",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.CORN_STEW)));
    public static final Supplier<Item> MACARONI_AND_CHEESE = registerWithTab("macaroni_and_cheese",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.MACARONI_AND_CHEESE)));
    public static final Supplier<Item> MASHED_POTATOES = registerWithTab("mashed_potatoes",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.MASHED_POTATOES)));
    public static final Supplier<Item> BISCUITS_AND_GRAVY = registerWithTab("biscuits_and_gravy",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.BISCUITS_AND_GRAVY)));
    public static final Supplier<Item> GLAZED_CARROTS = registerWithTab("glazed_carrots",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.GLAZED_CARROTS)));
    public static final Supplier<Item> APPLESAUCE = registerWithTab("applesauce",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.APPLESAUCE)));
    public static final Supplier<Item> HOPS_SALAD = registerWithTab("hops_salad",
            () -> new ConsumableItem(bowlFoodItem(HHFoodValues.HOPS_SALAD), true));

    // Furniture
    public static final Supplier<Item> COUNTER = registerWithBlockTab("counter",
            () -> new BlockItem(HHModBlocks.COUNTER.get(), basicItem()));
    public static final Supplier<Item> PREP_TABLE = registerWithBlockTab("prep_table",
            () -> new BlockItem(HHModBlocks.PREP_TABLE.get(), basicItem()));
    public static final Supplier<Item> DRAWER = registerWithBlockTab("drawer",
            () -> new BlockItem(HHModBlocks.DRAWER.get(), basicItem()));
    public static final Supplier<Item> BASIN = registerWithBlockTab("basin",
            () -> new BlockItem(HHModBlocks.BASIN.get(), basicItem()));

    // Half-Cabinets
    public static final Supplier<Item> OAK_HALF_CABINET = registerWithBlockTab("oak_half_cabinet",
            () -> new BlockItem(HHModBlocks.OAK_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> SPRUCE_HALF_CABINET = registerWithBlockTab("spruce_half_cabinet",
            () -> new BlockItem(HHModBlocks.SPRUCE_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> BIRCH_HALF_CABINET = registerWithBlockTab("birch_half_cabinet",
            () -> new BlockItem(HHModBlocks.BIRCH_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> JUNGLE_HALF_CABINET = registerWithBlockTab("jungle_half_cabinet",
            () -> new BlockItem(HHModBlocks.JUNGLE_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> ACACIA_HALF_CABINET = registerWithBlockTab("acacia_half_cabinet",
            () -> new BlockItem(HHModBlocks.ACACIA_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> DARK_OAK_HALF_CABINET = registerWithBlockTab("dark_oak_half_cabinet",
            () -> new BlockItem(HHModBlocks.DARK_OAK_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> MANGROVE_HALF_CABINET = registerWithBlockTab("mangrove_half_cabinet",
            () -> new BlockItem(HHModBlocks.MANGROVE_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> CHERRY_HALF_CABINET = registerWithBlockTab("cherry_half_cabinet",
            () -> new BlockItem(HHModBlocks.CHERRY_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> BAMBOO_HALF_CABINET = registerWithBlockTab("bamboo_half_cabinet",
            () -> new BlockItem(HHModBlocks.BAMBOO_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> CRIMSON_HALF_CABINET = registerWithBlockTab("crimson_half_cabinet",
            () -> new BlockItem(HHModBlocks.CRIMSON_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> WARPED_HALF_CABINET = registerWithBlockTab("warped_half_cabinet",
            () -> new BlockItem(HHModBlocks.WARPED_HALF_CABINET.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_HALF_CABINET = registerWithBlockTab("cinnamon_half_cabinet",
            () -> new BlockItem(HHModBlocks.CINNAMON_HALF_CABINET.get(), basicItem()));
    // Crabbers Delight Compat
    public static final Supplier<Item> PALM_HALF_CABINET = ModList.get().isLoaded("crabbersdelight")
            ? registerWithBlockTab("palm_half_cabinet",
            () -> new BlockItem(HHModBlocks.PALM_HALF_CABINET.get(), basicItem()))
            : null;

    // Bottle Racks
    public static final Supplier<Item> OAK_BOTTLE_RACK = registerWithBlockTab("oak_bottle_rack",
            () -> new BlockItem(HHModBlocks.OAK_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> SPRUCE_BOTTLE_RACK = registerWithBlockTab("spruce_bottle_rack",
            () -> new BlockItem(HHModBlocks.SPRUCE_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> BIRCH_BOTTLE_RACK = registerWithBlockTab("birch_bottle_rack",
            () -> new BlockItem(HHModBlocks.BIRCH_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> JUNGLE_BOTTLE_RACK = registerWithBlockTab("jungle_bottle_rack",
            () -> new BlockItem(HHModBlocks.JUNGLE_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> ACACIA_BOTTLE_RACK = registerWithBlockTab("acacia_bottle_rack",
            () -> new BlockItem(HHModBlocks.ACACIA_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> DARK_OAK_BOTTLE_RACK = registerWithBlockTab("dark_oak_bottle_rack",
            () -> new BlockItem(HHModBlocks.DARK_OAK_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> MANGROVE_BOTTLE_RACK = registerWithBlockTab("mangrove_bottle_rack",
            () -> new BlockItem(HHModBlocks.MANGROVE_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> CHERRY_BOTTLE_RACK = registerWithBlockTab("cherry_bottle_rack",
            () -> new BlockItem(HHModBlocks.CHERRY_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> BAMBOO_BOTTLE_RACK = registerWithBlockTab("bamboo_bottle_rack",
            () -> new BlockItem(HHModBlocks.BAMBOO_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> CRIMSON_BOTTLE_RACK = registerWithBlockTab("crimson_bottle_rack",
            () -> new BlockItem(HHModBlocks.CRIMSON_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> WARPED_BOTTLE_RACK = registerWithBlockTab("warped_bottle_rack",
            () -> new BlockItem(HHModBlocks.WARPED_BOTTLE_RACK.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_BOTTLE_RACK = registerWithBlockTab("cinnamon_bottle_rack",
            () -> new BlockItem(HHModBlocks.CINNAMON_BOTTLE_RACK.get(), basicItem()));
    // Crabbers Delight Compat
    public static final Supplier<Item> PALM_BOTTLE_RACK = ModList.get().isLoaded("crabbersdelight")
            ? registerWithBlockTab("palm_bottle_rack",
            () -> new BlockItem(HHModBlocks.PALM_BOTTLE_RACK.get(), basicItem()))
            : null;

    // Cinnamon Wood
    public static final Supplier<Item> CINNAMON_LOG = registerWithBlockTab("cinnamon_log",
            () -> new BlockItem(HHModBlocks.CINNAMON_LOG.get(), basicItem()));
    public static final Supplier<Item> STRIPPED_CINNAMON_LOG = registerWithBlockTab("stripped_cinnamon_log",
            () -> new BlockItem(HHModBlocks.STRIPPED_CINNAMON_LOG.get(), basicItem()));
    public static final Supplier<Item> APPLE_LOG = registerWithBlockTab("apple_log",
            () -> new BlockItem(HHModBlocks.APPLE_LOG.get(), basicItem()));
    public static final Supplier<Item> STRIPPED_APPLE_LOG = registerWithBlockTab("stripped_apple_log",
            () -> new BlockItem(HHModBlocks.STRIPPED_APPLE_LOG.get(), basicItem()));
    public static final Supplier<Item> FRUITING_CHERRY_LOG = registerWithBlockTab("fruiting_cherry_log",
            () -> new BlockItem(HHModBlocks.FRUITING_CHERRY_LOG.get(), basicItem()));
    public static final Supplier<Item> STRIPPED_FRUITING_CHERRY_LOG = registerWithBlockTab("stripped_fruiting_cherry_log",
            () -> new BlockItem(HHModBlocks.STRIPPED_FRUITING_CHERRY_LOG.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_PLANKS = registerWithBlockTab("cinnamon_planks",
            () -> new BlockItem(HHModBlocks.CINNAMON_PLANKS.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_STAIRS = registerWithBlockTab("cinnamon_stairs",
            () -> new BlockItem(HHModBlocks.CINNAMON_STAIRS.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_SLAB = registerWithBlockTab("cinnamon_slab",
            () -> new BlockItem(HHModBlocks.CINNAMON_SLAB.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_FENCE = registerWithBlockTab("cinnamon_fence",
            () -> new BlockItem(HHModBlocks.CINNAMON_FENCE.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_FENCE_GATE = registerWithBlockTab("cinnamon_fence_gate",
            () -> new BlockItem(HHModBlocks.CINNAMON_FENCE_GATE.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_DOOR = registerWithBlockTab("cinnamon_door",
            () -> new DoubleHighBlockItem(HHModBlocks.CINNAMON_DOOR.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_TRAPDOOR = registerWithBlockTab("cinnamon_trapdoor",
            () -> new BlockItem(HHModBlocks.CINNAMON_TRAPDOOR.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_BUTTON = registerWithBlockTab("cinnamon_button",
            () -> new BlockItem(HHModBlocks.CINNAMON_BUTTON.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_PRESSURE_PLATE = registerWithBlockTab("cinnamon_pressure_plate",
            () -> new BlockItem(HHModBlocks.CINNAMON_PRESSURE_PLATE.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_CABINET = registerWithBlockTab("cinnamon_cabinet",
            () -> new BlockItem(HHModBlocks.CINNAMON_CABINET.get(), basicItem()));
    public static final Supplier<Item> CINNAMON_SIGN = registerWithTab("cinnamon_sign",
            () -> new SignItem(basicItem().stacksTo(16), HHModBlocks.CINNAMON_SIGN.get(), HHModBlocks.CINNAMON_WALL_SIGN.get()));
    public static final Supplier<Item> CINNAMON_HANGING_SIGN = registerWithTab("cinnamon_hanging_sign",
            () -> new HangingSignItem(HHModBlocks.CINNAMON_HANGING_SIGN.get(), HHModBlocks.CINNAMON_WALL_HANGING_SIGN.get(), basicItem().stacksTo(16)));
    public static final Supplier<Item> CINNAMON_BOAT = registerWithTab("cinnamon_boat",
            () -> new BoatItem(false, HHBoatTypes.CINNAMON.getValue(), basicItem().stacksTo(1)));
    public static final Supplier<Item> CINNAMON_CHEST_BOAT = registerWithTab("cinnamon_chest_boat",
            () -> new BoatItem(true, HHBoatTypes.CINNAMON.getValue(), basicItem().stacksTo(1)));

    // Farm Decor
    public static final Supplier<Item> HAY_RUG = registerWithBlockTab("hay_rug",
            () -> new BlockItem(HHModBlocks.HAY_RUG.get(), basicItem()));
    public static final Supplier<Item> STRAW_RUG = registerWithBlockTab("straw_rug",
            () -> new BlockItem(HHModBlocks.STRAW_RUG.get(), basicItem()));
    public static final Supplier<Item> NEST = registerWithBlockTab("nest",
            () -> new BlockItem(HHModBlocks.NEST.get(), basicItem()));
    public static final Supplier<Item> SCARECROW = registerWithBlockTab("scarecrow",
            () -> new ScarecrowBlockItem(HHModBlocks.SCARECROW.get(), basicItem()));
    public static final Supplier<Item> TRELLIS = registerWithBlockTab("trellis",
            () -> new TrellisBlockItem(HHModBlocks.TRELLIS.get(), TrellisMaterial.STICK, basicItem()));
    public static final Supplier<Item> BAMBOO_TRELLIS = registerWithBlockTab("bamboo_trellis",
            () -> new TrellisBlockItem(HHModBlocks.TRELLIS.get(), TrellisMaterial.BAMBOO, basicItem()));
    public static final Supplier<Item> STRIPPED_BAMBOO_TRELLIS = registerWithBlockTab("stripped_bamboo_trellis",
            () -> new TrellisBlockItem(HHModBlocks.TRELLIS.get(), TrellisMaterial.STRIPPED_BAMBOO, basicItem()));
    public static final Supplier<Item> MULCH = registerWithBlockTab("mulch",
            () -> new BlockItem(HHModBlocks.MULCH.get(), basicItem()));

    // Crates
    public static final Supplier<Item> CRATE = registerWithBlockTab("crate",
            () -> new CrateBlockItem(HHModBlocks.CRATE.get(), basicItem().stacksTo(16)));
    public static final Supplier<Item> APPLE_CRATE = registerWithBlockTab("apple_crate",
            () -> new BlockItem(HHModBlocks.APPLE_CRATE.get(), basicItem()));
    public static final Supplier<Item> GOLDEN_APPLE_CRATE = registerWithBlockTab("golden_apple_crate",
            () -> new BlockItem(HHModBlocks.GOLDEN_APPLE_CRATE.get(), basicItem()));
    public static final Supplier<Item> BLUEBERRY_CRATE = registerWithBlockTab("blueberry_crate",
            () -> new BlockItem(HHModBlocks.BLUEBERRY_CRATE.get(), basicItem()));
    public static final Supplier<Item> RASPBERRY_CRATE = registerWithBlockTab("raspberry_crate",
            () -> new BlockItem(HHModBlocks.RASPBERRY_CRATE.get(), basicItem()));
    public static final Supplier<Item> CHERRY_CRATE = registerWithBlockTab("cherry_crate",
            () -> new BlockItem(HHModBlocks.CHERRY_CRATE.get(), basicItem()));
    public static final Supplier<Item> RED_GRAPE_CRATE = registerWithBlockTab("red_grape_crate",
            () -> new BlockItem(HHModBlocks.RED_GRAPE_CRATE.get(), basicItem()));
    public static final Supplier<Item> GREEN_GRAPE_CRATE = registerWithBlockTab("green_grape_crate",
            () -> new BlockItem(HHModBlocks.GREEN_GRAPE_CRATE.get(), basicItem()));
    public static final Supplier<Item> SWEET_BERRY_CRATE = registerWithBlockTab("sweet_berry_crate",
            () -> new BlockItem(HHModBlocks.SWEET_BERRY_CRATE.get(), basicItem()));
    public static final Supplier<Item> GLOW_BERRY_CRATE = registerWithBlockTab("glow_berry_crate",
            () -> new BlockItem(HHModBlocks.GLOW_BERRY_CRATE.get(), basicItem()));
    public static final Supplier<Item> GLISTERING_MELON_CRATE = registerWithBlockTab("glistering_melon_crate",
            () -> new BlockItem(HHModBlocks.GLISTERING_MELON_CRATE.get(), basicItem()));
    public static final Supplier<Item> CORN_CRATE = registerWithBlockTab("corn_crate",
            () -> new BlockItem(HHModBlocks.CORN_CRATE.get(), basicItem()));
    public static final Supplier<Item> PEANUT_CRATE = registerWithBlockTab("peanut_crate",
            () -> new BlockItem(HHModBlocks.PEANUT_CRATE.get(), basicItem()));
    public static final Supplier<Item> GOLDEN_CARROT_CRATE = registerWithBlockTab("golden_carrot_crate",
            () -> new BlockItem(HHModBlocks.GOLDEN_CARROT_CRATE.get(), basicItem()));
    public static final Supplier<Item> POISONOUS_POTATO_CRATE = registerWithBlockTab("poisonous_potato_crate",
            () -> new BlockItem(HHModBlocks.POISONOUS_POTATO_CRATE.get(), basicItem()));
    public static final Supplier<Item> ROTTEN_TOMATO_CRATE = registerWithBlockTab("rotten_tomato_crate",
            () -> new BlockItem(HHModBlocks.ROTTEN_TOMATO_CRATE.get(), basicItem()));
    public static final Supplier<Item> BROWN_MUSHROOM_CRATE = registerWithBlockTab("brown_mushroom_crate",
            () -> new BlockItem(HHModBlocks.BROWN_MUSHROOM_CRATE.get(), basicItem()));
    public static final Supplier<Item> RED_MUSHROOM_CRATE = registerWithBlockTab("red_mushroom_crate",
            () -> new BlockItem(HHModBlocks.RED_MUSHROOM_CRATE.get(), basicItem()));
    public static final Supplier<Item> CRIMSON_FUNGUS_CRATE = registerWithBlockTab("crimson_fungus_crate",
            () -> new BlockItem(HHModBlocks.CRIMSON_FUNGUS_CRATE.get(), basicItem()));
    public static final Supplier<Item> WARPED_FUNGUS_CRATE = registerWithBlockTab("warped_fungus_crate",
            () -> new BlockItem(HHModBlocks.WARPED_FUNGUS_CRATE.get(), basicItem()));

    // Bags
    public static final Supplier<Item> SALT_BAG = registerWithBlockTab("salt_bag",
            () -> new BlockItem(HHModBlocks.SALT_BAG.get(), basicItem()));
    public static final Supplier<Item> SUGAR_BAG = registerWithBlockTab("sugar_bag",
            () -> new BlockItem(HHModBlocks.SUGAR_BAG.get(), basicItem()));
    public static final Supplier<Item> GROUND_CINNAMON_BAG = registerWithBlockTab("ground_cinnamon_bag",
            () -> new BlockItem(HHModBlocks.GROUND_CINNAMON_BAG.get(), basicItem()));
    public static final Supplier<Item> FLOUR_BAG = registerWithBlockTab("flour_bag",
            () -> new BlockItem(HHModBlocks.FLOUR_BAG.get(), basicItem()));
    public static final Supplier<Item> CORN_KERNEL_BAG = registerWithBlockTab("corn_kernel_bag",
            () -> new BlockItem(HHModBlocks.CORN_KERNEL_BAG.get(), basicItem()));
    public static final Supplier<Item> COCOA_BEAN_BAG = registerWithBlockTab("cocoa_bean_bag",
            () -> new BlockItem(HHModBlocks.COCOA_BEAN_BAG.get(), basicItem()));
    public static final Supplier<Item> HOPS_BAG = registerWithBlockTab("hops_bag",
            () -> new BlockItem(HHModBlocks.HOPS_BAG.get(), basicItem()));
    public static final Supplier<Item> GUNPOWDER_BAG = registerWithBlockTab("gunpowder_bag",
            () -> new BlockItem(HHModBlocks.GUNPOWDER_BAG.get(), basicItem()));
    public static final Supplier<Item> FEATHER_BAG = registerWithBlockTab("feather_bag",
            () -> new BlockItem(HHModBlocks.FEATHER_BAG.get(), basicItem()));
    public static final Supplier<Item> MANURE_BAG = registerWithBlockTab("manure_bag",
            () -> new BlockItem(HHModBlocks.MANURE_BAG.get(), basicItem()));

    // Bundles
    public static final Supplier<Item> COTTON_BALE = registerWithBlockTab("cotton_bale",
            () -> new BlockItem(HHModBlocks.COTTON_BALE.get(), basicItem()));
    public static final Supplier<Item> SPOOL = registerWithBlockTab("spool",
            () -> new BlockItem(HHModBlocks.SPOOL.get(), basicItem()));
    public static final Supplier<Item> ROPE_COIL = registerWithBlockTab("rope_coil",
            () -> new BlockItem(HHModBlocks.ROPE_COIL.get(), basicItem()));
    public static final Supplier<Item> CORN_HUSK_BUNDLE = registerWithBlockTab("corn_husk_bundle",
            () -> new BlockItem(HHModBlocks.CORN_HUSK_BUNDLE.get(), basicItem()));
    public static final Supplier<Item> SUGAR_CANE_BUNDLE = registerWithBlockTab("sugar_cane_bundle",
            () -> new BlockItem(HHModBlocks.SUGAR_CANE_BUNDLE.get(), basicItem()));
    public static final Supplier<Item> STICK_BRUSH = registerWithBlockTab("stick_brush",
            () -> new BlockItem(HHModBlocks.STICK_BRUSH.get(), basicItem()));
    public static final Supplier<Item> CHARCOAL_BLOCK = registerWithBlockTab("charcoal_block",
            () -> new BlockItem(HHModBlocks.CHARCOAL_BLOCK.get(), basicItem()));

    // Salt
    public static final Supplier<Item> SALT_BLOCK = registerWithBlockTab("salt_block",
            () -> new SaltBlockItem(HHModBlocks.SALT_BLOCK.get(), basicItem()));
    public static final Supplier<Item> LIGHTLY_LICKED_SALT_BLOCK = registerWithBlockTab("lightly_licked_salt_block",
            () -> new SaltBlockItem(HHModBlocks.LIGHTLY_LICKED_SALT_BLOCK.get(), basicItem()));
    public static final Supplier<Item> WELL_LICKED_SALT_BLOCK = registerWithBlockTab("well_licked_salt_block",
            () -> new SaltBlockItem(HHModBlocks.WELL_LICKED_SALT_BLOCK.get(), basicItem()));
    public static final Supplier<Item> HEAVILY_LICKED_SALT_BLOCK = registerWithBlockTab("heavily_licked_salt_block",
            () -> new SaltBlockItem(HHModBlocks.HEAVILY_LICKED_SALT_BLOCK.get(), basicItem()));
    public static final Supplier<Item> SALT_STAIRS = registerWithBlockTab("salt_stairs",
            () -> new BlockItem(HHModBlocks.SALT_STAIRS.get(), basicItem()));
    public static final Supplier<Item> SALT_SLAB = registerWithBlockTab("salt_slab",
            () -> new BlockItem(HHModBlocks.SALT_SLAB.get(), basicItem()));
    public static final Supplier<Item> SALT_WALL = registerWithBlockTab("salt_wall",
            () -> new BlockItem(HHModBlocks.SALT_WALL.get(), basicItem()));
    public static final Supplier<Item> POLISHED_SALT_BLOCK = registerWithBlockTab("polished_salt_block",
            () -> new BlockItem(HHModBlocks.POLISHED_SALT_BLOCK.get(), basicItem()));
    public static final Supplier<Item> POLISHED_SALT_STAIRS = registerWithBlockTab("polished_salt_stairs",
            () -> new BlockItem(HHModBlocks.POLISHED_SALT_STAIRS.get(), basicItem()));
    public static final Supplier<Item> POLISHED_SALT_SLAB = registerWithBlockTab("polished_salt_slab",
            () -> new BlockItem(HHModBlocks.POLISHED_SALT_SLAB.get(), basicItem()));
    public static final Supplier<Item> POLISHED_SALT_WALL = registerWithBlockTab("polished_salt_wall",
            () -> new BlockItem(HHModBlocks.POLISHED_SALT_WALL.get(), basicItem()));
    public static final Supplier<Item> SALT_DRIP = registerWithBlockTab("salt_drip",
            () -> new BlockItem(HHModBlocks.SALT_DRIP.get(), basicItem()));
    public static final Supplier<Item> SALT_LAMP = registerWithBlockTab("salt_lamp",
            () -> new BlockItem(HHModBlocks.SALT_LAMP.get(), basicItem()));

    // Manure
    public static final Supplier<Item> MANURE_BLOCK = registerWithBlockTab("manure_block",
            () -> new BlockItem(HHModBlocks.MANURE_BLOCK.get(), basicItem()));
    public static final Supplier<Item> MANURE_BRICK_BLOCK = registerWithBlockTab("manure_bricks",
            () -> new BlockItem(HHModBlocks.MANURE_BRICKS_BLOCK.get(), basicItem()));
    public static final Supplier<Item> MANURE_BRICK_STAIRS = registerWithBlockTab("manure_brick_stairs",
            () -> new BlockItem(HHModBlocks.MANURE_BRICK_STAIRS.get(), basicItem()));
    public static final Supplier<Item> MANURE_BRICK_SLAB = registerWithBlockTab("manure_brick_slab",
            () -> new BlockItem(HHModBlocks.MANURE_BRICK_SLAB.get(), basicItem()));
    public static final Supplier<Item> MANURE_BRICK_WALL = registerWithBlockTab("manure_brick_wall",
            () -> new BlockItem(HHModBlocks.MANURE_BRICK_WALL.get(), basicItem()));
    public static final Supplier<Item> POLISHED_MANURE = registerWithBlockTab("polished_manure",
            () -> new BlockItem(HHModBlocks.POLISHED_MANURE.get(), basicItem()));
    public static final Supplier<Item> POLISHED_MANURE_STAIRS = registerWithBlockTab("polished_manure_stairs",
            () -> new BlockItem(HHModBlocks.POLISHED_MANURE_STAIRS.get(), basicItem()));
    public static final Supplier<Item> POLISHED_MANURE_SLAB = registerWithBlockTab("polished_manure_slab",
            () -> new BlockItem(HHModBlocks.POLISHED_MANURE_SLAB.get(), basicItem()));
    public static final Supplier<Item> POLISHED_MANURE_WALL = registerWithBlockTab("polished_manure_wall",
            () -> new BlockItem(HHModBlocks.POLISHED_MANURE_WALL.get(), basicItem()));
}