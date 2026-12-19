package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.block.tree.PlacedFruitBlock;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class FruitPlacingEvents {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!player.isSecondaryUseActive()) return;
        if (event.getFace() != null && event.getFace().getAxis().isHorizontal() && !(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof PlacedFruitBlock)) return;
        boolean hanging = event.getFace() == Direction.DOWN;
        Block block = hanging ? hangingFruit(stack) : placedFruit(stack);
        if (block == null) return;
        BlockPlaceContext context = new BlockPlaceContext(player, event.getHand(), stack, event.getHitVec());
        BlockPos pos = context.getClickedPos();
        Level level = event.getLevel();
        if (!context.canPlace() || !player.mayUseItemAt(pos, event.getFace(), stack)) return;
        BlockState state = hanging ? block.defaultBlockState().setValue(HangingFruitBlock.AGE, HangingFruitBlock.MAX_AGE).setValue(HangingFruitBlock.PLACED, true) : block.getStateForPlacement(context);
        if (state == null || !state.canSurvive(level, pos)) return;
        if (!level.isClientSide) {
            level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
            SoundType sound = state.getSoundType(level, pos, player);
            level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
            stack.consume(1, player);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    private static @Nullable Block placedFruit(ItemStack stack) {
        if (stack.is(Items.APPLE)) return HHModBlocks.PLACED_APPLE.get();
        if (stack.is(Items.GOLDEN_APPLE)) return HHModBlocks.PLACED_GOLDEN_APPLE.get();
        return null;
    }

    private static @Nullable Block hangingFruit(ItemStack stack) {
        if (stack.is(Items.APPLE)) return HHModBlocks.HANGING_APPLE.get();
        if (stack.is(Items.GOLDEN_APPLE)) return HHModBlocks.HANGING_GOLDEN_APPLE.get();
        if (stack.is(HHModItems.CHERRY.get())) return HHModBlocks.HANGING_CHERRIES.get();
        return null;
    }
}