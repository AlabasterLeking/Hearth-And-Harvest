package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.CaskBlock;
import alabaster.hearthandharvest.common.block.entity.container.CaskMenu;
import alabaster.hearthandharvest.common.block.entity.inventory.CaskItemHandler;
import alabaster.hearthandharvest.common.crafting.CaskRecipe;
import alabaster.hearthandharvest.common.registry.HHModRecipeTypes;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;
import vectorwing.farmersdelight.common.item.component.ItemStackWrapper;
import vectorwing.farmersdelight.common.registry.ModDataComponents;
import vectorwing.farmersdelight.common.utility.ItemUtils;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, bus = EventBusSubscriber.Bus.MOD)
public class CaskBlockEntity extends SyncedBlockEntity implements MenuProvider, Nameable, RecipeCraftingHolder, Clearable
{
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 4;
    public static final int FIRST_OUTPUT_SLOT = INPUT_SLOTS;
    public static final int INVENTORY_SIZE = INPUT_SLOTS + OUTPUT_SLOTS;

    private final ItemStackHandler inventory;
    private final IItemHandler inputHandler;
    private final IItemHandler outputHandler;
    private final Map<Direction, IItemHandler> sideHandlers = new EnumMap<>(Direction.class);

    private int ageTime;
    private int ageTimeTotal;
    private boolean sealed;
    private boolean aging;
    private int lastComparatorOutput;
    private Component customName;

    protected final ContainerData cookingPotData;
    private final Object2IntOpenHashMap<ResourceLocation> usedRecipeTracker;

    private final RecipeManager.CachedCheck<RecipeWrapper, CaskRecipe> quickCheck;

    public CaskBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.CASK.get(), pos, state);
        this.inventory = createHandler();
        this.inputHandler = new CaskItemHandler(inventory, Direction.UP, this::isSealed);
        this.outputHandler = new CaskItemHandler(inventory, Direction.DOWN, this::isSealed);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            this.sideHandlers.put(d, new CaskItemHandler(inventory, d, this::isSealed));
        }
        this.cookingPotData = createIntArray();
        this.usedRecipeTracker = new Object2IntOpenHashMap<>();
        this.quickCheck = RecipeManager.createCheck(HHModRecipeTypes.AGING.get());
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                HHModBlockEntities.CASK.get(),
                (be, context) -> {
                    if (context == null || context == Direction.UP) return be.inputHandler;
                    if (context == Direction.DOWN) return be.outputHandler;
                    return be.sideHandlers.get(context);
                }
        );
    }


    @Override
    public void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        if (inventory.getSlots() != INVENTORY_SIZE) inventory.setSize(INVENTORY_SIZE);
        ageTime = compound.getInt("AgeTime");
        ageTimeTotal = compound.getInt("AgeTimeTotal");
        sealed = compound.getBoolean("Sealed");
        aging = compound.getBoolean("Aging");
        if (compound.contains("CustomName", 8)) {
            customName = Component.Serializer.fromJson(compound.getString("CustomName"), registries);
        }
        CompoundTag compoundRecipes = compound.getCompound("RecipesUsed");
        for (String key : compoundRecipes.getAllKeys()) {
            usedRecipeTracker.put(ResourceLocation.parse(key), compoundRecipes.getInt(key));
        }
    }

    @Override
    public void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.putInt("AgeTime", ageTime);
        compound.putInt("AgeTimeTotal", ageTimeTotal);
        compound.putBoolean("Sealed", sealed);
        compound.putBoolean("Aging", aging);
        if (customName != null) {
            compound.putString("CustomName", Component.Serializer.toJson(customName, registries));
        }
        compound.put("Inventory", inventory.serializeNBT(registries));
        CompoundTag compoundRecipes = new CompoundTag();
        usedRecipeTracker.forEach((recipeId, craftedAmount) -> compoundRecipes.putInt(recipeId.toString(), craftedAmount));
        compound.put("RecipesUsed", compoundRecipes);
    }

    private CompoundTag writeItems(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.putBoolean("Sealed", sealed);
        compound.putBoolean("Aging", aging);
        return compound;
    }

    public static void cookingTick(Level level, BlockPos pos, BlockState state, CaskBlockEntity caskBlock) {
        if (level.isClientSide) return;

        caskBlock.syncSealedState();

        boolean didInventoryChange = false;
        int previousAgeTime = caskBlock.ageTime;
        int previousAgeTimeTotal = caskBlock.ageTimeTotal;

        if (!caskBlock.isSealed()) {
            caskBlock.ageTime = 0;
        } else if (caskBlock.hasInput()) {
            Optional<RecipeHolder<CaskRecipe>> recipe = caskBlock.getMatchingRecipe(new RecipeWrapper(caskBlock.inventory));
            if (recipe.isPresent() && caskBlock.canCook(recipe.get().value())) {
                didInventoryChange = caskBlock.processCooking(recipe.get(), caskBlock);
            } else {
                caskBlock.ageTime = 0;
            }
        } else {
            caskBlock.ageTime = 0;
        }

        boolean nowAging = caskBlock.ageTime > previousAgeTime;
        if (nowAging != caskBlock.aging) {
            caskBlock.aging = nowAging;
            didInventoryChange = true;
        }

        if (didInventoryChange) {
            caskBlock.inventoryChanged();
        } else if (caskBlock.ageTime != previousAgeTime || caskBlock.ageTimeTotal != previousAgeTimeTotal) {
            caskBlock.setChanged();
        }

        int comparator = caskBlock.getComparatorOutput();
        if (comparator != caskBlock.lastComparatorOutput) {
            caskBlock.lastComparatorOutput = comparator;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    private Optional<RecipeHolder<CaskRecipe>> getMatchingRecipe(RecipeWrapper inventoryWrapper) {
        if (level == null) return Optional.empty();
        return hasInput() ? quickCheck.getRecipeFor(inventoryWrapper, this.level) : Optional.empty();
    }

    private boolean hasInput() {
        for (int i = 0; i < INPUT_SLOTS; ++i) {
            if (!inventory.getStackInSlot(i).isEmpty()) return true;
        }
        return false;
    }

    protected boolean canCook(CaskRecipe recipe) {
        if (hasInput()) {
            ItemStack resultStack = assembleResult(recipe);
            if (resultStack.isEmpty()) {
                return false;
            } else {
                return findOutputSlot(resultStack) >= 0;
            }
        } else {
            return false;
        }
    }

    public boolean isSealed() {
        return sealed || isPowered();
    }

    public boolean isPowered() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    public void setSealed(boolean sealed) {
        if (!sealed && isPowered()) return;
        if (!sealed) this.ageTime = 0;
        this.sealed = sealed;
        syncSealedState();
        setChanged();
    }

    private void syncSealedState() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        boolean shouldSeal = isSealed();
        if (state.hasProperty(CaskBlock.SEALED) && state.getValue(CaskBlock.SEALED) != shouldSeal) {
            level.setBlock(worldPosition, state.setValue(CaskBlock.SEALED, shouldSeal), Block.UPDATE_ALL);
        }
    }

    public boolean isAging() {
        return aging;
    }

    public int getRemainingSeconds() {
        if (ageTimeTotal <= 0 || ageTime <= 0) return 0;
        int speed = agingSpeed();
        return (int) Math.min(Short.MAX_VALUE, ((long) (ageTimeTotal - ageTime) + speed - 1) / speed / 20L);
    }

    public int getComparatorOutput() {
        if (ageTimeTotal <= 0 || ageTime <= 0) return 0;
        return 1 + (int) Math.min(14L, (long) ageTime * 14L / ageTimeTotal);
    }

    public boolean isProcessingRecipe() {
        return ageTime > 0 && hasInput();
    }

    public int getCurrentLightLevel() {
        return level != null ? level.getBrightness(LightLayer.SKY, worldPosition) : 7;
    }

    public boolean processCooking(RecipeHolder<CaskRecipe> recipe, CaskBlockEntity cask) {
        if (level == null) return false;

        if (!advanceAging(recipe.value().getCookTime())) {
            return false;
        }

        ItemStack resultStack = assembleResult(recipe.value());
        int slot = findOutputSlot(resultStack);
        if (slot >= 0) {
            ItemStack stored = inventory.getStackInSlot(slot);
            if (stored.isEmpty()) {
                inventory.setStackInSlot(slot, resultStack.copy());
            } else {
                stored.grow(resultStack.getCount());
            }
        }
        cask.setRecipeUsed(recipe);

        for (int i = 0; i < INPUT_SLOTS; ++i) {
            ItemStack slotStack = inventory.getStackInSlot(i);
            if (!slotStack.isEmpty())
                slotStack.shrink(1);
        }
        return true;
    }

    private static final int PROGRESS_UNITS_PER_BASE_TICK = 2;

    private int agingSpeed() {
        int lightLevel = getCurrentLightLevel();
        if (lightLevel <= 5) return 4;
        if (lightLevel <= 10) return 2;
        return 1;
    }

    private boolean advanceAging(int baseTime) {
        ageTimeTotal = Math.max(1, baseTime) * PROGRESS_UNITS_PER_BASE_TICK;
        ageTime += agingSpeed();
        if (ageTime < ageTimeTotal) {
            return false;
        }
        ageTime = 0;
        return true;
    }

    protected void ejectIngredientRemainder(ItemStack remainderStack) {
        Direction direction = getBlockState().getValue(CaskBlock.FACING).getCounterClockWise();
        double x = worldPosition.getX() + 0.5 + (direction.getStepX() * 0.25);
        double y = worldPosition.getY() + 0.7;
        double z = worldPosition.getZ() + 0.5 + (direction.getStepZ() * 0.25);
        ItemUtils.spawnItemEntity(level, remainderStack, x, y, z,
                direction.getStepX() * 0.08F, 0.25F, direction.getStepZ() * 0.08F);
    }

    @Override
    public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
        if (recipe != null) {
            ResourceLocation recipeID = recipe.id();
            usedRecipeTracker.addTo(recipeID, 1);
        }
    }

    @Nullable
    @Override
    public RecipeHolder<?> getRecipeUsed() {
        return null;
    }

    @Override
    public void awardUsedRecipes(Player player, List<ItemStack> items) {
        List<RecipeHolder<?>> usedRecipes = getUsedRecipesAndPopExperience(player.level(), player.position());
        player.awardRecipes(usedRecipes);
        usedRecipeTracker.clear();
    }

    public List<RecipeHolder<?>> getUsedRecipesAndPopExperience(Level level, Vec3 pos) {
        List<RecipeHolder<?>> list = Lists.newArrayList();
        if (!(level instanceof ServerLevel serverLevel)) return list;
        for (Object2IntMap.Entry<ResourceLocation> entry : usedRecipeTracker.object2IntEntrySet()) {
            serverLevel.getRecipeManager().byKey(entry.getKey()).ifPresent((recipe) -> {
                list.add(recipe);
                splitAndSpawnExperience(serverLevel, pos, entry.getIntValue(), ((CaskRecipe) recipe.value()).getExperience());
            });
        }

        return list;
    }

    private static void splitAndSpawnExperience(ServerLevel level, Vec3 pos, int craftedAmount, float experience) {
        int expTotal = Mth.floor((float) craftedAmount * experience);
        float expFraction = Mth.frac((float) craftedAmount * experience);
        if (expFraction != 0.0F && Math.random() < (double) expFraction) {
            ++expTotal;
        }

        ExperienceOrb.award(level, pos, expTotal);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getMeal() {
        for (int slot = FIRST_OUTPUT_SLOT; slot < INVENTORY_SIZE; ++slot) {
            ItemStack stored = inventory.getStackInSlot(slot);
            if (!stored.isEmpty()) return stored;
        }
        return ItemStack.EMPTY;
    }

    private ItemStack assembleResult(CaskRecipe recipe) {
        ItemStack result = recipe.getResultItem(this.level.registryAccess());
        if (result.isEmpty() || recipe.getIngredients().size() != 1) return result;
        ItemStack input = firstInput();
        if (input.isEmpty()) return result;
        ItemStack out = input.transmuteCopy(result.getItem(), result.getCount());
        out.applyComponents(result.getComponentsPatch());
        return out;
    }

    private ItemStack firstInput() {
        for (int i = 0; i < INPUT_SLOTS; ++i) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    private int findOutputSlot(ItemStack result) {
        for (int slot = FIRST_OUTPUT_SLOT; slot < INVENTORY_SIZE; ++slot) {
            ItemStack stored = inventory.getStackInSlot(slot);
            if (stored.isEmpty()) return slot;
            if (ItemStack.isSameItemSameComponents(stored, result)
                    && stored.getCount() + result.getCount() <= Math.min(inventory.getSlotLimit(slot), result.getMaxStackSize())) {
                return slot;
            }
        }
        return -1;
    }

    public NonNullList<ItemStack> getDroppableInventory() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int i = 0; i < INVENTORY_SIZE; ++i) {
            drops.add(inventory.getStackInSlot(i));
        }
        return drops;
    }

    @Override
    public Component getName() {
        return customName != null ? customName : Component.translatable("container.hearthandharvest.cask");
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    @Nullable
    public Component getCustomName() {
        return customName;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory player, Player entity) {
        return new CaskMenu(id, player, this, cookingPotData);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return writeItems(new CompoundTag(), registries);
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        this.customName = componentInput.get(DataComponents.CUSTOM_NAME);
        getInventory().setStackInSlot(FIRST_OUTPUT_SLOT, componentInput.getOrDefault(ModDataComponents.MEAL, ItemStackWrapper.EMPTY).getStack());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.customName);
        if (!getMeal().isEmpty()) {
            components.set(ModDataComponents.MEAL, new ItemStackWrapper(getMeal()));
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("CustomName");
        tag.remove("meal");
    }

    private ItemStackHandler createHandler() {
        return new ItemStackHandler(INVENTORY_SIZE)
        {
            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
    }

    public static final int PROGRESS_SCALE = 1000;

    private ContainerData createIntArray() {
        return new ContainerData()
        {
            @Override
            public int get(int index) {
                int total = CaskBlockEntity.this.ageTimeTotal;
                return switch (index) {
                    case 0 -> total <= 0 ? 0 : (int) Math.min(PROGRESS_SCALE, (long) CaskBlockEntity.this.ageTime * PROGRESS_SCALE / total);
                    case 1 -> total <= 0 ? 0 : PROGRESS_SCALE;
                    case 2 -> CaskBlockEntity.this.ageTime % Short.MAX_VALUE;
                    case 3 -> CaskBlockEntity.this.getRemainingSeconds();
                    case 4 -> CaskBlockEntity.this.isSealed() ? 1 : 0;
                    case 5 -> CaskBlockEntity.this.isPowered() ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> CaskBlockEntity.this.ageTime = value;
                    case 1 -> CaskBlockEntity.this.ageTimeTotal = value;
                }
            }

            @Override
            public int getCount() {
                return 6;
            }
        };
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
    }
}