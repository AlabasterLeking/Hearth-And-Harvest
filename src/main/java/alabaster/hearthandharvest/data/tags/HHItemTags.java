package alabaster.hearthandharvest.data.tags;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.item.WateringCans;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.tag.HHCommonTags;
import alabaster.hearthandharvest.common.tag.HHCompatibilityTags;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.CommonTags;
import vectorwing.farmersdelight.common.tag.CompatibilityTags;
import vectorwing.farmersdelight.common.tag.ModTags;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class HHItemTags extends ItemTagsProvider {

    public HHItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTagProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, provider, blockTagProvider, HearthAndHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.registerToolTags();
        this.registerBuildingTags();
        this.registerStorageTags();
        this.registerFarmingTags();
        this.registerAnimalTags();
        this.registerDrinkTags();
        tag(Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES).add(HHModItems.PREP_TABLE.get());
        this.registerFoodTags();
        this.registerCompatibilityTags();
    }

    // Tools & enchantability
    private void registerToolTags() {

        tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(HHModItems.FARMERS_HAT.get())
                .add(HHModItems.PITCHFORK.get());

        tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                .add(HHModItems.FARMERS_HAT.get());

        tag(ItemTags.WEAPON_ENCHANTABLE)
                .add(HHModItems.PITCHFORK.get());

        tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
                .add(HHModItems.PITCHFORK.get());

        tag(ItemTags.FIRE_ASPECT_ENCHANTABLE)
                .add(HHModItems.PITCHFORK.get());

        tag(ItemTags.SWORD_ENCHANTABLE)
                .add(HHModItems.PITCHFORK.get());

        tag(ModTags.Items.KNIFE_ENCHANTABLE)
                .remove(HHModTags.CLEAVERS);

        tag(HHModTags.CLEAVERS)
                .add(HHModItems.FLINT_CLEAVER.get())
                .add(HHModItems.IRON_CLEAVER.get())
                .add(HHModItems.DIAMOND_CLEAVER.get())
                .add(HHModItems.GOLDEN_CLEAVER.get())
                .add(HHModItems.NETHERITE_CLEAVER.get());

        tag(ModTags.Items.KNIVES)
                .addTag(HHModTags.CLEAVERS);

        tag(CommonTags.Items.TOOLS_KNIFE)
                .addTag(HHModTags.CLEAVERS);

        tag(HHModTags.WATERING_CANS)
                .add(WateringCans.itemArray());

        tag(Tags.Items.TOOLS)
                .addTag(HHModTags.CLEAVERS)
                .addTag(HHModTags.WATERING_CANS)
                .add(HHModItems.PITCHFORK.get())
                .add(HHModItems.SEED_POUCH.get());

        tag(ItemTags.PIGLIN_LOVED)
                .add(HHModItems.GOLDEN_CLEAVER.get());

    }

    // Building blocks & furniture
    private void registerBuildingTags() {

        tag(HHModTags.BOTTLE_RACK_ITEMS)
                .add(HHModItems.OAK_BOTTLE_RACK.get())
                .add(HHModItems.BIRCH_BOTTLE_RACK.get())
                .add(HHModItems.SPRUCE_BOTTLE_RACK.get())
                .add(HHModItems.JUNGLE_BOTTLE_RACK.get())
                .add(HHModItems.ACACIA_BOTTLE_RACK.get())
                .add(HHModItems.DARK_OAK_BOTTLE_RACK.get())
                .add(HHModItems.MANGROVE_BOTTLE_RACK.get())
                .add(HHModItems.CHERRY_BOTTLE_RACK.get())
                .add(HHModItems.BAMBOO_BOTTLE_RACK.get())
                .add(HHModItems.CRIMSON_BOTTLE_RACK.get())
                .add(HHModItems.WARPED_BOTTLE_RACK.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "palm_bottle_rack"));

        tag(HHModTags.TRELLIS_ITEMS)
                .add(HHModItems.TRELLIS.get())
                .add(HHModItems.BAMBOO_TRELLIS.get())
                .add(HHModItems.STRIPPED_BAMBOO_TRELLIS.get());

        tag(ItemTags.STAIRS)
                .add(HHModItems.SALT_STAIRS.get())
                .add(HHModItems.POLISHED_SALT_STAIRS.get())
                .add(HHModItems.MANURE_BRICK_STAIRS.get())
                .add(HHModItems.POLISHED_MANURE_STAIRS.get());

        tag(ItemTags.SLABS)
                .add(HHModItems.SALT_SLAB.get())
                .add(HHModItems.POLISHED_SALT_SLAB.get())
                .add(HHModItems.MANURE_BRICK_SLAB.get())
                .add(HHModItems.POLISHED_MANURE_SLAB.get());

        tag(ItemTags.WALLS)
                .add(HHModItems.SALT_WALL.get())
                .add(HHModItems.POLISHED_SALT_WALL.get())
                .add(HHModItems.MANURE_BRICK_WALL.get())
                .add(HHModItems.POLISHED_MANURE_WALL.get());

        tag(ModTags.Items.CABINETS_WOODEN)
                .add(HHModItems.OAK_HALF_CABINET.get())
                .add(HHModItems.SPRUCE_HALF_CABINET.get())
                .add(HHModItems.BIRCH_HALF_CABINET.get())
                .add(HHModItems.JUNGLE_HALF_CABINET.get())
                .add(HHModItems.ACACIA_HALF_CABINET.get())
                .add(HHModItems.DARK_OAK_HALF_CABINET.get())
                .add(HHModItems.MANGROVE_HALF_CABINET.get())
                .add(HHModItems.CHERRY_HALF_CABINET.get())
                .add(HHModItems.BAMBOO_HALF_CABINET.get())
                .add(HHModItems.CRIMSON_HALF_CABINET.get())
                .add(HHModItems.WARPED_HALF_CABINET.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "palm_half_cabinet"));

    }

    // Crates, bags & storage blocks
    private void registerStorageTags() {

        tag(Tags.Items.STORAGE_BLOCKS)
                .add(HHModItems.ROTTEN_TOMATO_CRATE.get())
                .add(HHModItems.RASPBERRY_CRATE.get())
                .add(HHModItems.BLUEBERRY_CRATE.get())
                .add(HHModItems.RED_GRAPE_CRATE.get())
                .add(HHModItems.GREEN_GRAPE_CRATE.get())
                .add(HHModItems.CHERRY_CRATE.get())
                .add(HHModItems.PEANUT_CRATE.get())
                .add(HHModItems.CORN_CRATE.get())
                .add(HHModItems.APPLE_CRATE.get())
                .add(HHModItems.GOLDEN_APPLE_CRATE.get())
                .add(HHModItems.GOLDEN_CARROT_CRATE.get())
                .add(HHModItems.GLISTERING_MELON_CRATE.get())
                .add(HHModItems.POISONOUS_POTATO_CRATE.get())
                .add(HHModItems.GLOW_BERRY_CRATE.get())
                .add(HHModItems.SWEET_BERRY_CRATE.get())
                .add(HHModItems.BROWN_MUSHROOM_CRATE.get())
                .add(HHModItems.RED_MUSHROOM_CRATE.get())
                .add(HHModItems.WARPED_FUNGUS_CRATE.get())
                .add(HHModItems.CRIMSON_FUNGUS_CRATE.get())
                .add(HHModItems.GUNPOWDER_BAG.get())
                .add(HHModItems.FLOUR_BAG.get())
                .add(HHModItems.MANURE_BAG.get())
                .add(HHModItems.FEATHER_BAG.get())
                .add(HHModItems.SALT_BAG.get())
                .add(HHModItems.SUGAR_BAG.get())
                .add(HHModItems.COCOA_BEAN_BAG.get())
                .add(HHModItems.COTTON_BALE.get())
                .add(HHModItems.SPOOL.get())
                .add(HHModItems.ROPE_COIL.get())
                .add(HHModItems.CORN_HUSK_BUNDLE.get())
                .add(HHModItems.CORN_KERNEL_BAG.get())
                .add(HHModItems.HOPS_BAG.get())
                .add(HHModItems.CHARCOAL_BLOCK.get())
                .add(HHModItems.STICK_BRUSH.get())
                .add(HHModItems.SUGAR_CANE_BUNDLE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_SALT)
                .add(HHModItems.SALT_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CORN_KERNEL)
                .add(HHModItems.CORN_KERNEL_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_HOPS)
                .add(HHModItems.HOPS_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CORN_HUSK)
                .add(HHModItems.CORN_HUSK_BUNDLE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_ROPE)
                .add(HHModItems.ROPE_COIL.get());

        tag(HHModTags.CRATEABLE_ITEMS)
                .add(Items.EGG)
                .add(Items.TURTLE_EGG)
                .addOptional(ResourceLocation.withDefaultNamespace("blue_egg"))
                .addOptional(ResourceLocation.withDefaultNamespace("brown_egg"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("environmental", "duck_egg"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "turkey_egg"));

        tag(Tags.Items.EGGS)
                .addOptional(ResourceLocation.withDefaultNamespace("blue_egg"))
                .addOptional(ResourceLocation.withDefaultNamespace("brown_egg"));

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_APPLE)
                .add(HHModItems.APPLE_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GOLDEN_APPLE)
                .add(HHModItems.GOLDEN_APPLE_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GOLDEN_CARROT)
                .add(HHModItems.GOLDEN_CARROT_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GLISTERING_MELON)
                .add(HHModItems.GLISTERING_MELON_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_POISONOUS_POTATO)
                .add(HHModItems.POISONOUS_POTATO_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_ROTTEN_TOMATO)
                .add(HHModItems.ROTTEN_TOMATO_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GLOW_BERRY)
                .add(HHModItems.GLOW_BERRY_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_SWEET_BERRY)
                .add(HHModItems.SWEET_BERRY_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_SUGAR)
                .add(HHModItems.SUGAR_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GROUND_CINNAMON)
                .add(HHModItems.GROUND_CINNAMON_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_COCOA_BEAN)
                .add(HHModItems.COCOA_BEAN_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GUNPOWDER)
                .add(HHModItems.GUNPOWDER_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_FLOUR)
                .add(HHModItems.FLOUR_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_MANURE)
                .add(HHModItems.MANURE_BAG.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_STRING)
                .add(HHModItems.SPOOL.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_BROWN_MUSHROOM)
                .add(HHModItems.BROWN_MUSHROOM_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_RED_MUSHROOM)
                .add(HHModItems.RED_MUSHROOM_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CRIMSON_FUNGUS)
                .add(HHModItems.CRIMSON_FUNGUS_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_WARPED_FUNGUS)
                .add(HHModItems.WARPED_FUNGUS_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_BLUEBERRY)
                .add(HHModItems.BLUEBERRY_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_RASPBERRY)
                .add(HHModItems.RASPBERRY_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_GRAPE)
                .add(HHModItems.GREEN_GRAPE_CRATE.get())
                .add(HHModItems.RED_GRAPE_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CHERRY)
                .add(HHModItems.CHERRY_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_PEANUT)
                .add(HHModItems.PEANUT_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_COTTON)
                .add(HHModItems.COTTON_BALE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CORN)
                .add(HHModItems.CORN_CRATE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_CHARCOAL)
                .add(HHModItems.CHARCOAL_BLOCK.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_STICK)
                .add(HHModItems.STICK_BRUSH.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_SUGAR_CANE)
                .add(HHModItems.SUGAR_CANE_BUNDLE.get());

        tag(HHCommonTags.STORAGE_BLOCKS_ITEM_FEATHER)
                .add(HHModItems.FEATHER_BAG.get());

    }

    // Crops, seeds & farming inputs
    private void registerFarmingTags() {

        tag(HHCommonTags.SEEDS_COTTON)
                .add(HHModItems.COTTON_SEEDS.get());

        tag(ModTags.Items.WILD_CROPS)
                .add(HHModItems.WILD_COTTON.get())
                .add(HHModItems.WILD_PEANUTS.get())
                .add(HHModItems.WILD_GREEN_GRAPES.get())
                .add(HHModItems.WILD_RED_GRAPES.get())
                .add(HHModItems.WILD_HOPS.get());

        tag(HHCommonTags.FIBERS)
                .add(HHModItems.CORN_HUSK.get());

        tag(Tags.Items.SEEDS)
                .add(HHModItems.COTTON_SEEDS.get())
                .add(HHModItems.SUNFLOWER_SEEDS.get())
                .add(HHModItems.CORN_KERNELS.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "blueberry_pips"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "raspberry_pips"));

        tag(HHCommonTags.SEEDS_BLUEBERRY)
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID,"blueberry_pips"));

        tag(HHCommonTags.SEEDS_RASPBERRY)
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID,"raspberry_pips"));

        tag(HHCommonTags.MANURE)
                .add(HHModItems.MANURE.get());

        tag(Tags.Items.BRICKS)
                .add(HHModItems.MANURE_BRICK.get());

        tag(HHModTags.BONEMEAL_SUBSTITUTES)
                .add(Items.BONE_MEAL)
                .add(HHModItems.MANURE.get());

        tag(HHCommonTags.DUSTS_SALT)
                .add(HHModItems.SALT.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "salt"));

        tag(HHCommonTags.SALTS)
                .addTag(HHCommonTags.DUSTS_SALT);

        tag(HHCommonTags.DUSTS_CINNAMON)
                .add(HHModItems.GROUND_CINNAMON.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "cinnamon"));

        tag(HHCommonTags.CINNAMON_STICKS)
                .add(HHModItems.CINNAMON_STICK.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("neapolitan", "cinnamon_sticks"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "cinnamon"));

        tag(HHCommonTags.FLOURS)
                .addTag(HHCommonTags.FLOURS_WHEAT)
                .addTag(HHCommonTags.FLOURS_CORN);

        tag(HHCommonTags.FLOURS_WHEAT)
                .add(HHModItems.FLOUR.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "flour"));

        tag(HHCommonTags.FLOUR)
                .addTag(HHCommonTags.FLOURS_WHEAT);

        tag(HHCommonTags.FLOURS_CORN)
                .add(HHModItems.CORN_MEAL.get())
                .addOptionalTag(HHCommonTags.CORN_MEAL);

        tag(HHCommonTags.CORN_MEAL)
                .add(HHModItems.CORN_MEAL.get());

        tag(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                .add(HHModItems.COTTON_SEEDS.get())
                .add(HHModItems.CORN_KERNELS.get())
                .add(HHModItems.PEANUT.get());

        tag(HHModTags.VILLAGER_PICKS_UP)
                .add(HHModItems.COTTON.get())
                .add(HHModItems.CORN.get())
                .add(HHModItems.CORN_HUSK.get());

        tag(Tags.Items.CROPS)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.CHERRY.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get())
                .add(HHModItems.HOPS.get())
                .add(HHModItems.PEANUT.get())
                .add(HHModItems.COTTON.get())
                .add(HHModItems.CORN.get());

        tag(HHModTags.CORN_THINNING_TOOLS)
                .add(HHModItems.PITCHFORK.get());

        tag(HHModTags.TRELLIS_PLANTABLE)
                .add(Items.ROSE_BUSH)
                .add(Items.VINE)
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get())
                .add(HHModItems.HOPS.get());

        tag(ItemTags.SMALL_FLOWERS)
                .add(HHModItems.WILD_PEANUTS.get())
                .add(HHModItems.WILD_COTTON.get())
                .add(HHModItems.WILD_GREEN_GRAPES.get())
                .add(HHModItems.WILD_RED_GRAPES.get())
                .add(HHModItems.WILD_HOPS.get())
                .add(HHModItems.YELLOW_MUM.get())
                .add(HHModItems.ORANGE_MUM.get())
                .add(HHModItems.RED_MUM.get())
                .add(HHModItems.BLUE_MUM.get())
                .add(HHModItems.LIGHT_BLUE_MUM.get())
                .add(HHModItems.PURPLE_MUM.get())
                .add(HHModItems.PINK_MUM.get())
                .add(HHModItems.WHITE_MUM.get());

        tag(ItemTags.SAPLINGS).add(HHModItems.CINNAMON_SAPLING.get());
        tag(ItemTags.LEAVES).add(HHModItems.CINNAMON_LEAVES.get());
        tag(ItemTags.LOGS_THAT_BURN).add(HHModItems.CINNAMON_LOG.get(), HHModItems.STRIPPED_CINNAMON_LOG.get());
        tag(Tags.Items.STRIPPED_LOGS).add(HHModItems.STRIPPED_CINNAMON_LOG.get());
        tag(HHModTags.CINNAMON_LOG_ITEMS).add(HHModItems.CINNAMON_LOG.get(), HHModItems.STRIPPED_CINNAMON_LOG.get());

        tag(ItemTags.SAPLINGS).add(HHModItems.APPLE_SAPLING.get(), HHModItems.FRUITING_CHERRY_SAPLING.get());
        tag(ItemTags.LEAVES).add(HHModItems.APPLE_LEAVES.get(), HHModItems.FRUITING_CHERRY_LEAVES.get());
        tag(ItemTags.LOGS_THAT_BURN).add(HHModItems.APPLE_LOG.get(), HHModItems.STRIPPED_APPLE_LOG.get(), HHModItems.FRUITING_CHERRY_LOG.get(), HHModItems.STRIPPED_FRUITING_CHERRY_LOG.get());
        tag(Tags.Items.STRIPPED_LOGS).add(HHModItems.STRIPPED_APPLE_LOG.get(), HHModItems.STRIPPED_FRUITING_CHERRY_LOG.get());
        tag(ItemTags.PLANKS).add(HHModItems.CINNAMON_PLANKS.get());
        tag(ItemTags.WOODEN_STAIRS).add(HHModItems.CINNAMON_STAIRS.get());
        tag(ItemTags.WOODEN_SLABS).add(HHModItems.CINNAMON_SLAB.get());
        tag(ItemTags.WOODEN_FENCES).add(HHModItems.CINNAMON_FENCE.get());
        tag(ItemTags.FENCE_GATES).add(HHModItems.CINNAMON_FENCE_GATE.get());
        tag(ItemTags.WOODEN_DOORS).add(HHModItems.CINNAMON_DOOR.get());
        tag(ItemTags.WOODEN_TRAPDOORS).add(HHModItems.CINNAMON_TRAPDOOR.get());
        tag(ItemTags.WOODEN_BUTTONS).add(HHModItems.CINNAMON_BUTTON.get());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(HHModItems.CINNAMON_PRESSURE_PLATE.get());
        tag(ItemTags.SIGNS).add(HHModItems.CINNAMON_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(HHModItems.CINNAMON_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(HHModItems.CINNAMON_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(HHModItems.CINNAMON_CHEST_BOAT.get());
        tag(Tags.Items.FENCES_WOODEN).add(HHModItems.CINNAMON_FENCE.get());
        tag(Tags.Items.FENCE_GATES_WOODEN).add(HHModItems.CINNAMON_FENCE_GATE.get());
        tag(ModTags.Items.CABINETS_WOODEN).add(HHModItems.CINNAMON_CABINET.get(), HHModItems.CINNAMON_HALF_CABINET.get());
        tag(HHModTags.BOTTLE_RACK_ITEMS).add(HHModItems.CINNAMON_BOTTLE_RACK.get());

        tag(HHCommonTags.FRUITS_BLUEBERRY)
                .add(HHModItems.BLUEBERRIES.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "blueberry"));

        tag(HHCommonTags.FRUITS_RASPBERRY)
                .add(HHModItems.RASPBERRY.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "raspberry"));

        tag(HHCommonTags.FRUITS_GRAPE)
                .addTag(HHModTags.RED_GRAPES)
                .addTag(HHModTags.GREEN_GRAPES);

        tag(HHModTags.RED_GRAPES)
                .add(HHModItems.RED_GRAPES.get())
                .addOptionalTag(HHCompatibilityTags.VINERY_RED_GRAPE)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "grape"));

        tag(HHModTags.GREEN_GRAPES)
                .add(HHModItems.GREEN_GRAPES.get())
                .addOptionalTag(HHCompatibilityTags.VINERY_WHITE_GRAPE);

        tag(HHCompatibilityTags.VINERY_RED_GRAPEJUICE)
                .add(HHModItems.RED_GRAPE_JUICE.get());

        tag(HHCompatibilityTags.VINERY_WHITE_GRAPEJUICE)
                .add(HHModItems.GREEN_GRAPE_JUICE.get());

        tag(HHCommonTags.FOODS_PLUM)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "plum"));

        tag(HHCommonTags.FOODS_MULBERRY)
                .addOptional(ResourceLocation.fromNamespaceAndPath("upgrade_aquatic", "mulberry"));

        tag(HHCommonTags.FOODS_CURRANT)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "currant"));

        tag(HHCommonTags.FOODS_ORANGE)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "orange"));

        tag(HHModTags.ORANGES)
                .addOptionalTag(HHCommonTags.FOODS_ORANGE)
                .addOptional(ResourceLocation.fromNamespaceAndPath("atmospheric", "blood_orange"));

        tag(HHModTags.FOUL_BERRIES)
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "foul_berries"));

        tag(HHCommonTags.FOODS_STRAWBERRY)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "strawberry"));

        tag(HHCommonTags.FOODS_BANANA)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "banana"));

        tag(HHCommonTags.CROPS_BULLET_PEPPER)
                .addOptional(ResourceLocation.fromNamespaceAndPath("mynethersdelight", "bullet_pepper"));

        tag(HHCommonTags.FRUITS_CHERRY)
                .add(HHModItems.CHERRY.get())
                .addOptionalTag(HHCommonTags.FOODS_CHERRY)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "cherry"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("vinery", "cherry"));

        tag(HHCommonTags.FOODS_CHERRY)
                .add(HHModItems.CHERRY.get());

        tag(HHCommonTags.VEGETABLES_CORN)
                .add(HHModItems.CORN.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("extradelight", "corn_on_cob"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "corn"));

        tag(HHCommonTags.CROPS_PEANUT)
                .add(HHModItems.PEANUT.get());

        tag(HHCommonTags.CROPS_PEANUT_SHELLED)
                .add(HHModItems.PEANUT.get());

        tag(HHCommonTags.CROPS_HOPS)
                .add(HHModItems.HOPS.get());

        tag(CommonTags.Items.FOODS_LEAFY_GREEN)
                .add(HHModItems.HOPS.get());

        tag(HHCommonTags.CROPS_COTTON)
                .add(HHModItems.COTTON.get());

        tag(HHCommonTags.CROPS_CORN)
                .add(HHModItems.CORN.get());

        tag(HHCommonTags.CROPS_GRAIN)
                .add(HHModItems.CORN.get());

        tag(HHCommonTags.SEEDS_CORN)
                .add(HHModItems.CORN_KERNELS.get());

    }

    // Animal foods, tempt items & crows
    private void registerAnimalTags() {

        tag(ItemTags.HORSE_TEMPT_ITEMS)
                .add(HHModItems.SUGAR_CUBES.get())
                .add(HHModItems.UNIVERSAL_FEED.get());

        tag(ItemTags.LLAMA_TEMPT_ITEMS)
                .add(HHModItems.UNIVERSAL_FEED.get());

        tag(Tags.Items.ANIMAL_FOODS)
                .add(HHModItems.UNIVERSAL_FEED.get())
                .add(HHModItems.CORN.get())
                .add(HHModItems.CORN_KERNELS.get());

        tag(ItemTags.COW_FOOD)
                .add(HHModItems.CORN.get())
                .add(HHModItems.HOPS.get());

        tag(ItemTags.GOAT_FOOD)
                .add(HHModItems.CORN.get())
                .add(HHModItems.HOPS.get());

        tag(ItemTags.HORSE_FOOD)
                .add(HHModItems.CORN.get())
                .add(HHModItems.HOPS.get());

        tag(ItemTags.LLAMA_FOOD)
                .add(HHModItems.CORN.get());

        tag(ItemTags.SHEEP_FOOD)
                .add(HHModItems.CORN.get());

        tag(ItemTags.PIG_FOOD)
                .add(HHModItems.CORN.get());

        tag(ItemTags.CHICKEN_FOOD)
                .add(HHModItems.CORN_KERNELS.get());

        tag(ItemTags.PARROT_FOOD)
                .add(HHModItems.CORN_KERNELS.get());

        tag(ItemTags.FOX_FOOD)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.RASPBERRY.get());

        tag(HHModTags.CROW_FOOD)
                .add(HHModItems.CORN_KERNELS.get());

        tag(HHModTags.CROW_TEMPT_ITEMS)
                .add(HHModItems.CORN_KERNELS.get());

        tag(HHModTags.CROW_SHINY_ITEMS)
                .addTag(Tags.Items.GEMS)
                .addTag(Tags.Items.INGOTS)
                .addTag(Tags.Items.NUGGETS)
                .addTag(Tags.Items.ORES)
                .addTag(Tags.Items.ARMORS)
                .addTag(Tags.Items.TOOLS)
                .add(Items.ENCHANTED_BOOK)
                .add(Items.GLOWSTONE)
                .add(Items.GLOWSTONE_DUST)
                .add(Items.ENDER_PEARL)
                .add(Items.ENDER_EYE);

    }

    // Bottles & drinks
    private void registerDrinkTags() {

        tag(HHModTags.SHORT_BOTTLES)
                .add(Items.GLASS_BOTTLE)
                .add(Items.POTION)
                .add(Items.SPLASH_POTION)
                .add(Items.LINGERING_POTION)
                .add(Items.DRAGON_BREATH)
                .add(Items.EXPERIENCE_BOTTLE)
                .add(Items.OMINOUS_BOTTLE)
                .add(ModItems.MILK_BOTTLE.get())
                .add(Items.HONEY_BOTTLE)
                .add(HHModItems.COOKING_OIL.get())
                .add(HHModItems.SYRUP_BOTTLE.get())
                .add(HHModItems.CHOCOLATE_MILK_BOTTLE.get())
                .add(HHModItems.GOAT_MILK_BOTTLE.get())
                .add(HHModItems.BRINE_BOTTLE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("neapolitan", "milk_bottle"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("neapolitan", "strawberry_banana_smoothie"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "syrup_bottle"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("upgrade_aquatic", "mulberry_jam_bottle"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("atmospheric", "aloe_gel_bottle"));

        tag(HHModTags.TALL_BOTTLES)
                .add(HHModItems.BLUEBERRY_WINE.get())
                .add(HHModItems.CHERRY_WINE.get())
                .add(HHModItems.GREEN_GRAPE_WINE.get())
                .add(HHModItems.MEAD.get())
                .add(HHModItems.ROOT_BEER.get())
                .add(HHModItems.BEER.get())
                .add(HHModItems.HARD_CIDER.get())
                .add(HHModItems.RASPBERRY_WINE.get())
                .add(HHModItems.RED_GRAPE_WINE.get())
                .add(HHModItems.SWEET_BERRY_WINE.get())
                .add(HHModItems.GLOW_BERRY_WINE.get())
                .add(HHModItems.MELON_WINE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "plum_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "mulberry_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "currant_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "orange_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "strawberry_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "passion_fruit_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "dragon_fruit_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "foul_berry_wine"));

        tag(HHModTags.BOTTLES)
                .addTag(HHModTags.SHORT_BOTTLES)
                .addTag(HHModTags.TALL_BOTTLES);

        tag(Tags.Items.DRINKS_MILK)
                .add(HHModItems.GOAT_MILK_BOTTLE.get());

        tag(HHCommonTags.DRINKS_SYRUP)
                .add(HHModItems.SYRUP_BOTTLE.get());

        tag(Tags.Items.DRINKS)
                .add(HHModItems.CHOCOLATE_MILK_BOTTLE.get())
                .add(HHModItems.EGGNOG.get())
                .addTag(HHCommonTags.DRINKS_ALCOHOL);

        tag(Tags.Items.DRINKS_JUICE)
                .add(ModItems.MELON_JUICE.get())
                .add(HHModItems.BLUEBERRY_JUICE.get())
                .add(HHModItems.RASPBERRY_JUICE.get())
                .add(HHModItems.GREEN_GRAPE_JUICE.get())
                .add(HHModItems.RED_GRAPE_JUICE.get())
                .add(HHModItems.CHERRY_JUICE.get())
                .add(HHModItems.GLOW_BERRY_JUICE.get())
                .add(HHModItems.SWEET_BERRY_JUICE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "plum_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "mulberry_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "currant_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "orange_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "strawberry_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "passion_fruit_juice"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "dragon_fruit_juice"));

        tag(HHCommonTags.DRINKS_ALCOHOL)
                .add(HHModItems.MULLED_WINE.get())
                .add(HHModItems.MULLED_CIDER.get())
                .add(HHModItems.BLUEBERRY_WINE.get())
                .add(HHModItems.RASPBERRY_WINE.get())
                .add(HHModItems.GREEN_GRAPE_WINE.get())
                .add(HHModItems.RED_GRAPE_WINE.get())
                .add(HHModItems.CHERRY_WINE.get())
                .add(HHModItems.SWEET_BERRY_WINE.get())
                .add(HHModItems.GLOW_BERRY_WINE.get())
                .add(HHModItems.MELON_WINE.get())
                .add(HHModItems.MEAD.get())
                .add(HHModItems.ROOT_BEER.get())
                .add(HHModItems.BEER.get())
                .add(HHModItems.HARD_CIDER.get())
                .add(HHModItems.MOONSHINE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "plum_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "mulberry_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "currant_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "orange_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "strawberry_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "passion_fruit_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "dragon_fruit_wine"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("hearthandharvest", "foul_berry_wine"));

    }

    // Foods, jams & cheese
    private void registerFoodTags() {

        tag(HHCommonTags.BUTTER)
                .add(HHModItems.BUTTER.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "butter"));

        tag(HHCommonTags.BUTTERS)
                .addTag(HHCommonTags.BUTTER);

        tag(HHCommonTags.FOODS_CARAMEL)
                .add(HHModItems.CARAMEL.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "caramel"));

        tag(HHCommonTags.CARAMEL)
                .add(HHModItems.CARAMEL.get());

        tag(HHCommonTags.FOODS_COTTON_CANDY)
                .add(HHModItems.COTTON_CANDY.get());

        tag(HHCommonTags.FOODS_CHOCOLATE)
                .add(HHModItems.CHOCOLATE_BAR.get())
                .addOptionalTag(HHCommonTags.CHOCOLATE_BARS)
                .addOptionalTag(HHCommonTags.FOODS_CHOCOLATE_BAR)
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "chocolate"));

        tag(HHCommonTags.CHOCOLATES)
                .add(HHModItems.CHOCOLATE_BAR.get());

        tag(HHCommonTags.FOODS_CHOCOLATE_BAR)
                .add(HHModItems.CHOCOLATE_BAR.get());

        tag(HHCommonTags.CHOCOLATE_MILK_BARS)
                .add(HHModItems.CHOCOLATE_BAR.get());

        tag(HHCommonTags.FOODS_RAISIN)
                .add(HHModItems.RAISINS.get());

        tag(HHCommonTags.FOODS_POPCORN)
                .add(HHModItems.POPCORN.get());

        tag(Tags.Items.FOODS_COOKIE)
                .add(HHModItems.MAPLE_COOKIE.get())
                .add(HHModItems.RAISIN_COOKIE.get())
                .add(HHModItems.PEANUT_BUTTER_COOKIE.get());

        tag(Tags.Items.FOODS_BREAD)
                .add(HHModItems.CORN_BREAD.get())
                .add(HHModItems.TORTILLA.get());

        tag(Tags.Items.FOODS_FOOD_POISONING)
                .add(HHModItems.CHARRED_MARSHMALLOW_STICK.get());

        tag(HHCommonTags.FOODS_NUT)
                .add(HHModItems.PEANUT.get());

        tag(HHCommonTags.SAUSAGES_RAW)
                .add(HHModItems.RAW_SAUSAGE.get());

        tag(HHCommonTags.FOODS_RAW_SAUSAGE)
                .add(HHModItems.RAW_SAUSAGE.get());

        tag(HHCommonTags.SAUSAGES_COOKED)
                .add(HHModItems.COOKED_SAUSAGE.get());

        tag(Tags.Items.FOODS_RAW_MEAT)
                .add(HHModItems.RAW_SAUSAGE.get())
                .add(HHModItems.RAW_SKEWERED_SAUSAGE.get());

        tag(Tags.Items.FOODS_COOKED_MEAT)
                .add(HHModItems.COOKED_SAUSAGE.get())
                .add(HHModItems.SKEWERED_SAUSAGE.get())
                .add(HHModItems.JERKY.get());

        tag(ItemTags.MEAT)
                .add(HHModItems.RAW_SAUSAGE.get())
                .add(HHModItems.RAW_SKEWERED_SAUSAGE.get())
                .add(HHModItems.COOKED_SAUSAGE.get())
                .add(HHModItems.SKEWERED_SAUSAGE.get())
                .add(HHModItems.JERKY.get());

        tag(Tags.Items.BUCKETS)
                .add(HHModItems.SAP_BUCKET.get())
                .add(HHModItems.BRINE_BUCKET.get());

        tag(HHCommonTags.BUCKETS_SAP)
                .add(HHModItems.SAP_BUCKET.get());

        tag(ModTags.Items.PIES)
                .add(HHModItems.BLUEBERRY_PIE.get())
                .add(HHModItems.CHERRY_PIE.get())
                .add(HHModItems.RASPBERRY_PIE.get())
                .add(HHModItems.GRAPE_PIE.get())
                .add(HHModItems.PEANUT_BUTTER_PIE.get())
                .add(HHModItems.CHICKEN_POT_PIE.get());

        tag(HHModTags.JAMS)
                .add(HHModItems.GRAPE_JAM.get())
                .add(HHModItems.CHERRY_JAM.get())
                .add(HHModItems.RASPBERRY_JAM.get())
                .add(HHModItems.BLUEBERRY_JAM.get())
                .add(HHModItems.APPLE_JAM.get())
                .add(HHModItems.GLOW_BERRY_JAM.get())
                .add(HHModItems.SWEET_BERRY_JAM.get())
                .add(HHModItems.MELON_JAM.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "plum_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "currant_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "orange_marmalade"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "strawberry_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "passion_fruit_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "dragon_fruit_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "banana_jam"));

        tag(HHModTags.CHEESE_SLICES)
                .add(HHModItems.CHEESE_SLICE.get())
                .add(HHModItems.GOAT_CHEESE_SLICE.get());

        tag(HHCommonTags.FOODS_CHEESE)
                .add(HHModItems.CHEESE_SLICE.get())
                .add(HHModItems.GOAT_CHEESE_SLICE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "cheese"));

        tag(HHCommonTags.CHEESES)
                .addTag(HHCommonTags.FOODS_CHEESE);

        tag(HHCommonTags.FOODS_GOAT_CHEESE)
                .add(HHModItems.GOAT_CHEESE_SLICE.get());

        tag(Tags.Items.FOODS_BERRY)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.CHERRY.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get());

        tag(Tags.Items.FOODS_FRUIT)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.CHERRY.get())
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get());

        tag(Tags.Items.FEATHERS)
                .add(HHModItems.CROW_FEATHER.get());

        tag(Tags.Items.FOODS_SOUP)
                .add(HHModItems.CORN_STEW.get());

        tag(Tags.Items.FOODS_EDIBLE_WHEN_PLACED)
                .add(HHModItems.WAFFLE.get())
                .add(HHModItems.PANCAKE.get())
                .add(HHModItems.BLUEBERRY_PIE.get())
                .add(HHModItems.CHERRY_PIE.get())
                .add(HHModItems.RASPBERRY_PIE.get())
                .add(HHModItems.GRAPE_PIE.get())
                .add(HHModItems.PEANUT_BUTTER_PIE.get())
                .add(HHModItems.CHICKEN_POT_PIE.get())
                .add(HHModItems.CARROT_CAKE.get())
                .add(HHModItems.CHOCOLATE_CAKE.get())
                .add(HHModItems.PIZZA.get())
                .add(HHModItems.MEAT_PIZZA.get())
                .add(HHModItems.VEGGIE_PIZZA.get())
                .add(HHModItems.CHEESE_PIZZA.get());

        tag(Tags.Items.FOODS_PIE)
                .add(HHModItems.BLUEBERRY_PIE.get())
                .add(HHModItems.CHERRY_PIE.get())
                .add(HHModItems.RASPBERRY_PIE.get())
                .add(HHModItems.GRAPE_PIE.get())
                .add(HHModItems.PEANUT_BUTTER_PIE.get())
                .add(HHModItems.CHICKEN_POT_PIE.get());

        tag(Tags.Items.FOODS)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.CHERRY.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get())
                .add(HHModItems.PEANUT.get())
                .add(HHModItems.CORN.get())
                .add(HHModItems.BLUEBERRY_JAM.get())
                .add(HHModItems.CHERRY_JAM.get())
                .add(HHModItems.GRAPE_JAM.get())
                .add(HHModItems.APPLE_JAM.get())
                .add(HHModItems.SWEET_BERRY_JAM.get())
                .add(HHModItems.GLOW_BERRY_JAM.get())
                .add(HHModItems.MELON_JAM.get())
                .add(HHModItems.PEANUT_BUTTER.get())
                .add(HHModItems.PICKLED_BEETROOTS.get())
                .add(HHModItems.PICKLED_CABBAGE.get())
                .add(HHModItems.PICKLED_CARROTS.get())
                .add(HHModItems.PICKLED_ONIONS.get())
                .add(HHModItems.PICKLED_POTATOES.get())
                .add(HHModItems.CARAMEL.get())
                .add(HHModItems.CARAMEL_APPLE.get())
                .add(HHModItems.CHOCOLATE_BAR.get())
                .add(HHModItems.COTTON_CANDY.get())
                .add(HHModItems.BLUEBERRY_MUFFIN.get())
                .add(HHModItems.PEANUT_BUTTER_COOKIE.get())
                .add(HHModItems.TRAIL_MIX.get())
                .add(HHModItems.ROASTED_PEANUTS.get())
                .add(HHModItems.MARSHMALLOW_STICK.get())
                .add(HHModItems.ROASTED_MARSHMALLOW_STICK.get())
                .add(HHModItems.CHARRED_MARSHMALLOW_STICK.get())
                .add(HHModItems.SMORE.get())
                .add(HHModItems.BLUEBERRY_PIE.get())
                .add(HHModItems.BLUEBERRY_PIE_SLICE.get())
                .add(HHModItems.CHERRY_PIE.get())
                .add(HHModItems.CHERRY_PIE_SLICE.get())
                .add(HHModItems.RASPBERRY_PIE.get())
                .add(HHModItems.RASPBERRY_PIE_SLICE.get())
                .add(HHModItems.GRAPE_PIE.get())
                .add(HHModItems.GRAPE_PIE_SLICE.get())
                .add(HHModItems.PEANUT_BUTTER_PIE.get())
                .add(HHModItems.PEANUT_BUTTER_PIE_SLICE.get())
                .add(HHModItems.CHICKEN_POT_PIE.get())
                .add(HHModItems.CHICKEN_POT_PIE_SLICE.get())
                .add(HHModItems.CARROT_CAKE.get())
                .add(HHModItems.CARROT_CAKE_SLICE.get())
                .add(HHModItems.CHOCOLATE_CAKE.get())
                .add(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .add(HHModItems.PIZZA.get())
                .add(HHModItems.PIZZA_SLICE.get())
                .add(HHModItems.MEAT_PIZZA.get())
                .add(HHModItems.MEAT_PIZZA_SLICE.get())
                .add(HHModItems.VEGGIE_PIZZA.get())
                .add(HHModItems.VEGGIE_PIZZA_SLICE.get())
                .add(HHModItems.CHEESE_PIZZA.get())
                .add(HHModItems.CHEESE_PIZZA_SLICE.get())
                .add(HHModItems.CHEESE_SLICE.get())
                .add(HHModItems.GOAT_CHEESE_SLICE.get())
                .add(HHModItems.RAW_SAUSAGE.get())
                .add(HHModItems.COOKED_SAUSAGE.get())
                .add(HHModItems.RAW_SKEWERED_SAUSAGE.get())
                .add(HHModItems.SKEWERED_SAUSAGE.get())
                .add(HHModItems.HOT_DOG.get())
                .add(HHModItems.JERKY.get())
                .add(HHModItems.RAISINS.get())
                .add(HHModItems.SUNFLOWER_SEEDS.get())
                .add(HHModItems.POPCORN.get())
                .add(HHModItems.UNCOOKED_CORN_ON_THE_COB.get())
                .add(HHModItems.COOKED_CORN_ON_THE_COB.get())
                .add(HHModItems.TORTILLA.get())
                .add(HHModItems.TACO.get())
                .add(HHModItems.CIDER_DONUT.get())
                .add(HHModItems.CANDY_CORN.get())
                .add(HHModItems.CORN_BREAD.get())
                .add(HHModItems.CORN_STEW.get())
                .add(HHModItems.TAMALE.get())
                .add(HHModItems.STREET_CORN.get())
                .add(HHModItems.MACARONI_AND_CHEESE.get())
                .add(HHModItems.MASHED_POTATOES.get())
                .add(HHModItems.PEANUT_BUTTER_AND_JELLY_SANDWICH.get())
                .add(HHModItems.WAFFLE.get())
                .add(HHModItems.PANCAKE.get())
                .add(HHModItems.BISCUITS_AND_GRAVY.get())
                .add(HHModItems.GLAZED_CARROTS.get())
                .add(HHModItems.RASPBERRY_SCONE.get())
                .add(HHModItems.MAPLE_COOKIE.get())
                .add(HHModItems.BAKED_APPLE.get())
                .add(HHModItems.CINNAMON_ROLL.get())
                .add(HHModItems.APPLESAUCE.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "plum_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "currant_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "orange_marmalade"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "strawberry_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "passion_fruit_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "dragon_fruit_jam"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "banana_jam"));

    }

    // Cross-mod compatibility
    private void registerCompatibilityTags() {

        tag(HHCompatibilityTags.SUPPLEMENTARIES_JAR_COOKIES)
                .add(HHModItems.CARAMEL_APPLE.get())
                .add(HHModItems.CIDER_DONUT.get())
                .add(HHModItems.CANDY_CORN.get())
                .add(HHModItems.CINNAMON_ROLL.get());

        tag(HHCompatibilityTags.CREATE_UPRIGHT_ON_BELT)
                .addTag(HHModTags.BOTTLES)
                .addTag(HHModTags.JAMS)
                .addTag(HHCommonTags.DRINKS_JUICE)
                .addTag(HHCommonTags.DRINKS_ALCOHOL)
                .add(HHModItems.SYRUP_BOTTLE.get())
                .add(HHModItems.CORN_STEW.get())
                .add(HHModItems.MACARONI_AND_CHEESE.get())
                .add(HHModItems.MASHED_POTATOES.get())
                .add(HHModItems.BISCUITS_AND_GRAVY.get())
                .add(HHModItems.GLAZED_CARROTS.get())
                .add(HHModItems.APPLESAUCE.get())
                .add(HHModItems.EGGNOG.get());

        tag(CompatibilityTags.SERENE_SEASONS_SPRING_CROPS)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.PEANUT.get());

        tag(CompatibilityTags.SERENE_SEASONS_SUMMER_CROPS)
                .add(HHModItems.BLUEBERRIES.get())
                .add(HHModItems.RASPBERRY.get())
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get())
                .add(HHModItems.HOPS.get())
                .add(HHModItems.COTTON_SEEDS.get())
                .add(HHModItems.PEANUT.get())
                .add(HHModItems.CORN_KERNELS.get());

        tag(CompatibilityTags.SERENE_SEASONS_AUTUMN_CROPS)
                .add(HHModItems.RED_GRAPES.get())
                .add(HHModItems.GREEN_GRAPES.get())
                .add(HHModItems.HOPS.get())
                .add(HHModItems.COTTON_SEEDS.get())
                .add(HHModItems.CORN_KERNELS.get());

    }
}