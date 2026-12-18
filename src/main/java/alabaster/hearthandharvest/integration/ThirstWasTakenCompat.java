package alabaster.hearthandharvest.integration;

import alabaster.hearthandharvest.common.registry.HHModItems;
import dev.ghen.thirst.foundation.common.event.RegisterThirstValueEvent;
import net.neoforged.bus.api.SubscribeEvent;

public class ThirstWasTakenCompat {

    @SubscribeEvent
    public static void compat(RegisterThirstValueEvent event) {
        event.addDrink(HHModItems.SWEET_BERRY_WINE.get(), 10, 14);
        event.addDrink(HHModItems.BLUEBERRY_WINE.get(), 10, 14);
        event.addDrink(HHModItems.RASPBERRY_WINE.get(), 10, 14);
        event.addDrink(HHModItems.RED_GRAPE_WINE.get(), 10, 14);
        event.addDrink(HHModItems.GREEN_GRAPE_WINE.get(), 10, 14);
        event.addDrink(HHModItems.CHERRY_WINE.get(), 10, 14);
        event.addDrink(HHModItems.GLOW_BERRY_WINE.get(), 10, 14);
        event.addDrink(HHModItems.MELON_WINE.get(), 10, 14);
        event.addDrink(HHModItems.MEAD.get(), 12, 18);
        event.addDrink(HHModItems.ROOT_BEER.get(), 12, 18);
        event.addDrink(HHModItems.BEER.get(), 12, 18);
        event.addDrink(HHModItems.HARD_CIDER.get(), 12, 18);
        event.addDrink(HHModItems.MOONSHINE.get(), 12, 18);
        event.addDrink(HHModItems.BLUEBERRY_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.RASPBERRY_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.CHERRY_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.RED_GRAPE_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.GLOW_BERRY_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.GREEN_GRAPE_JUICE.get(), 8, 12);
        event.addDrink(HHModItems.GOAT_MILK_BOTTLE.get(), 6, 8);
        event.addDrink(HHModItems.EGGNOG.get(), 6, 8);
        event.addDrink(HHModItems.MULLED_WINE.get(), 8, 12);
        event.addDrink(HHModItems.MULLED_CIDER.get(), 8, 12);
        if (HHModItems.PLUM_WINE != null) event.addDrink(HHModItems.PLUM_WINE.get(), 10, 14);
        if (HHModItems.PLUM_JUICE != null) event.addDrink(HHModItems.PLUM_JUICE.get(), 8, 12);
        if (HHModItems.MULBERRY_WINE != null) event.addDrink(HHModItems.MULBERRY_WINE.get(), 10, 14);
        if (HHModItems.MULBERRY_JUICE != null) event.addDrink(HHModItems.MULBERRY_JUICE.get(), 8, 12);
        if (HHModItems.CURRANT_WINE != null) event.addDrink(HHModItems.CURRANT_WINE.get(), 10, 14);
        if (HHModItems.CURRANT_JUICE != null) event.addDrink(HHModItems.CURRANT_JUICE.get(), 8, 12);
        if (HHModItems.ORANGE_WINE != null) event.addDrink(HHModItems.ORANGE_WINE.get(), 10, 14);
        if (HHModItems.ORANGE_JUICE != null) event.addDrink(HHModItems.ORANGE_JUICE.get(), 8, 12);
        if (HHModItems.STRAWBERRY_WINE != null) event.addDrink(HHModItems.STRAWBERRY_WINE.get(), 10, 14);
        if (HHModItems.STRAWBERRY_JUICE != null) event.addDrink(HHModItems.STRAWBERRY_JUICE.get(), 8, 12);
        if (HHModItems.PASSION_FRUIT_WINE != null) event.addDrink(HHModItems.PASSION_FRUIT_WINE.get(), 10, 14);
        if (HHModItems.PASSION_FRUIT_JUICE != null) event.addDrink(HHModItems.PASSION_FRUIT_JUICE.get(), 8, 12);
        if (HHModItems.DRAGON_FRUIT_WINE != null) event.addDrink(HHModItems.DRAGON_FRUIT_WINE.get(), 10, 14);
        if (HHModItems.DRAGON_FRUIT_JUICE != null) event.addDrink(HHModItems.DRAGON_FRUIT_JUICE.get(), 8, 12);
        if (HHModItems.FOUL_BERRY_WINE != null) event.addDrink(HHModItems.FOUL_BERRY_WINE.get(), 10, 14);
    }
}