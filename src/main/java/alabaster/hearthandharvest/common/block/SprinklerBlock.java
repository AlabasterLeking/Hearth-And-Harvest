package alabaster.hearthandharvest.common.block;

import alabaster.hearthandharvest.common.block.entity.SprinklerBlockEntity;
import alabaster.hearthandharvest.common.fluid.HHFluidHandling;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.tag.HHModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SprinklerBlock extends BaseEntityBlock {

    public static final MapCodec<SprinklerBlock> CODEC = simpleCodec(SprinklerBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 8, 14),
            Block.box(7, 8, 7, 9, 13, 9),
            Block.box(1, 9, 6, 15, 13, 10),
            Block.box(6, 9, 1, 10, 13, 15)
    );

    public SprinklerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof SprinklerBlockEntity be)) return 0;
        return HHFluidHandling.comparatorOutput(be.tank);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof SprinklerBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        boolean fertilizer = stack.is(HHModTags.BONEMEAL_SUBSTITUTES);
        if (level.isClientSide()) {
            return fertilizer || FluidUtil.getFluidHandler(stack).isPresent()
                    ? ItemInteractionResult.sidedSuccess(true)
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (HHFluidHandling.useOnTank(level, pos, player, hand, be.tank, null).consumesAction())
            return ItemInteractionResult.sidedSuccess(false);

        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(false);

        if (fertilizer && be.addFertilizer(stack, player.getAbilities().instabuild) > 0)
            return ItemInteractionResult.sidedSuccess(false);

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SprinklerBlockEntity be)) return InteractionResult.PASS;

        if (player.isShiftKeyDown()) {
            be.cycleRadius();
            if (!level.isClientSide()) {
                int side = be.getRadius() * 2 + 1;
                player.displayClientMessage(Component.translatable("tooltip.hearthandharvest.sprinkler.range", side, side), true);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, 1.4F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (level.isClientSide()) {
            be.showArea();
            return InteractionResult.SUCCESS;
        }

        if (!ModList.get().isLoaded("jade")) {
            player.displayClientMessage(Component.translatable("tooltip.hearthandharvest.sprinkler.status",
                    be.tank.getFluidAmount(), SprinklerBlockEntity.CAPACITY, fertilizerComponent(be.getFertilizer())), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int water = stack.getOrDefault(HHModDataComponents.WATER_LEVEL.get(), 0);
        if (water > 0) tooltip.add(Component.translatable("tooltip.hearthandharvest.sprinkler.water", water, SprinklerBlockEntity.CAPACITY).withStyle(ChatFormatting.GRAY));
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null && !contents.copyOne().isEmpty()) {
            tooltip.add(Component.translatable("tooltip.hearthandharvest.sprinkler.fertilizer", fertilizerComponent(contents.copyOne())).withStyle(ChatFormatting.GRAY));
        }
        Integer range = stack.get(HHModDataComponents.SPRINKLER_RANGE.get());
        if (range != null) {
            int side = range * 2 + 1;
            tooltip.add(Component.translatable("tooltip.hearthandharvest.sprinkler.range", side, side).withStyle(ChatFormatting.GRAY));
        }
    }

    public static Component fertilizerComponent(ItemStack fertilizer) {
        return fertilizer.isEmpty()
                ? Component.translatable("tooltip.hearthandharvest.sprinkler.fertilizer_none")
                : Component.translatable("tooltip.hearthandharvest.sprinkler.fertilizer_count", fertilizer.getCount(), fertilizer.getHoverName());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SprinklerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        BlockEntityTicker<SprinklerBlockEntity> ticker = level.isClientSide() ? SprinklerBlockEntity::clientTick : SprinklerBlockEntity::serverTick;
        return createTickerHelper(type, HHModBlockEntities.SPRINKLER.get(), ticker);
    }
}