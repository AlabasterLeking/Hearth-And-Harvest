package alabaster.hearthandharvest.integration;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class TrellisPlantInfo {

    private TrellisPlantInfo() {
    }

    public static Component name(ResourceLocation id, @Nullable TrellisPlant plant) {
        String fallback = id.toString();
        if (plant != null) {
            ItemStack[] items = plant.plantingItem().getItems();
            if (items.length > 0) fallback = items[0].getHoverName().getString();
        }
        return Component.translatableWithFallback(id.toLanguageKey("trellis_plant"), fallback);
    }

    public static List<Component> describe(ResourceLocation id, TrellisPlant plant) {
        List<Component> lines = new ArrayList<>();
        lines.add(text("plant", name(id, plant)));
        if (plant.maxAge() > 0) lines.add(text("stages", plant.maxAge()));

        plant.harvest().ifPresent(harvest -> {
            lines.add(text("harvest", countText(harvest.count()), new ItemStack(harvest.item()).getHoverName()));
            for (TrellisPlant.BonusDrop bonus : harvest.bonus()) {
                lines.add(text("harvest_bonus", Math.round(bonus.chance() * 100) + "%", new ItemStack(bonus.item()).getHoverName()));
            }
        });

        plant.spread().ifPresent(spread -> {
            String key = "spread." + spread.pattern().getSerializedName();
            if (spread.pattern() == TrellisPlant.Pattern.CREEPING) {
                lines.add(text(key));
            } else if (spread.maxHeight().isPresent()) {
                lines.add(text(key + "_height", spread.maxHeight().get() + 1));
            } else {
                lines.add(text(key));
            }
        });

        plant.soil().filter(soil -> Config.GRAPE_REQUIRE_FARMLAND.get()).ifPresent(soil ->
                lines.add(text("soil", Component.translatableWithFallback(Tags.getTagTranslationKey(soil), "#" + soil.location()))));

        if (plant.bonemealable()) lines.add(text("bonemeal"));
        plant.glow().ifPresent(glow -> lines.add(text(glow == TrellisPlant.Glow.MATURE ? "glow_mature" : "glow")));
        plant.contactEffect().ifPresent(contact -> lines.add(text("contact", contact.effect().value().getDisplayName())));

        List<String> seasons = SereneSeasonsCompat.fertileSeasons(plant);
        if (!seasons.isEmpty()) {
            List<Component> names = seasons.stream().map(season -> (Component) text("season." + season)).toList();
            lines.add(text("seasons", ComponentUtils.formatList(names, Component.literal(", "))));
        }

        lines.add(plant.shearDrop().map(drop -> text("shears_drop", drop.getHoverName())).orElseGet(() -> text("shears")));
        if (plant.crowEdible()) lines.add(text("crows"));
        return lines;
    }

    private static String countText(IntProvider count) {
        int min = count.getMinValue();
        int max = count.getMaxValue();
        return min == max ? String.valueOf(min) : min + "-" + max;
    }

    private static Component text(String key, Object... args) {
        return HHTextUtils.getTranslation("jei.info.trellis_plant." + key, args);
    }
}
