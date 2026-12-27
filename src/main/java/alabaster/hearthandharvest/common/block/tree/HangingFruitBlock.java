package alabaster.hearthandharvest.common.block.tree;

import alabaster.hearthandharvest.common.event.FarmersHatEvents;
import alabaster.hearthandharvest.common.block.IHarvestable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class HangingFruitBlock extends Block implements BonemealableBlock, IHarvestable {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int MAX_AGE = 3;
    public static final BooleanProperty PLACED = BooleanProperty.create("placed");
    public static final VoxelShape[] APPLE_SHAPES = new VoxelShape[]{
            Block.box(7.0D, 12.0D, 7.0D, 9.0D, 16.0D, 9.0D),
            Block.box(6.0D, 9.0D, 6.0D, 10.0D, 16.0D, 10.0D),
            Block.box(5.5D, 8.0D, 5.5D, 10.5D, 16.0D, 10.5D),
            Block.box(5.0D, 7.0D, 5.0D, 11.0D, 16.0D, 11.0D)
    };
    public static final VoxelShape[] CHERRY_SHAPES = new VoxelShape[]{
            Block.box(4.5D, 9.5D, 4.5D, 11.5D, 16.0D, 11.5D),
            Block.box(4.5D, 9.5D, 4.5D, 11.5D, 16.0D, 11.5D),
            Block.box(4.0D, 8.5D, 4.0D, 12.0D, 16.0D, 12.0D),
            Block.box(4.0D, 8.5D, 4.0D, 12.0D, 16.0D, 12.0D)
    };
    private final Supplier<Item> fruit;
    private final int maxCount;
    private final int growthChance;
    private final Predicate<Level> ripeningSeason;
    private final VoxelShape[] shapes;

    public HangingFruitBlock(Supplier<Item> fruit, int maxCount, int growthChance, Predicate<Level> ripeningSeason, VoxelShape[] shapes, Properties properties) {
        super(properties.offsetType(OffsetType.XZ));
        this.fruit = fruit;
        this.maxCount = maxCount;
        this.growthChance = growthChance;
        this.ripeningSeason = ripeningSeason;
        this.shapes = shapes;
        registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(PLACED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, PLACED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return shapes[state.getValue(AGE)].move(offset.x, offset.y, offset.z);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Projectile) return getShape(state, level, pos, context);
        return Shapes.empty();
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!level.isClientSide && projectile.mayInteract(level, pos) && projectile.mayBreak(level)) level.destroyBlock(pos, true, projectile);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        if (state.getValue(PLACED)) return above.is(BlockTags.LEAVES) || Block.canSupportCenter(level, pos.above(), Direction.DOWN);
        return above.getBlock() instanceof FruitLeavesBlock;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (canGrow(level, state) && CommonHooks.canCropGrow(level, pos, state, random.nextInt(growthChance) == 0)) {
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    public boolean isWaitingForSeason(Level level, BlockState state) {
        return state.getValue(AGE) == MAX_AGE - 1 && !ripeningSeason.test(level);
    }

    private boolean canGrow(LevelReader level, BlockState state) {
        int age = state.getValue(AGE);
        if (age >= MAX_AGE) return false;
        return age < MAX_AGE - 1 || !(level instanceof Level realLevel) || ripeningSeason.test(realLevel);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!isHarvestReady(state)) return InteractionResult.PASS;
        if (level instanceof ServerLevel serverLevel) {
            FarmersHatEvents.onHarvest(serverLevel, pos, state, player);
            harvestBlock(state, level, pos, player, ItemStack.EMPTY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isHarvestReady(BlockState state) {
        return state.getValue(AGE) == MAX_AGE;
    }

    @Override
    public void harvestBlock(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool) {
        popResource(level, pos, new ItemStack(fruit.get(), state.getValue(PLACED) ? 1 : 1 + level.random.nextInt(maxCount)));
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        level.removeBlock(pos, false);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(fruit.get());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return canGrow(level, state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
    }

    public static void registerDispenseBehavior() {
        DispenseItemBehavior previous = DispenserBlock.DISPENSER_REGISTRY.getOrDefault(Items.SHEARS, new ShearsDispenseItemBehavior());
        DispenserBlock.registerBehavior(Items.SHEARS, (source, stack) -> {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos target = source.pos().relative(facing);
            BlockState targetState = level.getBlockState(target);
            if (!(targetState.getBlock() instanceof HangingFruitBlock fruit) || !fruit.isHarvestReady(targetState)) return previous.dispense(source, stack);
            fruit.harvestBlock(targetState, level, target, null, stack);
            stack.hurtAndBreak(1, level, null, item -> {});
            level.levelEvent(1000, source.pos(), 0);
            level.levelEvent(2000, source.pos(), facing.get3DDataValue());
            return stack;
        });
    }
}