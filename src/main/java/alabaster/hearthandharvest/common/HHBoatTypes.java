package alabaster.hearthandharvest.common;

import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

public class HHBoatTypes {
    public static final EnumProxy<Boat.Type> CINNAMON = new EnumProxy<>(
            Boat.Type.class,
            (Supplier<Block>) () -> HHModBlocks.CINNAMON_PLANKS.get(),
            "hearthandharvest:cinnamon",
            (Supplier<Item>) () -> HHModItems.CINNAMON_BOAT.get(),
            (Supplier<Item>) () -> HHModItems.CINNAMON_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false
    );
}
