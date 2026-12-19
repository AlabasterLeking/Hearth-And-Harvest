package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.item.SeedPouchItem;
import alabaster.hearthandharvest.common.item.component.SeedPouchContents;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.UUID;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class SeedPickupEvent {

    @SubscribeEvent
    public static void onSeedPickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        ItemEntity itemEntity = event.getItemEntity();
        if (player.level().isClientSide || itemEntity.hasPickUpDelay()) return;

        UUID target = itemEntity.getTarget();
        if (target != null && !target.equals(player.getUUID())) return;

        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, new ItemStack(stack.getItem()))) return;

        Item seed = stack.getItem();
        ItemStack pouch = findCompatiblePouch(player, stack);
        if (pouch == null) return;

        SeedPouchContents contents = pouch.get(HHModDataComponents.SEED_POUCH_CONTENTS.get());
        int currentCount = contents != null ? contents.count() : 0;
        int absorbed = Math.min(SeedPouchContents.MAX_COUNT - currentCount, stack.getCount());
        if (absorbed <= 0) return;

        int existingRadius = contents != null ? contents.plantRadius() : 0;
        pouch.set(HHModDataComponents.SEED_POUCH_CONTENTS.get(), new SeedPouchContents(seed, currentCount + absorbed, existingRadius));
        player.awardStat(Stats.ITEM_PICKED_UP.get(seed), absorbed);
        event.setCanPickup(TriState.FALSE);

        int remaining = stack.getCount() - absorbed;
        if (remaining > 0) {
            itemEntity.setItem(stack.copyWithCount(remaining));
        } else {
            player.take(itemEntity, absorbed);
            player.onItemPickup(itemEntity);
            itemEntity.discard();
        }
    }

    private static ItemStack findCompatiblePouch(Player player, ItemStack pickedStack) {
        for (int i = 0; i < 9; i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (!(slot.getItem() instanceof SeedPouchItem)) continue;
            SeedPouchContents contents = slot.get(HHModDataComponents.SEED_POUCH_CONTENTS.get());
            if (contents != null && contents.count() > 0) {
                if (contents.seedType() == pickedStack.getItem() && contents.count() < SeedPouchContents.MAX_COUNT) return slot;
            } else {
                if (pickedStack.is(Tags.Items.SEEDS)) return slot;
            }
        }
        return null;
    }
}