package alabaster.hearthandharvest.common.block.trellis;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.function.Supplier;

// TEMP: only exists to turn old crop trellises (grapes and hops) into regular trellises with a block entity. Remove along with CROP_TRELLIS.
public class LegacyCropTrellisBlock extends TrellisBlock {

    public static final EnumProperty<LegacyTrellisPlant> PLANT = EnumProperty.create("plant", LegacyTrellisPlant.class,
            LegacyTrellisPlant.NONE, LegacyTrellisPlant.RED_GRAPE, LegacyTrellisPlant.GREEN_GRAPE, LegacyTrellisPlant.HOPS);
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 4);

    private final Supplier<Block> trellis;

    public LegacyCropTrellisBlock(Properties props, Supplier<Block> trellis) {
        super(props);
        this.trellis = trellis;
    }

    @Override
    protected boolean canGlow() {
        return false;
    }

    @Override
    protected void addLegacyProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PLANT, AGE);
    }

    @Override
    public LegacyTrellisPlant getLegacyPlant(BlockState state) {
        return state.getValue(PLANT);
    }

    @Override
    public int getLegacyAge(BlockState state) {
        return state.getValue(AGE);
    }

    @Override
    protected Block migrationTarget() {
        return trellis.get();
    }
}
