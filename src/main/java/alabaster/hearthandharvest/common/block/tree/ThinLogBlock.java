package alabaster.hearthandharvest.common.block.tree;

import alabaster.hearthandharvest.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ThinLogBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");
    private static final VoxelShape[] TRUNKS = new VoxelShape[]{
            Block.box(0.0D, 4.0D, 4.0D, 16.0D, 12.0D, 12.0D),
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D),
            Block.box(4.0D, 4.0D, 0.0D, 12.0D, 12.0D, 16.0D)
    };
    private static final VoxelShape[] SHAPES = makeShapes();
    private static final BooleanProperty[] CONNECTIONS = Arrays.stream(Direction.values()).map(direction -> BooleanProperty.create(direction.getSerializedName() + "_log")).toArray(BooleanProperty[]::new);
    private static final VoxelShape[] ARMS = new VoxelShape[]{
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 4.0D, 12.0D),
            Block.box(4.0D, 12.0D, 4.0D, 12.0D, 16.0D, 12.0D),
            Block.box(4.0D, 4.0D, 0.0D, 12.0D, 12.0D, 4.0D),
            Block.box(4.0D, 4.0D, 12.0D, 12.0D, 12.0D, 16.0D),
            Block.box(0.0D, 4.0D, 4.0D, 4.0D, 12.0D, 12.0D),
            Block.box(12.0D, 4.0D, 4.0D, 16.0D, 12.0D, 12.0D)
    };
    private static final VoxelShape[] SHAPE_CACHE = new VoxelShape[3 * 16 * 64];
    private static final VoxelShape[] COLLISION_CACHE = new VoxelShape[3 * 64];
    private final @Nullable Supplier<Item> bark;
    private final @Nullable Supplier<Block> strippedBlock;
    private final @Nullable Supplier<Block> barkedBlock;

    public ThinLogBlock(@Nullable Supplier<Item> bark, @Nullable Supplier<Block> strippedBlock, @Nullable Supplier<Block> barkedBlock, Properties properties) {
        super(properties);
        this.bark = bark;
        this.strippedBlock = strippedBlock;
        this.barkedBlock = barkedBlock;
        BlockState state = stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(NATURAL, false);
        for (Direction direction : Direction.Plane.HORIZONTAL) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), false);
        for (Direction direction : Direction.values()) state = state.setValue(connection(direction), false);
        registerDefaultState(state);
    }

    private static VoxelShape[] makeShapes() {
        VoxelShape[] branches = new VoxelShape[]{
                Block.box(6.0D, 8.0D, 0.0D, 10.0D, 12.0D, 4.0D),
                Block.box(12.0D, 8.0D, 6.0D, 16.0D, 12.0D, 10.0D),
                Block.box(6.0D, 8.0D, 12.0D, 10.0D, 12.0D, 16.0D),
                Block.box(0.0D, 8.0D, 6.0D, 4.0D, 12.0D, 10.0D)
        };
        VoxelShape[] shapes = new VoxelShape[16];
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = TRUNKS[Direction.Axis.Y.ordinal()];
            for (int i = 0; i < 4; i++) {
                if ((mask & (1 << i)) != 0) shape = Shapes.or(shape, branches[i]);
            }
            shapes[mask] = shape;
        }
        return shapes;
    }

    public static BooleanProperty connection(Direction direction) {
        return CONNECTIONS[direction.ordinal()];
    }

    private static boolean connects(Direction.Axis axis, Direction direction, BlockState neighbor) {
        return direction.getAxis() != axis && neighbor.getBlock() instanceof ThinLogBlock && neighbor.getValue(AXIS) == direction.getAxis();
    }

    private static BlockState withConnections(BlockState state, LevelAccessor level, BlockPos pos) {
        Direction.Axis axis = state.getValue(AXIS);
        for (Direction direction : Direction.values()) {
            state = state.setValue(connection(direction), connects(axis, direction, level.getBlockState(pos.relative(direction))));
        }
        return state;
    }

    private static int connectionMask(BlockState state) {
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (state.getValue(connection(direction))) mask |= 1 << direction.ordinal();
        }
        return mask;
    }

    private static VoxelShape withArms(VoxelShape shape, int mask) {
        for (Direction direction : Direction.values()) {
            if ((mask & (1 << direction.ordinal())) != 0) shape = Shapes.or(shape, ARMS[direction.ordinal()]);
        }
        return shape;
    }

    private static int branchMask(BlockState state) {
        int mask = 0;
        int i = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction))) mask |= 1 << i;
            i++;
        }
        return mask;
    }

    public static BlockState withBranches(BlockState state, Predicate<Direction> hasLeaves) {
        boolean upright = state.getValue(AXIS) == Direction.Axis.Y;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), upright && hasLeaves.test(direction));
        }
        return state;
    }

    private static BlockState copyState(BlockState from, BlockState to) {
        to = to.setValue(AXIS, from.getValue(AXIS)).setValue(NATURAL, from.getValue(NATURAL));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty branch = PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
            to = to.setValue(branch, from.getValue(branch));
        }
        for (Direction direction : Direction.values()) to = to.setValue(connection(direction), from.getValue(connection(direction)));
        return to;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, NATURAL, PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
        builder.add(CONNECTIONS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return withConnections(withBranches(state, direction -> level.getBlockState(pos.relative(direction)).is(BlockTags.LEAVES)), level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction.Axis axis = state.getValue(AXIS);
        int branches = axis == Direction.Axis.Y ? branchMask(state) : 0;
        int connections = connectionMask(state);
        int key = (axis.ordinal() * 16 + branches) * 64 + connections;
        VoxelShape shape = SHAPE_CACHE[key];
        if (shape == null) {
            shape = withArms(axis == Direction.Axis.Y ? SHAPES[branches] : TRUNKS[axis.ordinal()], connections);
            SHAPE_CACHE[key] = shape;
        }
        return shape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction.Axis axis = state.getValue(AXIS);
        int connections = connectionMask(state);
        int key = axis.ordinal() * 64 + connections;
        VoxelShape shape = COLLISION_CACHE[key];
        if (shape == null) {
            shape = withArms(TRUNKS[axis.ordinal()], connections);
            COLLISION_CACHE[key] = shape;
        }
        return shape;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        state = state.setValue(connection(direction), connects(state.getValue(AXIS), direction, neighborState));
        if (direction.getAxis().isHorizontal() && state.getValue(AXIS) == Direction.Axis.Y) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), neighborState.is(BlockTags.LEAVES));
        }
        return state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = RotatedPillarBlock.rotatePillar(state, rotation);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            rotated = rotated.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(rotation.rotate(direction)), state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction)));
        }
        for (Direction direction : Direction.values()) {
            rotated = rotated.setValue(connection(rotation.rotate(direction)), state.getValue(connection(direction)));
        }
        return rotated;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
        if (itemAbility != ItemAbilities.AXE_STRIP || strippedBlock == null) return super.getToolModifiedState(state, context, itemAbility, simulate);
        Level level = context.getLevel();
        if (bark != null && state.getValue(NATURAL) && !simulate && !level.isClientSide) {
            popResourceFromFace(level, context.getClickedPos(), context.getClickedFace(), new ItemStack(bark.get(), 1 + level.random.nextInt(2)));
        }
        return copyState(state, strippedBlock.get().defaultBlockState());
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return barkedBlock != null && state.getValue(NATURAL);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (barkedBlock != null && random.nextInt(Config.BARK_REGROW_CHANCE.get()) == 0) {
            level.setBlock(pos, copyState(state, barkedBlock.get().defaultBlockState()), Block.UPDATE_ALL);
        }
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }
}
