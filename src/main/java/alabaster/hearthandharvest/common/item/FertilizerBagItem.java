package alabaster.hearthandharvest.common.item;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.block.IHarvestable;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

public class FertilizerBagItem extends Item {

    public static final int STARTING_CHARGES = 4;
    public static final int MAX_CHARGES = 16;
    public static final int CHARGES_PER_MANURE = 2;
    private static final int SAPLING_COST = 2;
    private static final int MAX_COLUMN_HEIGHT = 3;
    private static final int MAX_GROWTH_STEPS = 16;

    public FertilizerBagItem(Properties properties) {
        super(properties);
    }

    public static int getCharges(ItemStack stack) {
        return stack.getOrDefault(HHModDataComponents.FERTILIZER_CHARGES, 0);
    }

    private static void setCharges(ItemStack stack, int charges) {
        stack.set(HHModDataComponents.FERTILIZER_CHARGES, Math.max(0, Math.min(MAX_CHARGES, charges)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (!canFertilize(level, pos, state)) return InteractionResult.PASS;

        int cost = state.getBlock() instanceof SaplingBlock ? SAPLING_COST : 1;
        boolean creative = player != null && player.getAbilities().instabuild;
        if (!creative && getCharges(stack) < cost) {
            if (level.isClientSide && player != null) {
                player.displayClientMessage(Component.translatable("tooltip.hearthandharvest.fertilizer_bag.empty"), true);
            }
            return InteractionResult.FAIL;
        }

        if (level.isClientSide) {
            BoneMealItem.addGrowthParticles(level, pos, 15);
            level.playSound(player, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.sidedSuccess(true);
        }

        if (!(level instanceof ServerLevel serverLevel) || !fertilize(serverLevel, pos, state)) return InteractionResult.PASS;

        if (!creative) setCharges(stack, getCharges(stack) - cost);
        if (player != null) HHSimpleTrigger.trigger(HHModTriggers.FERTILIZER_GREW_CROP.get(), player);
        return InteractionResult.sidedSuccess(false);
    }

    private static boolean fertilize(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();

        if (block instanceof TrellisBlock) return TrellisBlock.growFully(level, pos, state);

        if (block instanceof SaplingBlock sapling) {
            if (state.hasProperty(BlockStateProperties.STAGE)) {
                state = state.setValue(BlockStateProperties.STAGE, 1);
                level.setBlock(pos, state, Block.UPDATE_ALL);
            }
            sapling.performBonemeal(level, level.random, pos, state);
            return !level.getBlockState(pos).is(block);
        }

        if (block instanceof StemBlock) {
            level.setBlock(pos, state.setValue(BlockStateProperties.AGE_7, 7), Block.UPDATE_ALL);
            for (int i = 0; i < MAX_GROWTH_STEPS; i++) {
                BlockState current = level.getBlockState(pos);
                if (!(current.getBlock() instanceof StemBlock)) break;
                current.randomTick(level, pos, level.random);
            }
            return true;
        }

        if (block instanceof CropBlock crop) {
            if (crop.isMaxAge(state)) return false;
            level.setBlock(pos, crop.getStateForAge(crop.getMaxAge()), Block.UPDATE_ALL);
            return true;
        }

        if (block instanceof SugarCaneBlock || block instanceof CactusBlock) return growColumn(level, pos, block, false);

        if (block instanceof NetherWartBlock) {
            if (state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE) return false;
            level.setBlock(pos, state.setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE), Block.UPDATE_ALL);
            return true;
        }

        if (block instanceof IHarvestable && block instanceof BonemealableBlock bonemealable) {
            boolean grew = false;
            for (int i = 0; i < MAX_GROWTH_STEPS; i++) {
                BlockState current = level.getBlockState(pos);
                if (!(current.getBlock() instanceof BonemealableBlock) || !bonemealable.isValidBonemealTarget(level, pos, current)) break;
                bonemealable.performBonemeal(level, level.random, pos, current);
                grew = true;
            }
            return grew;
        }

        if (block instanceof BonemealableBlock bonemealable && bonemealable.isValidBonemealTarget(level, pos, state)) {
            bonemealable.performBonemeal(level, level.random, pos, state);
            return true;
        }
        return false;
    }

    private static boolean canFertilize(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof TrellisBlock) {
            TrellisPlant plant = TrellisBlock.getPlant(level, pos, state);
            return plant != null && !plant.isMature(TrellisBlock.getAge(level, pos, state));
        }
        if (block instanceof SaplingBlock || block instanceof StemBlock) return true;
        if (block instanceof CropBlock crop) return !crop.isMaxAge(state);
        if (block instanceof SugarCaneBlock || block instanceof CactusBlock) return growColumn(level, pos, block, true);
        if (block instanceof NetherWartBlock) return state.getValue(NetherWartBlock.AGE) < NetherWartBlock.MAX_AGE;
        return block instanceof BonemealableBlock bonemealable && bonemealable.isValidBonemealTarget(level, pos, state);
    }

    private static boolean growColumn(Level level, BlockPos pos, Block block, boolean simulate) {
        BlockPos bottom = pos;
        while (level.getBlockState(bottom.below()).is(block)) bottom = bottom.below();
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(block)) top = top.above();

        int height = top.getY() - bottom.getY() + 1;
        BlockPos next = top.above();
        boolean grew = false;
        while (height < MAX_COLUMN_HEIGHT && level.isEmptyBlock(next) && block.defaultBlockState().canSurvive(level, next)) {
            if (simulate) return true;
            level.setBlockAndUpdate(next, block.defaultBlockState());
            grew = true;
            height++;
            next = next.above();
        }
        return grew;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack bag, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack fertilizer = slot.getItem();
        int used = fertilizerToAdd(bag, fertilizer);
        if (used <= 0) return false;
        int charges = used * chargesPer(fertilizer);
        fertilizer.shrink(used);
        slot.set(fertilizer.isEmpty() ? ItemStack.EMPTY : fertilizer);
        refill(bag, charges, player);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack bag, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        int used = fertilizerToAdd(bag, other);
        if (used <= 0) return false;
        int charges = used * chargesPer(other);
        other.shrink(used);
        access.set(other.isEmpty() ? ItemStack.EMPTY : other);
        refill(bag, charges, player);
        return true;
    }

    private static int chargesPer(ItemStack fertilizer) {
        return fertilizer.is(HHModItems.MANURE.get()) ? CHARGES_PER_MANURE : 1;
    }

    private static int fertilizerToAdd(ItemStack bag, ItemStack fertilizer) {
        if (!fertilizer.is(HHModTags.BONEMEAL_SUBSTITUTES)) return 0;
        int missing = MAX_CHARGES - getCharges(bag);
        if (missing <= 0) return 0;
        int per = chargesPer(fertilizer);
        return Math.min(fertilizer.getCount(), (missing + per - 1) / per);
    }

    private static void refill(ItemStack bag, int charges, Player player) {
        setCharges(bag, getCharges(bag) + charges);
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getCharges(stack) < MAX_CHARGES;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getCharges(stack) / MAX_CHARGES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x6FA83A;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hearthandharvest.fertilizer_bag.charges", getCharges(stack), MAX_CHARGES).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.hearthandharvest.fertilizer_bag.refill").withStyle(ChatFormatting.DARK_GRAY));
    }
}
