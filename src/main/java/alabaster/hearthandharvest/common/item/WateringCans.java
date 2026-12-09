package alabaster.hearthandharvest.common.item;

import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class WateringCans {
    public static final int STAGES = 4;

    public static List<Supplier<Item>> items() {
        return List.of(HHModItems.WATERING_CAN, HHModItems.EXPOSED_WATERING_CAN, HHModItems.WEATHERED_WATERING_CAN, HHModItems.OXIDIZED_WATERING_CAN,
                HHModItems.WAXED_WATERING_CAN, HHModItems.WAXED_EXPOSED_WATERING_CAN, HHModItems.WAXED_WEATHERED_WATERING_CAN, HHModItems.WAXED_OXIDIZED_WATERING_CAN);
    }

    public static List<Supplier<Block>> blocks() {
        return List.of(HHModBlocks.WATERING_CAN, HHModBlocks.EXPOSED_WATERING_CAN, HHModBlocks.WEATHERED_WATERING_CAN, HHModBlocks.OXIDIZED_WATERING_CAN,
                HHModBlocks.WAXED_WATERING_CAN, HHModBlocks.WAXED_EXPOSED_WATERING_CAN, HHModBlocks.WAXED_WEATHERED_WATERING_CAN, HHModBlocks.WAXED_OXIDIZED_WATERING_CAN);
    }

    public static Item[] itemArray() {
        return items().stream().map(Supplier::get).toArray(Item[]::new);
    }

    public static Item itemFor(Block block) {
        List<Supplier<Block>> blocks = blocks();
        for (int i = 0; i < blocks.size(); i++) {
            if (blocks.get(i).get() == block) return items().get(i).get();
        }
        return HHModItems.WATERING_CAN.get();
    }

    public static Block blockFor(Item item) {
        int index = indexOf(item);
        return blocks().get(Math.max(index, 0)).get();
    }

    public static Optional<Item> next(Item item) {
        int index = indexOf(item);
        return index >= 0 && index < STAGES - 1 ? Optional.of(items().get(index + 1).get()) : Optional.empty();
    }

    public static Optional<Item> waxed(Item item) {
        int index = indexOf(item);
        return index >= 0 && index < STAGES ? Optional.of(items().get(index + STAGES).get()) : Optional.empty();
    }

    private static int indexOf(Item item) {
        List<Supplier<Item>> items = items();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).get() == item) return i;
        }
        return -1;
    }
}
