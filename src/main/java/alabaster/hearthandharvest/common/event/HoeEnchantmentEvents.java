package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.common.block.IHarvestable;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import alabaster.hearthandharvest.common.registry.HHModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class HoeEnchantmentEvents {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        Player player = event.getEntity();
        ItemStack hoe = event.getItemStack();
        if (!(hoe.getItem() instanceof HoeItem)) return;

        Level level = (Level) event.getLevel();
        BlockPos center = event.getPos();
        BlockState centerState = level.getBlockState(center);

        int tillingLevel = getLevel(hoe, HHModEnchantments.TILLING, level);
        Direction face = event.getFace() == null ? Direction.UP : event.getFace();
        if (tillingLevel > 0
                && player.isShiftKeyDown()
                && centerState.getToolModifiedState(tillContext(player, event.getHand(), center, face), ItemAbilities.HOE_TILL, true) != null) {
            int r = tillingLevel;
            boolean tilledAny = false;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    if (tryTill(level, center.offset(dx, 0, dz), player, event.getHand(), face)) tilledAny = true;
                }
            }
            if (tilledAny) {
                hoe.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
                HHSimpleTrigger.trigger(HHModTriggers.HOE_AREA_WORK.get(), player);
            }
        }

        int harvestingLevel = getLevel(hoe, HHModEnchantments.HARVESTING, level);
        if (harvestingLevel > 0 && player.isShiftKeyDown() && isFullyGrownCrop(level, center, centerState)) {
            int r = harvestingLevel;

            Set<BlockPos> visited = new HashSet<>();
            Deque<BlockPos> queue = new ArrayDeque<>();

            harvestCrop(level, center, centerState, player, hoe);
            int harvested = 1;
            visited.add(center);
            queue.add(center);

            while (!queue.isEmpty()) {
                BlockPos current = queue.poll();
                for (Direction dir : Direction.values()) {
                    BlockPos neighbor = current.relative(dir);
                    if (visited.contains(neighbor)) continue;
                    visited.add(neighbor);
                    if (Math.abs(neighbor.getX() - center.getX()) > r
                            || Math.abs(neighbor.getY() - center.getY()) > r
                            || Math.abs(neighbor.getZ() - center.getZ()) > r) continue;
                    BlockState state = level.getBlockState(neighbor);
                    if (!isFullyGrownCrop(level, neighbor, state) || !mayHarvest(level, neighbor, state, player, hoe, face)) continue;
                    harvestCrop(level, neighbor, state, player, hoe);
                    harvested++;
                    queue.add(neighbor);
                }
            }

            hoe.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            if (harvested > 1) HHSimpleTrigger.trigger(HHModTriggers.HOE_AREA_WORK.get(), player);
            FarmersHatEvents.damageHat(player);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    public static boolean areaHarvesting;

    private static boolean mayEdit(Level level, BlockPos pos, Player player, ItemStack tool, Direction face) {
        return level.mayInteract(player, pos) && player.mayUseItemAt(pos, face, tool);
    }

    private static boolean mayHarvest(Level level, BlockPos pos, BlockState state, Player player, ItemStack tool, Direction face) {
        if (!mayEdit(level, pos, player, tool, face)) return false;
        if (!(player instanceof ServerPlayer serverPlayer)) return true;
        areaHarvesting = true;
        try {
            return !CommonHooks.fireBlockBreak(level, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer, pos, state).isCanceled();
        } finally {
            areaHarvesting = false;
        }
    }

    private static boolean tryTill(Level level, BlockPos pos, Player player, InteractionHand hand, Direction face) {
        if (!mayEdit(level, pos, player, player.getItemInHand(hand), face)) return false;
        BlockState result = level.getBlockState(pos).getToolModifiedState(tillContext(player, hand, pos, face), ItemAbilities.HOE_TILL, false);
        if (result == null) return false;
        level.setBlock(pos, result, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, result));
        return true;
    }

    private static UseOnContext tillContext(Player player, InteractionHand hand, BlockPos pos, Direction face) {
        return new UseOnContext(player, hand, new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
    }

    private static void harvestCrop(Level level, BlockPos pos, BlockState state, Player player, ItemStack tool) {
        if (state.getBlock() instanceof IHarvestable h) {
            h.harvestBlock(state, level, pos, player, tool);
        } else {
            Block.dropResources(state, level, pos, null, player, tool);
            level.setBlock(pos, state.getBlock().defaultBlockState(), Block.UPDATE_ALL);
        }
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player));
        if (!FarmersHatEvents.isPlacedFruit(state) && player.getItemBySlot(EquipmentSlot.HEAD).is(HHModItems.FARMERS_HAT.get()))
            FarmersHatEvents.dropXp((ServerLevel) level, pos);
    }

    private static boolean isFullyGrownCrop(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof IHarvestable h) return h.isHarvestReady(state, level, pos);
        return state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
    }

    private static int getLevel(ItemStack stack, ResourceKey<Enchantment> key, Level level) {
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(key)
                .map(h -> stack.getEnchantmentLevel(h))
                .orElse(0);
    }
}