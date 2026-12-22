package alabaster.hearthandharvest.common.block;

import alabaster.hearthandharvest.common.block.entity.ScarecrowBlockEntity;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;

public class ScarecrowBlock extends BaseEntityBlock {
    public static final MapCodec<ScarecrowBlock> CODEC = simpleCodec(ScarecrowBlock::new);
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    public static final BooleanProperty HAUNTED = BooleanProperty.create("haunted");
    public static final BooleanProperty SHEARED = BooleanProperty.create("sheared");
    public static final EnumProperty<LegacyFacing> LEGACY_FACING = EnumProperty.create("facing", LegacyFacing.class);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    protected static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

    public ScarecrowBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(ROTATION, 0).setValue(HAUNTED, false).setValue(SHEARED, false).setValue(LEGACY_FACING, LegacyFacing.NONE).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public static float facingYaw(int rotation) {
        return RotationSegment.convertToDegrees(rotation);
    }

    public static BlockState migrate(BlockState state) {
        LegacyFacing facing = state.getValue(LEGACY_FACING);
        if (facing == LegacyFacing.NONE) return state;
        return state.setValue(ROTATION, facing.rotation).setValue(LEGACY_FACING, LegacyFacing.NONE);
    }

    public static boolean isUpper(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER;
    }

    public static boolean hasUpper(Level level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return above.getBlock() instanceof ScarecrowBlock && isUpper(above);
    }

    public static void haunt(ServerLevel level, BlockPos pos, BlockState state, @Nullable ServerPlayer cause) {
        if (isUpper(state)) {
            pos = pos.below();
            state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ScarecrowBlock) || isUpper(state)) return;
        }
        if (state.getValue(HAUNTED)) return;
        level.setBlock(pos, state.setValue(HAUNTED, true), Block.UPDATE_ALL);
        ScarecrowBlockEntity.track(level, pos);
        if (cause != null) {
            HHModTriggers.HAUNTED_SCARECROW.get().trigger(cause);
        } else {
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D) < 16.0D * 16.0D) HHModTriggers.HAUNTED_SCARECROW.get().trigger(player);
            }
        }
        level.playSound(null, pos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.BLOCKS, 1.0F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.6D, pos.getZ() + 0.5D, 12, 0.3D, 0.4D, 0.3D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 8, 0.25D, 0.5D, 0.25D, 0.01D);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (isUpper(state)) {
            BlockState lower = level.getBlockState(pos.below());
            if (!lower.is(this) || isUpper(lower)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            return useItemOn(stack, lower, level, pos.below(), player, hand, hit);
        }
        if (!state.getValue(HAUNTED)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean shearing = stack.is(Tags.Items.TOOLS_SHEAR) && !state.getValue(SHEARED);
        boolean stuffing = stack.is(Items.HAY_BLOCK) && state.getValue(SHEARED);
        if (!shearing && !stuffing) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) {
            if (ScarecrowBlockEntity.isNight(level)) {
                resist(server, pos, player);
            } else if (shearing) {
                shear(server, pos, state);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                cure(server, pos, state, player);
                stack.consume(1, player);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void resist(ServerLevel level, BlockPos pos, Player player) {
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.8F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D, 3, 0.2D, 0.3D, 0.2D, 0.01D);
        player.displayClientMessage(Component.translatable("block.hearthandharvest.scarecrow.haunted.resist").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC), true);
    }

    private static void shear(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(SHEARED, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 15, 0.3D, 0.4D, 0.3D, 0.05D);
    }

    private static void cure(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        level.setBlock(pos, state.setValue(HAUNTED, false).setValue(SHEARED, false), Block.UPDATE_ALL);
        ScarecrowBlockEntity.untrack(level, pos);
        if (level.getBlockEntity(pos) instanceof ScarecrowBlockEntity scarecrow) scarecrow.release(level);
        if (player instanceof ServerPlayer serverPlayer) HHModTriggers.SCARECROW_CURED.get().trigger(serverPlayer);
        level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.playSound(null, pos, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.BLOCKS, 0.6F, 1.4F);
        level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D, 16, 0.25D, 0.5D, 0.25D, 0.04D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 15, 0.3D, 0.4D, 0.3D, 0.05D);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (isUpper(state)) return;
        if (state.getValue(HAUNTED)) ScarecrowBlockEntity.track(level, pos);
        if (hasUpper(level, pos)) {
            BlockState upper = state.setValue(HALF, DoubleBlockHalf.UPPER);
            if (level.getBlockState(pos.above()) != upper) level.setBlock(pos.above(), upper, Block.UPDATE_ALL);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!isUpper(state)) level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && isUpper(state)) {
            BlockState lower = level.getBlockState(pos.below());
            if (lower.is(this) && !isUpper(lower)) level.destroyBlock(pos.below(), false, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            boolean upper = isUpper(state);
            BlockPos otherPos = upper ? pos.below() : pos.above();
            BlockState other = level.getBlockState(otherPos);
            if (other.is(this) && isUpper(other) != upper) level.destroyBlock(otherPos, upper);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (state.getValue(HAUNTED)) stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(HAUNTED, true));
        return stack;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isUpper(state) ? RenderShape.INVISIBLE : RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context)) return null;
        return defaultBlockState().setValue(ROTATION, RotationSegment.convertToSegment(context.getRotation() + 180.0F));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (isUpper(state)) {
            BlockState lower = level.getBlockState(pos.below());
            if (!lower.is(this) || isUpper(lower)) return InteractionResult.PASS;
            return useWithoutItem(lower, level, pos.below(), player, hit);
        }
        if (!level.isClientSide) {
            BlockState current = migrate(state);
            level.setBlock(pos, current.setValue(ROTATION, (current.getValue(ROTATION) + 1) % 16), Block.UPDATE_ALL);
            SoundType sound = state.getSoundType(level, pos, player);
            level.playSound(null, pos, sound.getHitSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState current = migrate(state);
        return current.setValue(ROTATION, rotation.rotate(current.getValue(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState current = migrate(state);
        return current.setValue(ROTATION, mirror.mirror(current.getValue(ROTATION), 16));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, HAUNTED, SHEARED, LEGACY_FACING, HALF);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isUpper(state) ? null : new ScarecrowBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (isUpper(state)) return null;
        BlockEntityTicker<ScarecrowBlockEntity> ticker = level.isClientSide ? ScarecrowBlockEntity::clientTick : ScarecrowBlockEntity::serverTick;
        return createTickerHelper(type, HHModBlockEntities.SCARECROW.get(), ticker);
    }

    public enum LegacyFacing implements StringRepresentable {
        NONE("none", 0),
        NORTH("north", 8),
        SOUTH("south", 0),
        WEST("west", 4),
        EAST("east", 12);

        private final String name;
        private final int rotation;

        LegacyFacing(String name, int rotation) {
            this.name = name;
            this.rotation = rotation;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}