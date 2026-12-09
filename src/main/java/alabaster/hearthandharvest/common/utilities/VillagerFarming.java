package alabaster.hearthandharvest.common.utilities;

import alabaster.hearthandharvest.common.block.CornStalkBlock;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class VillagerFarming {

    private static final int CORN_MATURE_AGE = 5;
    private static final double CORN_REACH = 2.0D;

    private VillagerFarming() {
    }

    public static boolean isCornStalk(LevelReader level, BlockPos pos) {
        return isSection(level.getBlockState(pos), 0);
    }

    public static boolean hasMatureCorn(LevelReader level, BlockPos pos) {
        if (!isCornStalk(level, pos)) return false;
        for (int i = 0; i < 3; i++) {
            BlockState state = level.getBlockState(pos.above(i));
            if (isSection(state, i) && state.getValue(CornStalkBlock.AGE) >= CORN_MATURE_AGE) return true;
        }
        return false;
    }

    public static boolean canReachCorn(BlockPos pos, Villager villager) {
        return pos.closerToCenterThan(villager.position(), CORN_REACH);
    }

    public static void harvestCorn(ServerLevel level, BlockPos pos, Villager villager) {
        for (int i = 0; i < 3; i++) {
            BlockPos sectionPos = pos.above(i);
            BlockState state = level.getBlockState(sectionPos);
            if (!isSection(state, i) || state.getValue(CornStalkBlock.AGE) < CORN_MATURE_AGE) continue;
            ((CornStalkBlock) state.getBlock()).harvestBlock(state, level, sectionPos, null, ItemStack.EMPTY);
            level.gameEvent(GameEvent.BLOCK_CHANGE, sectionPos, GameEvent.Context.of(villager, level.getBlockState(sectionPos)));
        }
    }

    public static boolean wantsHarvest(Villager villager, ItemStack stack) {
        return stack.is(HHModTags.VILLAGER_PICKS_UP)
                && villager.getVillagerData().getProfession() == VillagerProfession.FARMER
                && villager.getInventory().canAddItem(stack);
    }

    public static BlockState villagerPlanted(BlockState state) {
        return state.getBlock() instanceof CornStalkBlock ? state.setValue(CornStalkBlock.PASSABLE, true) : state;
    }

    private static boolean isSection(BlockState state, int index) {
        return state.getBlock() instanceof CornStalkBlock && state.getValue(CornStalkBlock.SECTION).ordinal() == index;
    }
}