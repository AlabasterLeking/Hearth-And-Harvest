package alabaster.hearthandharvest.common.item;

import java.util.List;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.block.entity.SprinklerBlockEntity;
import alabaster.hearthandharvest.common.block.entity.WateringCanBlockEntity;
import alabaster.hearthandharvest.common.fluid.HHFluidHandling;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

import javax.annotation.Nullable;

public class WateringCanItem extends Item {

    // Maximum water and bone meal charges.
    public static final int MAX_WATER = 64;
    public static final int MAX_BONEMEAL = 32;
    private static final int POUR_DELAY = 6;
    private static final int POUR_INTERVAL = 20;
    private static final float WATER_GROWTH_CHANCE = 0.33F;
    public static final int RAIN_FILL_INTERVAL = 40;
    private static final float RAIN_OXIDATION_CHANCE = 0.005F;
    public static final int FERTILIZER_BAR_COLOR = 0xFF55C93A;
    public static final int FERTILIZER_BAR_BACKGROUND = 0x64000000;
    public static final float SWAY_SPEED = Mth.TWO_PI / 30.0F;

    private static final int[][] AREA_OFFSETS = {
            {0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public WateringCanItem(Properties properties) {
        super(properties.component(HHModDataComponents.WATER_LEVEL, 0).component(HHModDataComponents.BONEMEAL_LEVEL, 0)
                .component(HHModDataComponents.FERTILIZER_ITEM, Items.AIR).stacksTo(1));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getWaterCharge(stack) > 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x0437F2;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getWaterCharge(stack) / MAX_WATER);
    }

    public static int getFertilizerBarWidth(ItemStack stack) {
        return Math.round(13.0F * stack.getOrDefault(HHModDataComponents.BONEMEAL_LEVEL, 0) / MAX_BONEMEAL);
    }
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSecondaryUseActive() || getWaterCharge(stack) >= MAX_WATER) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.WATER_CAULDRON)) {
            if (!level.isClientSide()) {
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                fill(level, pos, stack, MAX_WATER);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            if (!level.isClientSide()) fill(level, pos, stack, MAX_WATER);
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, context.getClickedFace());
        if (handler == null) return InteractionResult.PASS;
        FluidStack request = new FluidStack(Fluids.WATER, toMillibuckets(MAX_WATER - getWaterCharge(stack)));
        FluidStack available = handler.drain(request, IFluidHandler.FluidAction.SIMULATE);
        if (available.isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            FluidStack drained = handler.drain(request, IFluidHandler.FluidAction.EXECUTE);
            fill(level, pos, stack, toCharges(drained.getAmount()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        if (!placeContext.canPlace()) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = placeContext.getClickedPos();
        BlockState state = WateringCans.blockFor(this).getStateForPlacement(placeContext);
        if (state == null || !level.isUnobstructed(state, pos, CollisionContext.of(player))) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
            if (level.getBlockEntity(pos) instanceof WateringCanBlockEntity can) can.setCan(context.getItemInHand());
            level.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack canStack = player.getItemInHand(hand);

        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhandStack = player.getOffhandItem();

            if (offhandStack.is(HHModTags.BONEMEAL_SUBSTITUTES)) {
                Item offhandItem = offhandStack.getItem();
                int currentBonemeal = getBoneMealCharge(canStack);
                Item loadedItem = getFertilizerItem(canStack);
                // Once charged, the can only accepts more of the same item until it empties out.
                boolean typeMatches = currentBonemeal == 0 || loadedItem == offhandItem;

                if (currentBonemeal < MAX_BONEMEAL) {
                    if (typeMatches) {
                        if (!level.isClientSide()) {
                            offhandStack.consume(1, player);
                            setBoneMealCharge(canStack, currentBonemeal + 1);
                            setFertilizerItem(canStack, offhandItem);
                            level.playSound(null, player.blockPosition(), SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.8F, 1.0F);
                            if (level instanceof ServerLevel serverLevel) {
                                double x = player.getX();
                                double y = player.getY() + 0.8;
                                double z = player.getZ();
                                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 10, 0.5, 0.4, 0.5, 0.05);
                            }
                        }
                        return InteractionResultHolder.sidedSuccess(canStack, level.isClientSide());
                    } else if (!level.isClientSide()) {
                        player.displayClientMessage(
                                Component.translatable("tooltip.hearthandharvest.watering_can.wrong_fertilizer",
                                        loadedItem.getDefaultInstance().getHoverName()),
                                true
                        );
                    }
                }
            }

            BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState targetState = level.getBlockState(pos);

                if (level.getFluidState(pos).is(FluidTags.WATER)) {
                    if (getWaterCharge(canStack) < MAX_WATER) {
                        if (!level.isClientSide()) fill(level, pos, canStack, MAX_WATER);
                        return InteractionResultHolder.sidedSuccess(canStack, level.isClientSide());
                    }
                }

                // Extinguish fire or any LIT block
                if (isExtinguishable(targetState)) {
                    if (getWaterCharge(canStack) > 0) {
                        if (!level.isClientSide()) {
                            if (targetState.getBlock() == Blocks.FIRE) {
                                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                            } else {
                                level.setBlock(pos, targetState.setValue(CampfireBlock.LIT, false), 3);
                            }
                            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
                            consumeWater(canStack);
                        }
                        return InteractionResultHolder.sidedSuccess(canStack, level.isClientSide());
                    }
                }
            }

            if (player.isInWater() && getWaterCharge(canStack) < MAX_WATER) {
                if (!level.isClientSide()) fill(level, player.blockPosition(), canStack, MAX_WATER);
                return InteractionResultHolder.sidedSuccess(canStack, level.isClientSide());
            }

            if (getWaterCharge(canStack) > 0) {
                player.startUsingItem(hand);
                if (!level.isClientSide()) {
                    level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.5F, 1.4F);
                }
                return InteractionResultHolder.consume(canStack);
            }
        }
        return InteractionResultHolder.pass(canStack);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack waxed = wax(stack, slot.getItem(), player);
        if (waxed != null) {
            slot.set(slot.getItem().copyWithCount(slot.getItem().getCount() - 1));
            player.containerMenu.setCarried(waxed);
            return true;
        }
        ItemStack remainder = absorb(stack, slot.getItem(), player);
        if (remainder == null) return false;
        slot.set(remainder);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack waxed = wax(stack, other, player);
        if (waxed != null) {
            access.set(other.copyWithCount(other.getCount() - 1));
            slot.set(waxed);
            return true;
        }
        ItemStack remainder = absorb(stack, other, player);
        if (remainder == null) return false;
        access.set(remainder);
        return true;
    }

    @Nullable
    private ItemStack wax(ItemStack can, ItemStack other, Player player) {
        if (!other.is(Items.HONEYCOMB)) return null;
        Item waxed = WateringCans.waxed(can.getItem()).orElse(null);
        if (waxed == null) return null;
        player.playSound(SoundEvents.HONEYCOMB_WAX_ON, 1.0F, 1.0F);
        return can.transmuteCopy(waxed, 1);
    }

    @Nullable
    private ItemStack absorb(ItemStack can, ItemStack other, Player player) {
        if (other.isEmpty()) return null;
        if (other.is(HHModTags.BONEMEAL_SUBSTITUTES)) {
            int current = getBoneMealCharge(can);
            if (current >= MAX_BONEMEAL || (current > 0 && getFertilizerItem(can) != other.getItem())) return null;
            int added = Math.min(MAX_BONEMEAL - current, other.getCount());
            setBoneMealCharge(can, current + added);
            setFertilizerItem(can, other.getItem());
            player.playSound(SoundEvents.BONE_MEAL_USE, 0.8F, 1.0F);
            return other.copyWithCount(other.getCount() - added);
        }
        int missing = MAX_WATER - getWaterCharge(can);
        if (missing <= 0 || other.getCount() != 1) return null;
        ItemStack container = other.copy();
        IFluidHandlerItem handler = container.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) return null;
        FluidStack drained = handler.drain(new FluidStack(Fluids.WATER, toMillibuckets(missing)), IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) drained = handler.drain(new FluidStack(Fluids.WATER, HHFluidHandling.MB_BUCKET), IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) return null;
        addWater(can, toCharges(drained.getAmount()));
        player.playSound(SoundEvents.BUCKET_FILL, 1.0F, 1.0F);
        return handler.getContainer();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || level.getGameTime() % RAIN_FILL_INTERVAL != 0) return;
        if (!level.isRainingAt(BlockPos.containing(entity.getEyePosition()))) return;
        if (Config.WATERING_CAN_RAIN_FILL.get()) addWater(stack, 1);
        if (!Config.WATERING_CAN_WEATHERING.get() || !(entity instanceof Player player) || player.isUsingItem() || level.random.nextFloat() >= RAIN_OXIDATION_CHANCE) return;
        WateringCans.next(this).ifPresent(next -> replace(player.getInventory(), stack, stack.transmuteCopy(next, 1)));
    }

    private static void replace(Inventory inventory, ItemStack stack, ItemStack replacement) {
        for (List<ItemStack> list : List.of(inventory.items, inventory.armor, inventory.offhand)) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i) == stack) {
                    list.set(i, replacement);
                    return;
                }
            }
        }
    }

    public static boolean addWater(ItemStack stack, int amount) {
        int water = stack.getOrDefault(HHModDataComponents.WATER_LEVEL, 0);
        if (water >= MAX_WATER) return false;
        stack.set(HHModDataComponents.WATER_LEVEL, Math.min(MAX_WATER, water + amount));
        return true;
    }

    private void fill(Level level, BlockPos pos, ItemStack stack, int amount) {
        addWater(stack, amount);
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static int toMillibuckets(int charges) {
        return Mth.positiveCeilDiv(charges * HHFluidHandling.MB_BUCKET, MAX_WATER);
    }

    private static int toCharges(int millibuckets) {
        return Mth.positiveCeilDiv(millibuckets * MAX_WATER, HHFluidHandling.MB_BUCKET);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(entity instanceof Player player)) return;
        if (getWaterCharge(stack) <= 0) {
            player.stopUsingItem();
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) return;

        int ticksUsed = getUseDuration(stack, entity) - remainingUseDuration;
        if (ticksUsed < POUR_DELAY) return;

        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        boolean onBlock = hitResult.getType() == HitResult.Type.BLOCK;

        float sway = Mth.sin(ticksUsed * SWAY_SPEED);
        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0, look.z).normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        if (onBlock) {
            BlockPos base = plantLayer(level, hitResult.getBlockPos());
            Vec3 sprinkle = Vec3.atBottomCenterOf(base).add(right.scale(-sway * 1.1)).add(0, 1.0, 0);
            serverLevel.sendParticles(ParticleTypes.FALLING_WATER, sprinkle.x, sprinkle.y, sprinkle.z, 4, 0.35, 0.05, 0.35, 0);
        }

        if (onBlock && (ticksUsed - POUR_DELAY) % POUR_INTERVAL == 0) {
            BlockPos base = plantLayer(level, hitResult.getBlockPos());
            int fertilizerUsed = pour(serverLevel, base, getBoneMealCharge(stack));
            if (fertilizerUsed >= 0) {
                consumeWater(stack);
                if (fertilizerUsed > 0) {
                    consumeFertilizer(stack, fertilizerUsed);
                    level.playSound(null, base, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
                }
                level.playSound(null, base, SoundEvents.WEATHER_RAIN, SoundSource.PLAYERS, 0.4F, 1.6F);
            }
        }
    }

    private BlockPos plantLayer(Level level, BlockPos pos) {
        return isPlant(level, pos, level.getBlockState(pos)) ? pos : pos.above();
    }

    private boolean isPlant(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        boolean growable = block instanceof BonemealableBlock || state.is(BlockTags.CROPS) || block instanceof SugarCaneBlock || block instanceof CactusBlock;
        return growable && !state.isCollisionShapeFullBlock(level, pos);
    }

    private int pour(ServerLevel level, BlockPos base, int charges) {
        boolean watered = false;
        int used = 0;
        BlockPos.MutableBlockPos plantPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos soilPos = new BlockPos.MutableBlockPos();

        for (int[] offset : AREA_OFFSETS) {
            plantPos.set(base.getX() + offset[0], base.getY(), base.getZ() + offset[1]);
            soilPos.set(plantPos.getX(), plantPos.getY() - 1, plantPos.getZ());

            if (harden(level, plantPos) | harden(level, soilPos)) watered = true;

            BlockState soilState = level.getBlockState(soilPos);
            if (soilState.hasProperty(FarmBlock.MOISTURE)) {
                watered = true;
                if (soilState.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                    level.setBlock(soilPos, soilState.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
                }
            }

            BlockState state = level.getBlockState(plantPos);
            if (!isPlant(level, plantPos, state)) continue;
            watered = true;

            if (used < charges && state.getBlock() instanceof BonemealableBlock growable && growable.isValidBonemealTarget(level, plantPos, state)) {
                used++;
                if (growable.isBonemealSuccess(level, level.random, plantPos, state)) {
                    growable.performBonemeal(level, level.random, plantPos, state);
                    level.levelEvent(2005, plantPos, 0);
                }
            } else if (state.isRandomlyTicking() && level.random.nextFloat() < WATER_GROWTH_CHANCE) {
                state.randomTick(level, plantPos, level.random);
                if (level.getBlockState(plantPos) != state) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, plantPos.getX() + 0.5, plantPos.getY() + 0.5, plantPos.getZ() + 0.5, 3, 0.25, 0.25, 0.25, 0);
                }
            }
        }

        AABB area = new AABB(base.getX() - 1, base.getY() - 1, base.getZ() - 1, base.getX() + 2, base.getY() + 2, base.getZ() + 2);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isOnFire)) {
            target.clearFire();
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.PLAYERS, 0.7F, 1.6F);
            watered = true;
        }

        return watered ? used : -1;
    }

    private boolean harden(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ConcretePowderBlock)) return false;
        BlockState concrete = SprinklerBlockEntity.hardened(state);
        if (concrete == null) return false;
        level.setBlockAndUpdate(pos, concrete);
        return true;
    }

    private boolean isExtinguishable(BlockState state) {
        // Check for blocks with the LIT property
        if (state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
            return true; // Campfires or any block with LIT property
        }
        if (state.getBlock() == Blocks.FIRE) {
            return true; // Fire block
        }
        return false;
    }

    private void consumeWater(ItemStack stack) {
        int water = stack.getOrDefault(HHModDataComponents.WATER_LEVEL, 0);
        stack.set(HHModDataComponents.WATER_LEVEL, Math.max(0, water - 1));
    }

    private void consumeFertilizer(ItemStack stack, int used) {
        int boneMeal = stack.getOrDefault(HHModDataComponents.BONEMEAL_LEVEL, 0);
        int newBoneMeal = Math.max(0, boneMeal - used);
        stack.set(HHModDataComponents.BONEMEAL_LEVEL, newBoneMeal);
        if (newBoneMeal <= 0) {
            stack.set(HHModDataComponents.FERTILIZER_ITEM, Items.AIR);
        }
    }

    private int getWaterCharge(ItemStack stack) {
        return stack.getOrDefault(HHModDataComponents.WATER_LEVEL, 0);
    }

    private int getBoneMealCharge(ItemStack stack) {
        return stack.getOrDefault(HHModDataComponents.BONEMEAL_LEVEL, 0);
    }

    private void setBoneMealCharge(ItemStack stack, int value) {
        stack.set(HHModDataComponents.BONEMEAL_LEVEL, value);
    }

    private Item getFertilizerItem(ItemStack stack) {
        return stack.getOrDefault(HHModDataComponents.FERTILIZER_ITEM, Items.AIR);
    }

    private void setFertilizerItem(ItemStack stack, Item item) {
        stack.set(HHModDataComponents.FERTILIZER_ITEM, item);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        int waterLevel = getWaterCharge(stack);
        int boneMealLevel = getBoneMealCharge(stack);
        Item fertilizerItem = getFertilizerItem(stack);

        Component fertilizerLabel = fertilizerItem == Items.AIR
                ? Component.translatable("tooltip.hearthandharvest.watering_can.bone_meal")
                : Component.translatable("tooltip.hearthandharvest.watering_can.fertilizer",
                fertilizerItem.getDefaultInstance().getHoverName());

        tooltipComponents.add(
                Component.translatable("tooltip.hearthandharvest.watering_can.water")
                        .append(Component.literal(": " + waterLevel + " / " + MAX_WATER))
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)
        );
        tooltipComponents.add(
                fertilizerLabel.copy()
                        .append(Component.literal(": " + boneMealLevel + " / " + MAX_BONEMEAL))
                        .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
        tooltipComponents.add(Component.translatable("tooltip.hearthandharvest.watering_can.refill").withStyle(ChatFormatting.DARK_GRAY));

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}