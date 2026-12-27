package alabaster.hearthandharvest.common.block.trellis;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.block.IHarvestable;
import alabaster.hearthandharvest.common.block.entity.TrellisBlockEntity;
import alabaster.hearthandharvest.common.event.FarmersHatEvents;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.integration.SereneSeasonsCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TrellisBlock extends Block implements BonemealableBlock, EntityBlock, IHarvestable {

    public static final BooleanProperty MIDDLE_EW = BooleanProperty.create("middle_ew");
    public static final BooleanProperty MIDDLE_NS = BooleanProperty.create("middle_ns");
    public static final BooleanProperty SIDE_NORTH = BooleanProperty.create("side_north");
    public static final BooleanProperty SIDE_SOUTH = BooleanProperty.create("side_south");
    public static final BooleanProperty SIDE_EAST = BooleanProperty.create("side_east");
    public static final BooleanProperty SIDE_WEST = BooleanProperty.create("side_west");
    public static final BooleanProperty HAS_FLAT = BooleanProperty.create("has_flat");
    public static final BooleanProperty HAS_TOP = BooleanProperty.create("has_top");
    public static final BooleanProperty GROWTH_BLOCKED = BooleanProperty.create("growth_blocked");
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
    public static final EnumProperty<TrellisMaterial> MATERIAL = EnumProperty.create("material", TrellisMaterial.class);
    // TEMP: old "plant" blockstate property, only here so pre-data-driven trellises still load and can migrate
    public static final EnumProperty<LegacyTrellisPlant> LEGACY_PLANT = EnumProperty.create("plant", LegacyTrellisPlant.class,
            LegacyTrellisPlant.NONE, LegacyTrellisPlant.VINE, LegacyTrellisPlant.ROSE);

    private static final Direction[] HORIZONTALS = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private static final VoxelShape MIDDLE_EW_SHAPE = Block.box(0, 0, 7, 16, 16, 9);
    private static final VoxelShape MIDDLE_NS_SHAPE = Block.box(7, 0, 0, 9, 16, 16);
    private static final VoxelShape FLAT_SHAPE = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape TOP_SHAPE = Block.box(0, 14, 0, 16, 16, 16);
    private static final VoxelShape SIDE_N_SHAPE = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape SIDE_S_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape SIDE_E_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape SIDE_W_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    private static final VoxelShape[] SHAPE_CACHE;
    static { SHAPE_CACHE = new VoxelShape[256];
        for (int i = 0; i < 256; i++) {
            VoxelShape s = null;
            if ((i & 1) != 0) s = s == null ? MIDDLE_EW_SHAPE : Shapes.or(s, MIDDLE_EW_SHAPE);
            if ((i & 2) != 0) s = s == null ? MIDDLE_NS_SHAPE : Shapes.or(s, MIDDLE_NS_SHAPE);
            if ((i & 4) != 0) s = s == null ? SIDE_N_SHAPE : Shapes.or(s, SIDE_N_SHAPE);
            if ((i & 8) != 0) s = s == null ? SIDE_S_SHAPE : Shapes.or(s, SIDE_S_SHAPE);
            if ((i & 16) != 0) s = s == null ? SIDE_E_SHAPE : Shapes.or(s, SIDE_E_SHAPE);
            if ((i & 32) != 0) s = s == null ? SIDE_W_SHAPE : Shapes.or(s, SIDE_W_SHAPE);
            if ((i & 64) != 0) s = s == null ? FLAT_SHAPE : Shapes.or(s, FLAT_SHAPE);
            if ((i & 128) != 0) s = s == null ? TOP_SHAPE : Shapes.or(s, TOP_SHAPE);
            SHAPE_CACHE[i] = s == null ? Shapes.block() : s;
        }
    }

    public TrellisBlock(Properties props) {
        super(props.lightLevel(state -> state.hasProperty(GLOWING) && state.getValue(GLOWING) ? 14 : 0));
        BlockState state = defaultBlockState()
                .setValue(MIDDLE_EW, false)
                .setValue(MIDDLE_NS, false)
                .setValue(SIDE_NORTH, false)
                .setValue(SIDE_SOUTH, false)
                .setValue(SIDE_EAST, false)
                .setValue(SIDE_WEST, false)
                .setValue(HAS_FLAT, false)
                .setValue(HAS_TOP, false)
                .setValue(GROWTH_BLOCKED, false)
                .setValue(MATERIAL, TrellisMaterial.STICK);
        if (state.hasProperty(GLOWING)) state = state.setValue(GLOWING, false);
        if (state.hasProperty(LEGACY_PLANT)) state = state.setValue(LEGACY_PLANT, LegacyTrellisPlant.NONE); // TEMP: legacy property
        registerDefaultState(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> state
                    .setValue(SIDE_NORTH, state.getValue(SIDE_WEST))
                    .setValue(SIDE_EAST, state.getValue(SIDE_NORTH))
                    .setValue(SIDE_SOUTH, state.getValue(SIDE_EAST))
                    .setValue(SIDE_WEST, state.getValue(SIDE_SOUTH))
                    .setValue(MIDDLE_EW, state.getValue(MIDDLE_NS))
                    .setValue(MIDDLE_NS, state.getValue(MIDDLE_EW));
            case CLOCKWISE_180 -> state
                    .setValue(SIDE_NORTH, state.getValue(SIDE_SOUTH))
                    .setValue(SIDE_SOUTH, state.getValue(SIDE_NORTH))
                    .setValue(SIDE_EAST, state.getValue(SIDE_WEST))
                    .setValue(SIDE_WEST, state.getValue(SIDE_EAST));
            case COUNTERCLOCKWISE_90 -> state
                    .setValue(SIDE_NORTH, state.getValue(SIDE_EAST))
                    .setValue(SIDE_WEST, state.getValue(SIDE_NORTH))
                    .setValue(SIDE_SOUTH, state.getValue(SIDE_WEST))
                    .setValue(SIDE_EAST, state.getValue(SIDE_SOUTH))
                    .setValue(MIDDLE_EW, state.getValue(MIDDLE_NS))
                    .setValue(MIDDLE_NS, state.getValue(MIDDLE_EW));
            default -> state;
        };
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state
                    .setValue(SIDE_NORTH, state.getValue(SIDE_SOUTH))
                    .setValue(SIDE_SOUTH, state.getValue(SIDE_NORTH));
            case FRONT_BACK -> state
                    .setValue(SIDE_EAST, state.getValue(SIDE_WEST))
                    .setValue(SIDE_WEST, state.getValue(SIDE_EAST));
            default -> state;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MIDDLE_EW, MIDDLE_NS, SIDE_NORTH, SIDE_SOUTH, SIDE_EAST, SIDE_WEST,
                HAS_FLAT, HAS_TOP, GROWTH_BLOCKED, MATERIAL);
        if (canGlow()) builder.add(GLOWING);
        addLegacyProperties(builder); // TEMP: legacy property
    }

    protected boolean canGlow() {
        return true;
    }

    // TEMP: everything from here through migrate() is just for converting old trellises.
    // Once those are gone, these can go along with every migrate(...) call in this class, and getPlantId/getAge only need the block entity.
    protected void addLegacyProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEGACY_PLANT);
    }

    public LegacyTrellisPlant getLegacyPlant(BlockState state) {
        return state.hasProperty(LEGACY_PLANT) ? state.getValue(LEGACY_PLANT) : LegacyTrellisPlant.NONE;
    }

    public int getLegacyAge(BlockState state) {
        return 0;
    }

    protected Block migrationTarget() {
        return this;
    }

    public boolean needsMigration(BlockState state) {
        return getLegacyPlant(state) != LegacyTrellisPlant.NONE || state.getBlock() != migrationTarget();
    }

    public BlockState migrate(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || !needsMigration(state)) return state;
        LegacyTrellisPlant legacy = getLegacyPlant(state);
        int age = getLegacyAge(state);
        BlockState migrated = copyStructure(state, migrationTarget());
        level.setBlock(pos, migrated, Block.UPDATE_ALL);
        if (legacy != LegacyTrellisPlant.NONE && level.getBlockEntity(pos) instanceof TrellisBlockEntity be) {
            be.setPlant(legacy.id(), age);
        }
        return migrated;
    }

    @Nullable
    public static ResourceLocation getPlantId(BlockGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return null;
        LegacyTrellisPlant legacy = trellis.getLegacyPlant(state);
        if (legacy != LegacyTrellisPlant.NONE) return legacy.id(); // TEMP: plant still stored in the old blockstate
        return level.getBlockEntity(pos) instanceof TrellisBlockEntity be ? be.getPlant() : null;
    }

    public static int getAge(BlockGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return 0;
        if (trellis.getLegacyPlant(state) != LegacyTrellisPlant.NONE) return trellis.getLegacyAge(state); // TEMP: plant still stored in the old blockstate
        return level.getBlockEntity(pos) instanceof TrellisBlockEntity be ? be.getAge() : 0;
    }

    @Nullable
    public static TrellisPlant getPlant(LevelReader level, BlockPos pos, BlockState state) {
        return TrellisPlant.get(level.registryAccess(), getPlantId(level, pos, state));
    }

    public static boolean isEmpty(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof TrellisBlock && getPlantId(level, pos, state) == null;
    }

    public static boolean isCrowFood(LevelReader level, BlockPos pos, BlockState state) {
        TrellisPlant plant = getPlant(level, pos, state);
        return plant != null && plant.crowEdible() && getAge(level, pos, state) > 0;
    }

    public static void eatenByCrow(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return;
        trellis.migrate(level, pos, state); // TEMP: old trellis migration
        if (level.getBlockEntity(pos) instanceof TrellisBlockEntity be) be.setAge(0);
    }

    public static boolean growByBee(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return false;
        trellis.migrate(level, pos, state); // TEMP: old trellis migration
        if (!(level.getBlockEntity(pos) instanceof TrellisBlockEntity be) || !be.hasPlant()) return false;
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), be.getPlant());
        if (plant == null || plant.isMature(be.getAge())) return false;
        be.setAge(be.getAge() + 1);
        return true;
    }

    public static boolean growFully(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return false;
        trellis.migrate(level, pos, state); // TEMP: old trellis migration
        if (!(level.getBlockEntity(pos) instanceof TrellisBlockEntity be) || !be.hasPlant()) return false;
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), be.getPlant());
        if (plant == null || plant.isMature(be.getAge())) return false;
        be.setAge(plant.maxAge());
        return true;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrellisBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE_CACHE[shapeMask(state)];
    }

    public static int shapeMask(BlockState state) {
        return (state.getValue(MIDDLE_EW) ? 1 : 0)
                | (state.getValue(MIDDLE_NS) ? 2 : 0)
                | (state.getValue(SIDE_NORTH) ? 4 : 0)
                | (state.getValue(SIDE_SOUTH) ? 8 : 0)
                | (state.getValue(SIDE_EAST) ? 16 : 0)
                | (state.getValue(SIDE_WEST) ? 32 : 0)
                | (state.getValue(HAS_FLAT) ? 64 : 0)
                | (state.getValue(HAS_TOP) ? 128 : 0);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // TEMP: old trellis migration
        if (needsMigration(state)) {
            migrate(level, pos, state);
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof TrellisBlockEntity be)) return;
        be.updateGlow();
        if (!be.hasPlant()) return;
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), be.getPlant());
        if (plant == null) return;
        SereneSeasonsCompat.Result season = SereneSeasonsCompat.check(level, pos, plant);
        if (season == SereneSeasonsCompat.Result.KILL) {
            be.setPlant(null, 0);
            return;
        }
        if (season == SereneSeasonsCompat.Result.SKIP || !hasSoil(level, pos, be.getPlant(), plant)) return;

        int age = be.getAge();
        if (!plant.isMature(age)) {
            if (random.nextFloat() < plant.growthChance()) be.setAge(age + 1);
            return;
        }
        plant.spread().ifPresent(spread -> {
            if (random.nextFloat() < spread.chance()) trySpread(level, pos, be.getPlant(), spread);
        });
    }

    private boolean hasSoil(ServerLevel level, BlockPos pos, ResourceLocation id, TrellisPlant plant) {
        if (plant.soil().isEmpty() || !Config.GRAPE_REQUIRE_FARMLAND.get()) return true;
        return level.getBlockState(findColumnBase(level, pos, id).below()).is(plant.soil().get());
    }

    private static BlockPos findColumnBase(Level level, BlockPos pos, ResourceLocation id) {
        BlockPos current = pos;
        while (true) {
            BlockPos below = current.below();
            if (!id.equals(getPlantId(level, below, level.getBlockState(below)))) return current;
            current = below;
        }
    }

    private static BlockPos findColumnTop(Level level, BlockPos pos, ResourceLocation id) {
        BlockPos current = pos;
        while (true) {
            BlockPos above = current.above();
            if (!id.equals(getPlantId(level, above, level.getBlockState(above)))) return current;
            current = above;
        }
    }

    private void trySpread(ServerLevel level, BlockPos pos, ResourceLocation id, TrellisPlant.Spread spread) {
        BlockPos target = switch (spread.pattern()) {
            case CREEPING -> creepingTarget(level, pos, canRise(level, pos, id, spread));
            case CLIMBING -> climbingTarget(level, pos, canRise(level, pos, id, spread));
            case HANGING -> hangingTarget(level, pos, canDrop(level, pos, id, spread));
        };
        if (target != null) plantAt(level, target, id);
    }

    private static boolean canRise(Level level, BlockPos pos, ResourceLocation id, TrellisPlant.Spread spread) {
        return spread.maxHeight().map(max -> pos.getY() - findColumnBase(level, pos, id).getY() < max).orElse(true);
    }

    private static boolean canDrop(Level level, BlockPos pos, ResourceLocation id, TrellisPlant.Spread spread) {
        return spread.maxHeight().map(max -> findColumnTop(level, pos, id).getY() - pos.getY() < max).orElse(true);
    }

    @Nullable
    private BlockPos creepingTarget(ServerLevel level, BlockPos pos, boolean canRise) {
        List<BlockPos> candidates = new ArrayList<>();
        BlockPos above = pos.above();
        if (canRise && canSpreadInto(level, above)) {
            candidates.add(above);
            candidates.add(above);
        }
        for (Direction dir : HORIZONTALS) {
            BlockPos side = pos.relative(dir);
            if (canSpreadInto(level, side)) candidates.add(side);
        }
        BlockPos below = pos.below();
        if (candidates.isEmpty() && canSpreadInto(level, below)) candidates.add(below);
        return candidates.isEmpty() ? null : candidates.get(level.random.nextInt(candidates.size()));
    }

    @Nullable
    private BlockPos climbingTarget(ServerLevel level, BlockPos pos, boolean canRise) {
        BlockPos above = pos.above();
        if (canRise && canSpreadInto(level, above)) return above;
        BlockPos side = pos.relative(HORIZONTALS[level.random.nextInt(HORIZONTALS.length)]);
        return canSpreadInto(level, side) ? side : null;
    }

    @Nullable
    private BlockPos hangingTarget(ServerLevel level, BlockPos pos, boolean canDrop) {
        BlockPos below = pos.below();
        if (canDrop && canSpreadInto(level, below)) return below;
        BlockPos side = pos.relative(HORIZONTALS[level.random.nextInt(HORIZONTALS.length)]);
        return canSpreadInto(level, side) ? side : null;
    }

    private static boolean canSpreadInto(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isEmpty(level, pos, state) && !state.getValue(GROWTH_BLOCKED);
    }

    private static void plantAt(Level level, BlockPos pos, ResourceLocation id) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof TrellisBlock trellis)) return;
        trellis.migrate(level, pos, state); // TEMP: old trellis migration
        if (level.getBlockEntity(pos) instanceof TrellisBlockEntity be) be.setPlant(id, 0);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        state = migrate(level, pos, state); // TEMP: old trellis migration
        ResourceLocation plantId = getPlantId(level, pos, state);
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), plantId);

        if (stack.is(Items.SHEARS) && plantId == null) {
            if (!level.isClientSide()) {
                boolean nowBlocked = !state.getValue(GROWTH_BLOCKED);
                level.setBlock(pos, state.setValue(GROWTH_BLOCKED, nowBlocked), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1f, 1f);
                ((ServerLevel) level).sendParticles(ParticleTypes.CRIT,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        5, 0.3, 0.3, 0.3, 0.0);
                player.displayClientMessage(Component.translatable(nowBlocked
                        ? "block.hearthandharvest.trellis.growth_blocked"
                        : "block.hearthandharvest.trellis.growth_allowed"), true);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (stack.is(Items.SHEARS)) {
            if (!level.isClientSide()) {
                if (plant != null) plant.shearDrop().ifPresent(drop -> popResource(level, pos, drop.copy()));
                if (level.getBlockEntity(pos) instanceof TrellisBlockEntity be) be.setPlant(null, 0);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1f, 1f);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (plant != null && plant.canHarvest(getAge(level, pos, state))) {
            if (level instanceof ServerLevel serverLevel) {
                FarmersHatEvents.onHarvest(serverLevel, pos, state, player);
                harvestBlock(state, level, pos, player, ItemStack.EMPTY);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (stack.canPerformAction(ItemAbilities.AXE_STRIP)
                && state.getValue(MATERIAL) == TrellisMaterial.BAMBOO) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(MATERIAL, TrellisMaterial.STRIPPED_BAMBOO), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1f, 1f);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (plantId == null) {
            ResourceLocation planted = TrellisPlant.findByPlantingItem(level.registryAccess(), stack);
            if (planted != null) {
                if (!level.isClientSide()) {
                    if (level.getBlockEntity(pos) instanceof TrellisBlockEntity be) be.setPlant(planted, 0);
                    level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1f, 1f);
                    if (!player.isCreative()) stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public boolean isHarvestReady(BlockState state) {
        return false;
    }

    @Override
    public boolean isHarvestReady(BlockState state, Level level, BlockPos pos) {
        TrellisPlant plant = getPlant(level, pos, state);
        return plant != null && plant.canHarvest(getAge(level, pos, state));
    }

    @Override
    public void harvestBlock(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool) {
        if (level.isClientSide()) return;
        migrate(level, pos, state); // TEMP: old trellis migration
        if (!(level.getBlockEntity(pos) instanceof TrellisBlockEntity be)) return;
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), be.getPlant());
        if (plant == null || plant.harvest().isEmpty() || !plant.canHarvest(be.getAge())) return;

        TrellisPlant.Harvest harvest = plant.harvest().get();
        popResource(level, pos, new ItemStack(harvest.item(), harvest.count().sample(level.random)));
        for (TrellisPlant.BonusDrop bonus : harvest.bonus()) {
            if (level.random.nextFloat() < bonus.chance()) popResource(level, pos, new ItemStack(bonus.item(), bonus.count().sample(level.random)));
        }
        be.setAge(Math.min(harvest.resetAge(), plant.maxAge()));
        level.playSound(null, pos, harvest.sound().map(Holder::value).orElse(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES),
                SoundSource.BLOCKS, 1f, 0.8f + level.random.nextFloat() * 0.4f);
    }

    public static BlockState copyStructure(BlockState from, Block target) {
        return target.defaultBlockState()
                .setValue(MATERIAL, from.getValue(MATERIAL))
                .setValue(MIDDLE_EW, from.getValue(MIDDLE_EW))
                .setValue(MIDDLE_NS, from.getValue(MIDDLE_NS))
                .setValue(SIDE_NORTH, from.getValue(SIDE_NORTH))
                .setValue(SIDE_SOUTH, from.getValue(SIDE_SOUTH))
                .setValue(SIDE_EAST, from.getValue(SIDE_EAST))
                .setValue(SIDE_WEST, from.getValue(SIDE_WEST))
                .setValue(HAS_FLAT, from.getValue(HAS_FLAT))
                .setValue(HAS_TOP, from.getValue(HAS_TOP))
                .setValue(GROWTH_BLOCKED, from.getValue(GROWTH_BLOCKED));
    }

    private static Item itemFor(BlockState state) {
        return switch (state.getValue(MATERIAL)) {
            case STICK -> HHModItems.TRELLIS.get();
            case BAMBOO -> HHModItems.BAMBOO_TRELLIS.get();
            case STRIPPED_BAMBOO -> HHModItems.STRIPPED_BAMBOO_TRELLIS.get();
        };
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(itemFor(state));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        int count = Integer.bitCount(shapeMask(state));
        List<ItemStack> drops = new ArrayList<>();
        for (int i = 0; i < count; i++) drops.add(new ItemStack(itemFor(state)));
        return drops;
    }

    @Override
    public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        if (state.getValue(SIDE_NORTH) || state.getValue(SIDE_SOUTH)
                || state.getValue(SIDE_EAST) || state.getValue(SIDE_WEST)
                || state.getValue(MIDDLE_EW) || state.getValue(MIDDLE_NS)) {
            return true;
        }
        // Back-face case: entity is in the adjacent block pressed against the outer face of a panel
        BlockState n = level.getBlockState(pos.north());
        if (n.getBlock() instanceof TrellisBlock && n.getValue(SIDE_SOUTH)) return true;
        BlockState s = level.getBlockState(pos.south());
        if (s.getBlock() instanceof TrellisBlock && s.getValue(SIDE_NORTH)) return true;
        BlockState e = level.getBlockState(pos.east());
        if (e.getBlock() instanceof TrellisBlock && e.getValue(SIDE_WEST)) return true;
        BlockState w = level.getBlockState(pos.west());
        if (w.getBlock() instanceof TrellisBlock && w.getValue(SIDE_EAST)) return true;
        return false;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        TrellisPlant plant = getPlant(level, pos, state);
        return plant != null && plant.bonemealable();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        TrellisPlant plant = getPlant(level, pos, state);
        return plant == null || SereneSeasonsCompat.check(level, pos, plant) == SereneSeasonsCompat.Result.GROW;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        migrate(level, pos, state); // TEMP: old trellis migration
        if (!(level.getBlockEntity(pos) instanceof TrellisBlockEntity be) || !be.hasPlant()) return;
        TrellisPlant plant = TrellisPlant.get(level.registryAccess(), be.getPlant());
        if (plant == null || !plant.bonemealable()) return;
        if (!plant.isMature(be.getAge())) {
            be.setAge(be.getAge() + 1);
        } else {
            plant.spread().ifPresent(spread -> trySpread(level, pos, be.getPlant(), spread));
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;

        if (getPlantId(level, pos, state) != null) {
            if (level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("block.hearthandharvest.trellis.remove_plant_first"), true);
            }
            return InteractionResult.FAIL;
        }

        BooleanProperty toRemove = componentFromHit(state, hit);
        if (toRemove == null || !state.getValue(toRemove)) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            state = migrate(level, pos, state); // TEMP: old trellis migration
            BlockState newState = state.setValue(toRemove, false);
            if (shapeMask(newState) != 0) {
                level.setBlock(pos, newState, Block.UPDATE_ALL);
            } else {
                level.removeBlock(pos, false);
            }

            ItemStack returned = new ItemStack(itemFor(state));
            if (!player.getInventory().add(returned)) popResource(level, pos, returned);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.8f, 1.2f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Nullable
    private BooleanProperty componentFromHit(BlockState state, BlockHitResult hit) {
        Direction face = hit.getDirection();
        BlockPos pos = hit.getBlockPos();
        double lx = hit.getLocation().x - pos.getX();
        double ly = hit.getLocation().y - pos.getY();
        double lz = hit.getLocation().z - pos.getZ();

        return switch (face) {
            case NORTH, SOUTH -> {
                if (ly > 0.8 && state.getValue(HAS_TOP))  yield HAS_TOP;
                if (ly < 0.2 && state.getValue(HAS_FLAT)) yield HAS_FLAT;
                if (face == Direction.NORTH && state.getValue(SIDE_NORTH)) yield SIDE_NORTH;
                if (face == Direction.SOUTH && state.getValue(SIDE_SOUTH)) yield SIDE_SOUTH;
                yield state.getValue(MIDDLE_EW) ? MIDDLE_EW : null;
            }
            case EAST, WEST -> {
                if (ly > 0.8 && state.getValue(HAS_TOP))  yield HAS_TOP;
                if (ly < 0.2 && state.getValue(HAS_FLAT)) yield HAS_FLAT;
                if (face == Direction.EAST && state.getValue(SIDE_EAST)) yield SIDE_EAST;
                if (face == Direction.WEST && state.getValue(SIDE_WEST)) yield SIDE_WEST;
                yield state.getValue(MIDDLE_NS) ? MIDDLE_NS : null;
            }
            case UP -> {
                if (state.getValue(HAS_TOP)) yield HAS_TOP;
                if (lx < 0.3 || lx > 0.7) yield state.getValue(MIDDLE_NS) ? MIDDLE_NS : null;
                if (lz < 0.3 || lz > 0.7) yield state.getValue(MIDDLE_EW) ? MIDDLE_EW : null;
                yield state.getValue(HAS_FLAT) ? HAS_FLAT : null;
            }
            case DOWN -> {
                if (state.getValue(HAS_FLAT)) yield HAS_FLAT;
                yield state.getValue(HAS_TOP) ? HAS_TOP : null;
            }
        };
    }
}