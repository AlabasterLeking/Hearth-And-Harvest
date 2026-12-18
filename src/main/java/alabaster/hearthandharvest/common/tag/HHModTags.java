package alabaster.hearthandharvest.common.tag;

import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public class HHModTags {

    // Blocks that can produce sap
    public static final TagKey<Block> TAPPABLE = modBlockTag("tappable");

    public static final TagKey<Item> CLEAVERS = modItemTag("cleavers");
    public static final TagKey<Item> WATERING_CANS = modItemTag("watering_cans");
    public static final TagKey<Item> CORN_THINNING_TOOLS = modItemTag("corn_thinning_tools");
    public static final TagKey<Item> JAMS = modItemTag("jelly");
    public static final TagKey<Item> BOTTLES = modItemTag("bottles");
    public static final TagKey<Item> TALL_BOTTLES = modItemTag("tall_bottles");
    public static final TagKey<Item> SHORT_BOTTLES = modItemTag("short_bottles");
    public static final TagKey<Item> CRATEABLE_ITEMS = modItemTag("crateable_items");
    public static final TagKey<Item> CHEESE_SLICES = modItemTag("cheese_slices");
    public static final TagKey<Item> RED_GRAPES = modItemTag("red_grapes");
    public static final TagKey<Item> ORANGES = modItemTag("oranges");
    public static final TagKey<Item> FOUL_BERRIES = modItemTag("foul_berries");
    public static final TagKey<Item> GREEN_GRAPES = modItemTag("green_grapes");
    public static final TagKey<Item> TRELLIS_PLANTABLE = modItemTag("trellis_plantable");
    public static final TagKey<Item> CROW_FOOD = modItemTag("crow_food");
    public static final TagKey<Item> CROW_TEMPT_ITEMS = modItemTag("crow_tempt_items");
    public static final TagKey<Item> CROW_SHINY_ITEMS = modItemTag("crow_shiny_items");
    public static final TagKey<Item> BONEMEAL_SUBSTITUTES = modItemTag("bonemeal_substitutes");
    public static final TagKey<Item> BOTTLE_RACK_ITEMS = modItemTag("bottle_racks");
    public static final TagKey<Item> CINNAMON_LOG_ITEMS = modItemTag("cinnamon_logs");
    public static final TagKey<Item> TRELLIS_ITEMS = modItemTag("trellises");
    public static final TagKey<Item> VILLAGER_PICKS_UP = modItemTag("villager_picks_up");

    public static final TagKey<Block> CROW_EDIBLE_CROPS = modBlockTag("crow_edible_crops");
    public static final TagKey<Block> REPELS_CROWS = modBlockTag("repels_crows");
    public static final TagKey<Block> NESTS = modBlockTag("nests");
    public static final TagKey<Block> SALT_BLOCKS = modBlockTag("salt_blocks");
    public static final TagKey<Block> RIGHT_CLICK_HARVESTABLE = modBlockTag("right_click_harvestable");
    public static final TagKey<Block> MINEABLE_WITH_PITCHFORK = modBlockTag("mineable_with_pitchfork");
    public static final TagKey<Block> BOTTLE_RACKS = modBlockTag("bottle_racks");
    public static final TagKey<Block> CINNAMON_LOGS = modBlockTag("cinnamon_logs");
    public static final TagKey<Block> TRELLISES = modBlockTag("trellises");
    public static final TagKey<Block> WARMTH_SOURCES = modBlockTag("warmth_sources");

    public static final TagKey<Biome> HAS_CROWS = modBiomeTag("has_crows");
    public static final TagKey<Biome> HAS_LILLIPUT_LANE = modBiomeTag("has_structure/lilliput_lane");
    public static final TagKey<Biome> HAS_CORN_MAZE = modBiomeTag("has_structure/corn_maze");
    public static final TagKey<Biome> HAS_SALT_CAVES = modBiomeTag("has_salt_caves");
    public static final TagKey<Biome> HAS_CINNAMON_TREES = modBiomeTag("has_tree/cinnamon");
    public static final TagKey<Biome> HAS_APPLE_TREES = modBiomeTag("has_tree/apple");
    public static final TagKey<Biome> HAS_FRUITING_CHERRY_TREES = modBiomeTag("has_tree/fruiting_cherry");

    public static final TagKey<EntityType<?>> CAN_BE_BUTCHERED = modEntityTag("can_be_butchered");
    public static final TagKey<EntityType<?>> DOES_NOT_POOP = modEntityTag("does_not_poop");
    public static final TagKey<EntityType<?>> CAN_POOP = modEntityTag("can_poop");
    public static final TagKey<EntityType<?>> SCARY_FOR_CROW = modEntityTag("scary_for_crow");
    public static final TagKey<EntityType<?>> NEST_LAYERS = modEntityTag("nest_layers");

    private static TagKey<Block> modBlockTag(String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path));
    }

    private static TagKey<Item> modItemTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path));
    }

    private static TagKey<Biome> modBiomeTag(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path)
        );
    }

    private static TagKey<EntityType<?>> modEntityTag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path));
    }
}