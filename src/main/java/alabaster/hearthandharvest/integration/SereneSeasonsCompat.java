package alabaster.hearthandharvest.integration;

import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SereneSeasonsCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MODID = "sereneseasons";
    private static final List<TagKey<Item>> SEASON_TAGS = List.of(
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(MODID, "spring_crops")),
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(MODID, "summer_crops")),
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(MODID, "autumn_crops")),
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(MODID, "winter_crops")));
    private static final TagKey<Block> GREENHOUSE_GLASS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(MODID, "greenhouse_glass"));

    private static boolean initialized;
    private static boolean available;
    private static MethodHandle isCropFertile;
    private static Field fertilityConfig;
    private static Field seasonalCrops;
    private static Field outOfSeasonBehavior;
    private static boolean seasonInitialized;
    private static MethodHandle getSeasonState;
    private static MethodHandle getSeason;

    public enum Result {
        GROW, SKIP, KILL
    }

    private SereneSeasonsCompat() {
    }

    public static Result check(Level level, BlockPos pos, TrellisPlant plant) {
        if (!isAvailable()) return Result.GROW;
        Optional<Item> item = seasonItem(plant);
        if (item.isEmpty()) return Result.GROW;
        try {
            Object config = fertilityConfig.get(null);
            if (config == null || !seasonalCrops.getBoolean(config)) return Result.GROW;
            String name = BuiltInRegistries.ITEM.getKey(item.get()).toString();
            if ((boolean) isCropFertile.invoke(name, level, pos) || hasGlassAbove(level, pos)) return Result.GROW;
            return switch (outOfSeasonBehavior.getInt(config)) {
                case 0 -> level.getRandom().nextInt(6) == 0 ? Result.GROW : Result.SKIP;
                case 2 -> Result.KILL;
                default -> Result.SKIP;
            };
        } catch (Throwable e) {
            LOGGER.warn("Serene Seasons fertility check failed, trellis plants will ignore seasons", e);
            available = false;
            return Result.GROW;
        }
    }

    public static boolean isSpring(Level level) {
        return isSeason(level, "SPRING");
    }

    public static boolean isSummer(Level level) {
        return isSeason(level, "SUMMER");
    }

    public static boolean isAutumn(Level level) {
        return isSeason(level, "AUTUMN");
    }

    private static boolean isSeason(Level level, String name) {
        if (!isSeasonAvailable()) return true;
        try {
            Object season = getSeason.invoke(getSeasonState.invoke(level));
            return name.equals(((Enum<?>) season).name());
        } catch (Throwable e) {
            LOGGER.warn("Serene Seasons season check failed, fruit trees will ignore seasons", e);
            getSeasonState = null;
            return true;
        }
    }

    public static List<String> fertileSeasons(TrellisPlant plant) {
        List<String> seasons = new ArrayList<>();
        if (!ModList.get().isLoaded(MODID)) return seasons;
        seasonItem(plant).ifPresent(item -> {
            ItemStack stack = new ItemStack(item);
            for (TagKey<Item> tag : SEASON_TAGS) {
                if (stack.is(tag)) seasons.add(tag.location().getPath().replace("_crops", ""));
            }
        });
        return seasons;
    }

    private static Optional<Item> seasonItem(TrellisPlant plant) {
        if (plant.seasonItem().isPresent()) {
            return isListed(new ItemStack(plant.seasonItem().get())) ? plant.seasonItem() : Optional.empty();
        }
        for (ItemStack stack : plant.plantingItem().getItems()) {
            if (isListed(stack)) return Optional.of(stack.getItem());
        }
        return Optional.empty();
    }

    private static boolean isListed(ItemStack stack) {
        for (TagKey<Item> tag : SEASON_TAGS) {
            if (stack.is(tag)) return true;
        }
        return false;
    }

    private static boolean hasGlassAbove(Level level, BlockPos pos) {
        for (int i = 1; i <= 16; i++) {
            if (level.getBlockState(pos.above(i)).is(GREENHOUSE_GLASS)) return true;
        }
        return false;
    }

    private static boolean isSeasonAvailable() {
        if (!seasonInitialized) {
            seasonInitialized = true;
            if (ModList.get().isLoaded(MODID)) {
                try {
                    Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
                    Class<?> state = Class.forName("sereneseasons.api.season.ISeasonState");
                    Class<?> season = Class.forName("sereneseasons.api.season.Season");
                    getSeasonState = MethodHandles.publicLookup().findStatic(helper, "getSeasonState", MethodType.methodType(state, Level.class));
                    getSeason = MethodHandles.publicLookup().findVirtual(state, "getSeason", MethodType.methodType(season));
                } catch (Throwable e) {
                    LOGGER.warn("Couldn't hook into Serene Seasons, fruit trees will ignore seasons", e);
                }
            }
        }
        return getSeasonState != null && getSeason != null;
    }

    private static boolean isAvailable() {
        if (!initialized) {
            initialized = true;
            if (ModList.get().isLoaded(MODID)) {
                try {
                    Class<?> fertility = Class.forName("sereneseasons.init.ModFertility");
                    isCropFertile = MethodHandles.publicLookup().findStatic(fertility, "isCropFertile",
                            MethodType.methodType(boolean.class, String.class, Level.class, BlockPos.class));
                    fertilityConfig = Class.forName("sereneseasons.init.ModConfig").getField("fertility");
                    Class<?> configClass = fertilityConfig.getType();
                    seasonalCrops = configClass.getField("seasonalCrops");
                    outOfSeasonBehavior = configClass.getField("outOfSeasonCropBehavior");
                    available = true;
                } catch (Throwable e) {
                    LOGGER.warn("Couldn't hook into Serene Seasons, trellis plants will ignore seasons", e);
                }
            }
        }
        return available;
    }
}