package alabaster.hearthandharvest.common.block.entity.container;

import net.minecraft.util.Mth;
import alabaster.hearthandharvest.common.block.entity.KegBlockEntity;
import net.minecraft.resources.ResourceLocation;
import com.mojang.datafixers.util.Pair;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import alabaster.hearthandharvest.common.crafting.KegRecipe;
import alabaster.hearthandharvest.common.registry.HHDataMaps;

import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class KegMenu extends RecipeBookMenu<RecipeWrapper, KegRecipe> {
    public static final int MODE_BUTTON_ID = 0;
    public static final ResourceLocation BOTTLE_SLOT_ICON = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "gui/bottle_slot");

    public final KegBlockEntity blockEntity;
    private final ContainerData kegData;
    private final ContainerLevelAccess access;

    public KegMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(windowId, playerInventory, getBlockEntity(playerInventory, buf), new SimpleContainerData(5));
    }

    public KegMenu(int windowId, Inventory playerInventory, KegBlockEntity blockEntity, ContainerData kegData) {
        super(HHModMenuTypes.KEG_MENU.get(), windowId);
        this.blockEntity = blockEntity;
        this.kegData = kegData;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        this.addSlot(new SlotItemHandler(blockEntity.getInventory(), KegBlockEntity.INPUT_SLOT_ONE, 32, 30));
        this.addSlot(new SlotItemHandler(blockEntity.getInventory(), KegBlockEntity.INPUT_SLOT_TWO, 32, 57));
        this.addSlot(new SlotItemHandler(blockEntity.getInventory(), KegBlockEntity.CONTAINER_INPUT_SLOT, 69, 23) {
            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, BOTTLE_SLOT_ICON);
            }
        });
        this.addSlot(new KegResultSlot(blockEntity, KegBlockEntity.CONTAINER_OUTPUT_SLOT, 91, 23));
        this.addSlot(new KegResultSlot(blockEntity, KegBlockEntity.OUTPUT_SLOT_ONE, 128, 30));
        this.addSlot(new KegResultSlot(blockEntity, KegBlockEntity.OUTPUT_SLOT_TWO, 128, 57));

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + column, 8 + column * 18, 102 + row * 18));
            }
        }
        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 160));
        }

        this.addDataSlots(kegData);
    }

    private static KegBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        if (be instanceof KegBlockEntity keg) return keg;
        throw new IllegalStateException("Keg block entity missing at " + pos);
    }

    public int getProgressScaled(int pixels) {
        int progress = kegData.get(0);
        int total = kegData.get(1);
        return total <= 0 ? 0 : Math.min(pixels, progress * pixels / total);
    }

    public int getRemainingSeconds() {
        return kegData.get(2);
    }

    public boolean isFermenting() {
        return kegData.get(3) != 0;
    }

    public int getMode() {
        return Mth.clamp(kegData.get(4), 0, KegBlockEntity.MODE_NAMES.length - 1);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != MODE_BUTTON_ID) return false;
        blockEntity.cycleMode();
        return true;
    }

    @Override
    public void handlePlacement(boolean placeAll, RecipeHolder<?> recipe, ServerPlayer player) {
        if (!(recipe.value() instanceof KegRecipe kegRecipe)) return;

        placeIngredients(kegRecipe, player, placeAll);
        placeFluidContainers(kegRecipe, player, placeAll);
        this.blockEntity.setChanged();
        this.broadcastChanges();
    }

    private void placeIngredients(KegRecipe recipe, ServerPlayer player, boolean placeAll) {
        List<KegRecipe.SlotIngredient> ingredients = recipe.getSlotIngredients();
        for (int index = 0; index < ingredients.size() && index < 2; ++index) {
            KegRecipe.SlotIngredient ingredient = ingredients.get(index);
            int slot = index == 0 ? KegBlockEntity.INPUT_SLOT_ONE : KegBlockEntity.INPUT_SLOT_TWO;
            moveFromInventory(player, slot, placeAll, ingredient.count(), ingredient.ingredient()::test);
        }
    }

    private void placeFluidContainers(KegRecipe recipe, ServerPlayer player, boolean placeAll) {
        if (recipe.getInputFluid() == null) return;

        FluidTank tank = this.blockEntity.getInputTank();
        if (!tank.isEmpty() && !recipe.acceptsFluid(tank.getFluid())) return;

        boolean moved = moveFromInventory(player, KegBlockEntity.CONTAINER_INPUT_SLOT, placeAll, 1, stack ->
                recipe.acceptsFluid(FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY)));

        if (moved) {
            this.blockEntity.setMode(KegBlockEntity.MODE_DRAIN);
        }
    }

    private boolean moveFromInventory(ServerPlayer player, int targetSlot, boolean placeAll, int count, Predicate<ItemStack> matches) {
        ItemStackHandler inventory = this.blockEntity.getInventory();
        ItemStack stored = inventory.getStackInSlot(targetSlot);
        if (!stored.isEmpty() && !matches.test(stored)) return false;

        Inventory playerInventory = player.getInventory();
        boolean moved = false;

        for (int index = 0; index < playerInventory.getContainerSize(); ++index) {
            ItemStack candidate = playerInventory.getItem(index);
            if (candidate.isEmpty() || !matches.test(candidate)) continue;

            stored = inventory.getStackInSlot(targetSlot);
            if (!stored.isEmpty() && !ItemStack.isSameItemSameComponents(stored, candidate)) continue;

            int space = Math.min(inventory.getSlotLimit(targetSlot), candidate.getMaxStackSize()) - stored.getCount();
            if (space <= 0) return moved;

            int amount = Math.min(space, placeAll ? candidate.getCount() : count);
            ItemStack taken = candidate.split(amount);
            if (stored.isEmpty()) {
                inventory.setStackInSlot(targetSlot, taken);
            } else {
                stored.grow(taken.getCount());
            }
            moved = true;
            count -= taken.getCount();

            if (!placeAll && count <= 0) return true;
        }
        return moved;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < KegBlockEntity.INVENTORY_SIZE) {
                if (!this.moveItemStackTo(stack, KegBlockEntity.INVENTORY_SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (FluidUtil.getFluidContained(stack).filter(fluid -> !fluid.isEmpty()).isPresent()
                    && this.moveItemStackTo(stack, 2, 3, false)) {
                if (!player.level().isClientSide) {
                    this.blockEntity.setMode(KegBlockEntity.MODE_DRAIN);
                }
            } else if (!this.moveItemStackTo(stack, 0, 3, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    @Override
    public void fillCraftSlotsStackedContents(StackedContents helper) {
        for (int slot = 0; slot < KegBlockEntity.INVENTORY_SIZE; slot++) {
            helper.accountSimpleStack(blockEntity.getInventory().getStackInSlot(slot));
        }

        FluidStack stored = blockEntity.getInputTank().getFluid();
        int servings = stored.isEmpty() ? 0 : stored.getAmount() / HHDataMaps.getBottleVolumeForFluid(stored.getFluid());
        if (servings > 0) {
            ItemStack container = KegRecipe.containerFor(stored.getFluid());
            if (!container.isEmpty()) {
                helper.accountStack(container.copyWithCount(Math.min(servings, container.getMaxStackSize())));
            }
        }
    }

    @Override
    public void clearCraftingContent() {
        blockEntity.getInventory().setStackInSlot(KegBlockEntity.INPUT_SLOT_ONE, ItemStack.EMPTY);
        blockEntity.getInventory().setStackInSlot(KegBlockEntity.INPUT_SLOT_TWO, ItemStack.EMPTY);
    }

    @Override
    public boolean recipeMatches(RecipeHolder<KegRecipe> recipe) {
        return recipe.value().matchesItems(List.of(
                blockEntity.getInventory().getStackInSlot(KegBlockEntity.INPUT_SLOT_ONE),
                blockEntity.getInventory().getStackInSlot(KegBlockEntity.INPUT_SLOT_TWO)));
    }

    @Override
    public int getResultSlotIndex() {
        return 4;
    }

    @Override
    public int getGridWidth() {
        return 1;
    }

    @Override
    public int getGridHeight() {
        return 2;
    }

    @Override
    public int getSize() {
        return KegBlockEntity.INVENTORY_SIZE;
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.valueOf("HEARTHANDHARVEST_FERMENTING");
    }

    @Override
    public boolean shouldMoveToInventory(int slot) {
        return slot < getGridWidth() * getGridHeight();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, HHModBlocks.KEG.get());
    }

    private static class KegResultSlot extends SlotItemHandler {
        private final KegBlockEntity blockEntity;

        KegResultSlot(KegBlockEntity blockEntity, int slot, int x, int y) {
            super(blockEntity.getInventory(), slot, x, y);
            this.blockEntity = blockEntity;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            if (player.level() instanceof ServerLevel level) blockEntity.popExperience(level, player.position());
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}