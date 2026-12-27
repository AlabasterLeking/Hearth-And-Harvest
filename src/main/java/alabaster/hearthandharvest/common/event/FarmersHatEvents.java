package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.IHarvestable;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.registry.HHModEnchantments;
import alabaster.hearthandharvest.common.registry.HHModItems;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class FarmersHatEvents {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (HoeEnchantmentEvents.areaHarvesting) return;
        Player player = event.getPlayer();
        if (player == null) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        onHarvest(level, event.getPos(), event.getState(), player);
    }

    public static void onHarvest(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(HHModItems.FARMERS_HAT.get()) || !isFullyGrown(state, level, pos)) return;
        dropXp(level, pos);
        damageHat(player);
    }

    private static boolean isFullyGrown(BlockState state, Level level, BlockPos pos) {
        if (isPlacedFruit(state)) return false;
        if (state.getBlock() instanceof IHarvestable harvestable && harvestable.isHarvestReady(state, level, pos)) return true;
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        if (state.getBlock() instanceof NetherWartBlock) return state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
        return state.getBlock() instanceof CocoaBlock && state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE;
    }

    public static boolean isPlacedFruit(BlockState state) {
        return state.getBlock() instanceof HangingFruitBlock && state.getValue(HangingFruitBlock.PLACED);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getUseBlock().isFalse()) return;
        Level level = event.getLevel();
        if (level.isClientSide()) return;
        Player player = event.getEntity();
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(HHModItems.FARMERS_HAT.get())) return;
        if (player.isSecondaryUseActive() && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) return;

        BlockState state = level.getBlockState(event.getPos());
        if (state.getBlock() instanceof IHarvestable || !state.is(HHModTags.RIGHT_CLICK_HARVESTABLE)) return;
        if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) return;

        var tool = player.getItemInHand(event.getHand());
        if (tool.getItem() instanceof HoeItem) {
            int lvl = level.registryAccess()
                    .registryOrThrow(Registries.ENCHANTMENT)
                    .getHolder(HHModEnchantments.HARVESTING)
                    .map(holder -> tool.getEnchantmentLevel(holder))
                    .orElse(0);
            if (lvl > 0) return;
        }

        dropXp((ServerLevel) level, event.getPos());
        damageHat(player);
    }

    public static void dropXp(ServerLevel level, BlockPos pos) {
        ExperienceOrb.award(level, Vec3.atCenterOf(pos), 1 + level.random.nextInt(2));
    }

    public static void damageHat(Player player) {
        ItemStack hat = player.getItemBySlot(EquipmentSlot.HEAD);
        if (hat.is(HHModItems.FARMERS_HAT.get())) {
            hat.hurtAndBreak(1, player, EquipmentSlot.HEAD);
            if (hat.isEmpty()) HHSimpleTrigger.trigger(HHModTriggers.FARMERS_HAT_WORN_OUT.get(), player);
        }
    }
}