package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.entity.StompingBasinBlockEntity;
import alabaster.hearthandharvest.common.fluid.BottleFluidHandler;
import alabaster.hearthandharvest.common.fluid.EmptyBottleFluidHandler;
import alabaster.hearthandharvest.common.fluid.HHFluidHandling;
import alabaster.hearthandharvest.common.fluid.WateringCanFluidHandler;
import alabaster.hearthandharvest.common.fluid.WineBottleFluidHandler;
import alabaster.hearthandharvest.common.item.JugBlockItem;
import alabaster.hearthandharvest.common.item.WateringCanItem;
import alabaster.hearthandharvest.common.item.WineBottleItem;
import alabaster.hearthandharvest.common.registry.HHDataMaps;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class CapabilityRegistration {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerBlockItemHandlers(event);
        registerBlockFluidHandlers(event);
        registerItemFluidHandlers(event);
    }

    private static void registerBlockItemHandlers(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HHModBlockEntities.NEST.get(), (be, side) -> be.getInventory());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HHModBlockEntities.SPRINKLER.get(), (be, side) -> be.getFertilizerHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HHModBlockEntities.STOMPING_BASIN.get(), (be, side) -> {
            StompingBasinBlockEntity controller = be.getControllerBE();
            return controller != null ? controller.getItemHandler() : be.getItemHandler();
        });
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HHModBlockEntities.KEG.get(), (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HHModBlockEntities.CASK.get(), (be, side) -> be.getItemHandler(side));
    }

    private static void registerBlockFluidHandlers(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.STOMPING_BASIN.get(), (be, side) -> be.getFluidHandlerForCapability());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.TROUGH.get(), (be, side) -> be.getFluidTank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.JUG.get(), (be, side) -> be.getFluidTank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.TREE_TAPPER.get(), (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.BASIN.get(), (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.SPRINKLER.get(), (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.WATERING_CAN.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HHModBlockEntities.KEG.get(), (be, side) -> be.getFluidHandler(side));
    }

    private static void registerItemFluidHandlers(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new FluidHandlerItemStack(HHModDataComponents.JUG_FLUID, stack, JugBlockItem.JUG_CAPACITY),
                HHModItems.JUG.get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new WateringCanFluidHandler(stack), wateringCans());
        event.registerItem(Capabilities.FluidHandler.ITEM, CapabilityRegistration::filledBottleHandler, bottleCandidates());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new FluidBucketWrapper(stack), HHModItems.GOAT_MILK_BUCKET.get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new EmptyBottleFluidHandler(stack), Items.GLASS_BOTTLE);
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> HHFluidHandling.isWaterBottle(stack) ? new BottleFluidHandler(stack, Fluids.WATER) : null,
                Items.POTION);
    }

    @Nullable
    private static IFluidHandlerItem filledBottleHandler(ItemStack stack, Void ctx) {
        Fluid fluid = HHDataMaps.getFluidForBottle(stack.getItem());
        if (fluid == null) return null;
        return stack.getItem() instanceof WineBottleItem wine
                ? new WineBottleFluidHandler(stack, wine, fluid)
                : new BottleFluidHandler(stack, fluid);
    }

    private static Item[] wateringCans() {
        return HHModItems.ITEMS.getEntries().stream().map(holder -> (Item) holder.get()).filter(item -> item instanceof WateringCanItem).toArray(Item[]::new);
    }

    private static Item[] bottleCandidates() {
        List<Item> items = new ArrayList<>();
        HHModItems.ITEMS.getEntries().forEach(holder -> items.add(holder.get()));
        items.add(ModItems.APPLE_CIDER.get());
        items.add(ModItems.MELON_JUICE.get());
        items.add(ModItems.MILK_BOTTLE.get());
        return items.toArray(Item[]::new);
    }
}