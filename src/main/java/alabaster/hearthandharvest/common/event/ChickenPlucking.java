package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class ChickenPlucking {

    private static final int PLUCK_COOLDOWN_TICKS = 600;

    @SubscribeEvent
    public static void onPlayerInteractEntity(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Chicken chicken)) return;
        if (Config.DISABLE_CHICKEN_PLUCKING.get()) return;
        Player player = event.getEntity();
        Level world = player.level();

        if (!player.isShiftKeyDown()) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        if (!world.isClientSide) {
            long now = world.getGameTime();
            if (chicken.hasData(HHModAttachments.PLUCK_COOLDOWN_UNTIL.get()) && now < chicken.getData(HHModAttachments.PLUCK_COOLDOWN_UNTIL.get())) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
                return;
            }
            chicken.setData(HHModAttachments.PLUCK_COOLDOWN_UNTIL.get(), now + PLUCK_COOLDOWN_TICKS);
            chicken.spawnAtLocation(Items.FEATHER);
            FeatherParticles.burst(chicken, 8);
            HHSimpleTrigger.trigger(HHModTriggers.PLUCKED_CHICKEN.get(), player);

            ItemStack heldItem = player.getMainHandItem();

            boolean shears = heldItem.is(Items.SHEARS);
            if (shears) heldItem.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            float damage = !shears && world.random.nextDouble() < 0.25 ? 1.0F : 0.0F;
            chicken.hurt(chicken.damageSources().playerAttack(player), damage);
            chicken.getNavigation().moveTo(player.getX() + (world.random.nextDouble() - 0.5) * 6.0,
                    player.getY(),
                    player.getZ() + (world.random.nextDouble() - 0.5) * 6.0,
                    1.25);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}