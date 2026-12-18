package alabaster.hearthandharvest;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class Config {
    public static ModConfigSpec COMMON_CONFIG;
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static ModConfigSpec.DoubleValue TREE_TAPPER_BASE_CHANCE;
    public static ModConfigSpec.IntValue CROW_SPAWN_NUMBER_OF_CROPS;
    public static ModConfigSpec.IntValue CROW_SPAWN_RADIUS;
    public static ModConfigSpec.IntValue CROW_SCARE_RADIUS;
    public static ModConfigSpec.BooleanValue CROW_SPAWN_NEAR_NESTS;
    public static ModConfigSpec.BooleanValue CHICKENS_SEEK_NESTS;
    public static ModConfigSpec.BooleanValue GENERATE_NESTS;
    public static ModConfigSpec.BooleanValue CROW_STEAL_SHINY_ITEMS;
    public static ModConfigSpec.BooleanValue CROW_FETCH_ITEMS;
    public static ModConfigSpec.BooleanValue CROW_FETCH_THROWN_ITEMS;
    public static ModConfigSpec.BooleanValue CROW_LEAVE_SHOULDER_TO_FETCH;
    public static ModConfigSpec.BooleanValue CROW_EAT_DROPPED_FOOD;
    public static ModConfigSpec.BooleanValue CROW_TEMPTING;
    public static ModConfigSpec.BooleanValue CROW_FLOCK_ALARM;
    public static ModConfigSpec.BooleanValue CROW_EAT_CROPS;
    public static ModConfigSpec.BooleanValue STACK_WATER_BOTTLES;
    public static ModConfigSpec.BooleanValue WATERING_CAN_RAIN_FILL;
    public static ModConfigSpec.BooleanValue WATERING_CAN_WEATHERING;
    public static ModConfigSpec.BooleanValue GENERATE_CORN_MAZES;
    public static ModConfigSpec.DoubleValue CORN_MAZE_HAUNTED_SCARECROW_CHANCE;
    public static ModConfigSpec.BooleanValue CORN_COLLISION;
    public static ModConfigSpec.BooleanValue GENERATE_LILLIPUT_LANE;
    public static ModConfigSpec.BooleanValue DISABLE_BOTTLE_MILKING;
    public static ModConfigSpec.BooleanValue GRAPE_REQUIRE_FARMLAND;
    public static ModConfigSpec.IntValue BARK_REGROW_CHANCE;
    public static ModConfigSpec.BooleanValue FRUIT_SAPLINGS_FROM_LEAVES;
    public static ModConfigSpec.IntValue SCARECROW_ENDERMAN_RADIUS;
    public static ModConfigSpec.BooleanValue SCARECROW_HAUNTED_CROP_DRAIN;
    public static ModConfigSpec.BooleanValue SCARECROW_HAUNTED_SCARE_MOBS;
    public static ModConfigSpec.BooleanValue SCARECROW_HAUNTED_CROWS;
    public static ModConfigSpec.DoubleValue SALTED_HUNGER_BONUS;
    public static ModConfigSpec.DoubleValue SALTED_SATURATION_PENALTY;
    public static ModConfigSpec.IntValue SALT_ANIMAL_RADIUS;
    public static ModConfigSpec.IntValue SALT_LICK_INTERVAL;
    public static ModConfigSpec.DoubleValue SALT_PLAYER_LICK_CHANCE;
    public static ModConfigSpec.BooleanValue SALT_CAVES_ENABLED;
    public static ModConfigSpec.IntValue SALT_CAVE_RARITY;
    public static ModConfigSpec.IntValue SALT_CAVE_MIN_Y;
    public static ModConfigSpec.IntValue SALT_CAVE_MAX_Y;
    public static ModConfigSpec.IntValue TROUGH_ANIMAL_CAP;
    public static ModConfigSpec.BooleanValue PLAYER_POOP_ENABLED;
    public static ModConfigSpec.EnumValue<PoopFilter> MANURE_POOP_FILTER;
    public static ModConfigSpec.BooleanValue MANURE_FED_POOP_ENABLED;
    public static ModConfigSpec.BooleanValue MANURE_RANDOM_POOP_ENABLED;
    public static ModConfigSpec.IntValue MANURE_RANDOM_POOP_CHANCE;
    public static ModConfigSpec.IntValue MANURE_POOP_COOLDOWN;
    public static ModConfigSpec.BooleanValue MANURE_GRAZE_POOP;
    public static ModConfigSpec.BooleanValue MANURE_DROP_AS_PILES;
    public static ModConfigSpec.IntValue MANURE_PILE_LIFETIME;
    public static ModConfigSpec.BooleanValue MANURE_PILE_AFFECTS_MOBS;
    public static ModConfigSpec.ConfigValue<List<? extends String>> MANURE_PILE_EFFECTS;
    public static ModConfigSpec.BooleanValue DISABLE_PIG_LITTERS;
    public static ModConfigSpec.BooleanValue DISABLE_RABBIT_LITTERS;
    public static ModConfigSpec.BooleanValue DISABLE_CHICKEN_PLUCKING;
    public static ModConfigSpec.BooleanValue CHICKEN_GLIDING;
    public static ModConfigSpec.IntValue STOMPING_BASIN_SLOT_LIMIT;
    public static ModConfigSpec.BooleanValue WARMTH_FIRE_HEALING;
    public static ModConfigSpec.BooleanValue WARMTH_FROM_FIRES;

    static {
        TREE_TAPPER_BASE_CHANCE = range("farming.treeTapperBaseChance", 0.5D, 0.0D, 1.0D, "Chance (0.0 - 1.0) per check interval (~2 seconds) for a Tree Tapper to collect sap when on a tappable block.\n" + "Higher values make sap fill faster.");

        STACK_WATER_BOTTLES = flag("items.stackWaterBottles", true, "Whether water bottles should stack up to 16");

        WATERING_CAN_RAIN_FILL = flag("items.wateringCanRainFill", true, "Whether watering cans in a player's inventory slowly refill while it's raining on the player. Placed watering cans always refill in the rain");

        WATERING_CAN_WEATHERING = flag("items.wateringCanWeathering", true, "Whether watering cans in a player's inventory can weather while it's raining on the player. Placed watering cans always weather like copper");

        DISABLE_BOTTLE_MILKING = flag("items.disableBottleMilking", false, "Disables milking cows and goats with glass bottles. \n" + "Be aware that setting this can cause goat milk bottles to be unobtainable unless handled otherwise");

        GENERATE_CORN_MAZES = flag("worldgen.generateCornMazes", true, "Whether corn mazes should spawn in the world");

        CORN_MAZE_HAUNTED_SCARECROW_CHANCE = range("worldgen.cornMazeHauntedScarecrowChance", 0.1D, 0.0D, 1.0D, "Chance for each scarecrow generated in a corn maze to be haunted.\n" + "Setting to 0 disables haunted scarecrows in corn mazes");

        CORN_COLLISION = flag("farming.cornCollision", true, "Whether grown corn stalks block movement. Set to false to let players and mobs walk through all corn.\n" + "Individual stalks can also be made passable by using a pitchfork on them. Keep this the same on the server and every client");

        GENERATE_LILLIPUT_LANE = flag("worldgen.generateLilliputLane", true, "Whether Lilliput Lane should spawn in the world");

        GRAPE_REQUIRE_FARMLAND = flag("farming.grapeRequireFarmland", true, "Whether grapes on a trellis require farmland beneath the base of the column to grow and spread.\n" + "Set to false to let grapes grow anywhere, like the Vine and Rose Bush trellis plants.");

        BARK_REGROW_CHANCE = range("farming.barkRegrowChance", 6, 1, 1000, "1-in-N chance on each random tick for a stripped tree log with harvestable bark, like cinnamon, to grow its bark back.\n" + "Higher numbers mean slower regrowth. The default takes about 7 minutes on average");

        FRUIT_SAPLINGS_FROM_LEAVES = flag("farming.fruitSaplingsFromLeaves", true, "Whether oak leaves have a small chance to drop apple saplings and cherry leaves a small chance to drop fruiting cherry saplings.\n" + "Takes effect after a /reload or restart");

        SCARECROW_ENDERMAN_RADIUS = range("farming.scarecrowEndermanRadius", 12, 0, 32, "Radius around a scarecrow that calm Endermen get scared away from, teleporting somewhere else. Endermen that are angry at a player aren't affected.\n" + "Setting to 0 disables this");

        SCARECROW_HAUNTED_CROP_DRAIN = flag("farming.hauntedScarecrowCropDrain", true, "Whether haunted scarecrows slow down and occasionally wither nearby crops");

        SCARECROW_HAUNTED_SCARE_MOBS = flag("farming.hauntedScarecrowScareMobs", true, "Whether hostile mobs back away from haunted scarecrows at night");

        SCARECROW_HAUNTED_CROWS = flag("farming.hauntedScarecrowCrows", true, "Whether crows perch on haunted scarecrows at night");

        TROUGH_ANIMAL_CAP = range("breeding.troughBreedingCap", 16, 1, 256, "Max animals in a 10-block radius before the food trough stops triggering breeding.");

        CROW_SPAWN_NUMBER_OF_CROPS = range("crow.crowCropRequirement", 8, 0, 192, "Amount of crops that need to be in an area for a crow to spawn nearby. Used alongside the crowSpawnRadius config to control crow spawning.\n" + "Setting to 0 disables crop-based crow spawning. Crows can still spawn near naturally generated nests unless crow.spawnNearNests is false");

        CROW_SPAWN_RADIUS = range("crow.crowSpawnRadius", 8, 0, 64, "Radius that crows check for crops to be in when trying to spawn. Larger radius means higher chances of spawning.\n" + "Setting to 0 would prevent crow spawning");

        CROW_SCARE_RADIUS = range("crow.crowScareRadius", 6, 0, 64, "Radius that players, villagers, and repelling blocks will be effective towards scaring wild crows.\n" + "Setting to 0 would prevent crows from being scared");

        CROW_SPAWN_NEAR_NESTS = flag("crow.spawnNearNests", true, "Whether crows can spawn near naturally generated nests without needing nearby crops");

        CHICKENS_SEEK_NESTS = flag("nests.chickensSeekNests", true, "Whether chickens walk to a nest before laying an egg. Disable if another mod already adds nest-seeking behavior");

        GENERATE_NESTS = flag("nests.generateNests", true, "Whether nests generate naturally in the world");

        CROW_STEAL_SHINY_ITEMS = flag("crow.stealShinyItems", true, "Whether wild crows snatch shiny items off the ground and carry them to nests");

        CROW_FETCH_ITEMS = flag("crow.fetchItems", true, "Whether tamed crows pick up nearby items and bring them to their owner");

        CROW_FETCH_THROWN_ITEMS = flag("crow.fetchThrownItems", true, "Whether tamed crows also fetch items their owner threw away");

        CROW_LEAVE_SHOULDER_TO_FETCH = flag("crow.leaveShoulderToFetch", true, "Whether tamed crows hop off their owner's shoulder to fetch nearby items");

        CROW_EAT_DROPPED_FOOD = flag("crow.eatDroppedFood", true, "Whether wild crows eat crow food dropped on the ground, with a chance to be tamed if a player threw it");

        CROW_TEMPTING = flag("crow.tempting", true, "Whether wild crows are drawn to players holding crow food and slowly learn to trust them");

        CROW_FLOCK_ALARM = flag("crow.flockAlarm", true, "Whether hurting a wild crow makes nearby crows flee from the attacker");

        CROW_EAT_CROPS = flag("crow.eatCrops", true, "Whether wild crows peck at and damage crops. Also requires the mobGriefing gamerule");

        SALTED_HUNGER_BONUS = range("salt.saltedHungerBonus", 0.2D, 0.0D, 1.0D, "Extra hunger added to a food when it is salted, as a fraction of its nutrition. Always at least +1.\n" + "For example, 0.2 means a food restoring 5 hunger restores 6 once salted.");

        SALTED_SATURATION_PENALTY = range("salt.saltedSaturationPenalty", 0.1D, 0.0D, 1.0D, "Fraction of a food's saturation removed when it is salted.\n" + "For example, 0.1 means salted food gives 10% less saturation.");

        SALT_ANIMAL_RADIUS = range("salt.saltAnimalRadius", 12, 1, 64, "Radius in blocks that animals are kept within when near a salt block.");

        SALT_LICK_INTERVAL = range("salt.saltLickInterval", 9600, 200, 72000, "Ticks between each animal licking a nearby salt block. 9600 = 8 minutes.");

        SALT_PLAYER_LICK_CHANCE = range("salt.saltPlayerLickChance", 0.05D, 0.0D, 1.0D, "Chance (0.0–1.0) that a player's right-click lick degrades the salt block.");

        SALT_CAVES_ENABLED = flag("salt.generateSaltCaves", true, "Whether salt caves generate underground in biomes tagged #hearthandharvest:has_salt_caves");

        SALT_CAVE_RARITY = range("salt.saltCaveRarity", 24, 1, 1000, "Salt caves attempt to generate on average once every this many chunks in eligible biomes");

        SALT_CAVE_MIN_Y = range("salt.saltCaveMinY", -40, -64, 320, "Lowest Y level a salt cave can be centered on. Caves always stay clear of bedrock");

        SALT_CAVE_MAX_Y = range("salt.saltCaveMaxY", 30, -64, 320, "Highest Y level a salt cave can be centered on");

        PLAYER_POOP_ENABLED = flag("manure.playerPoopEnabled", true, "Whether players are able to poop using the poop keybind");

        MANURE_POOP_FILTER = BUILDER.comment("Which mobs are allowed to poop.\n" + "BLACKLIST: every animal can poop except those in the #hearthandharvest:does_not_poop entity tag\n" + "WHITELIST: only mobs in the #hearthandharvest:can_poop entity tag can poop")
                .defineEnum("manure.poopFilter", PoopFilter.BLACKLIST);

        MANURE_FED_POOP_ENABLED = flag("manure.fedPoopEnabled", true, "Drop manure after being fed");

        MANURE_RANDOM_POOP_ENABLED = flag("manure.randomPoopEnabled", false, "Drop manure randomly over time");

        MANURE_RANDOM_POOP_CHANCE = range("manure.randomPoopChance", 300, 1, 10000, "1-in-N chance per second for random drop");

        MANURE_POOP_COOLDOWN = range("manure.poopCooldown", 300, 0, 3600, "Seconds an animal must wait after pooping before it can poop again, whatever the cause");

        MANURE_GRAZE_POOP = flag("manure.grazePoop", false, "Whether sheep poop shortly after eating grass");

        MANURE_DROP_AS_PILES = flag("manure.dropAsPiles", true, "Whether manure is left on the ground as a pile that can be stepped in and picked up with right-click.\n" + "Set to false to drop regular manure items instead");

        MANURE_PILE_LIFETIME = range("manure.pileLifetime", 600, 0, 86400, "How many seconds a manure pile stays on the ground before disappearing. 0 keeps piles forever");

        MANURE_PILE_AFFECTS_MOBS = flag("manure.pileAffectsMobs", false, "Whether mobs and animals that walk over a manure pile get its effects. Players are always affected");

        MANURE_PILE_EFFECTS = BUILDER.comment("Effects given when stepping in a manure pile, as \"effect_id,duration_ticks,amplifier\". Duration and amplifier are optional")
                .defineListAllowEmpty("manure.pileEffects", List.of("hearthandharvest:pungent,200,0"), () -> "hearthandharvest:pungent,200,0", entry -> entry instanceof String);

        DISABLE_PIG_LITTERS = flag("breeding.disablePigLitters", false, "Disables the extra baby pigs spawned when pigs breed");

        DISABLE_RABBIT_LITTERS = flag("breeding.disableRabbitLitters", false, "Disables the extra baby rabbits spawned when rabbits breed");

        DISABLE_CHICKEN_PLUCKING = flag("breeding.disableChickenPlucking", false, "Disables shift-right-click plucking feathers from chickens");

        CHICKEN_GLIDING = flag("breeding.chickenGliding", true, "Whether players can pick up a chicken with an empty hand and glide while holding it overhead. Sneak to put it down");

        STOMPING_BASIN_SLOT_LIMIT = range("stompingBasin.slotLimit", 64, 1, 512, "How many items fit in one stomping basin slot. A single basin has one slot, a 2x2 multiblock has four");

        WARMTH_FROM_FIRES = flag("effects.warmthFromFires", true, "Whether players standing near a lit campfire, fire, stove or furnace get the Warmth effect, which wears off shortly after they walk away.\n" + "The blocks that count are in the #hearthandharvest:warmth_sources block tag");

        WARMTH_FIRE_HEALING = flag("effects.warmthFireHealing", true, "Whether the Warmth effect slowly heals you while you're near a lit campfire, fire, stove or furnace.\n" + "The blocks that count are in the #hearthandharvest:warmth_sources block tag");

        COMMON_CONFIG = BUILDER.build();
    }

    public enum PoopFilter {
        BLACKLIST,
        WHITELIST
    }

    private static ModConfigSpec.BooleanValue flag(String key, boolean defaultValue, String comment) {
        return BUILDER.comment(comment).define(key, defaultValue);
    }

    private static ModConfigSpec.IntValue range(String key, int defaultValue, int min, int max, String comment) {
        return BUILDER.comment(comment).defineInRange(key, defaultValue, min, max);
    }

    private static ModConfigSpec.DoubleValue range(String key, double defaultValue, double min, double max, String comment) {
        return BUILDER.comment(comment).defineInRange(key, defaultValue, min, max);
    }
}