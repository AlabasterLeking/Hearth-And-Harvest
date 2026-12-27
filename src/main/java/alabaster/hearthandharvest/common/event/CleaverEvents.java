package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.entity.cleaver.ThrownCleaver;
import alabaster.hearthandharvest.common.item.CleaverItem;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.List;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class CleaverEvents {

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getEntity() instanceof Player player)) return;

        Entity direct = event.getSource().getDirectEntity();
        boolean cleaverKill = direct instanceof ThrownCleaver
                || (direct == player && player.getMainHandItem().getItem() instanceof CleaverItem);
        if (!cleaverKill) return;

        // Only affect entities in the tag
        if (!target.getType().is(HHModTags.CAN_BE_BUTCHERED)) return;

        // Remove non-meat drops
        event.getDrops().removeIf(drop -> !drop.getItem().is(ItemTags.MEAT) && !drop.getItem().is(Items.SADDLE));

        // If there are no meat drops left, nothing more to do
        List<ItemEntity> meat = event.getDrops().stream().filter(drop -> drop.getItem().is(ItemTags.MEAT)).toList();
        if (meat.isEmpty()) return;

        // Add bonus meat
        int meatCount = meat.stream().mapToInt(e -> e.getItem().getCount()).sum();
        ItemEntity first = meat.get(0);
        ItemStack bonus = first.getItem().copyWithCount((int) Math.ceil(meatCount * 0.5));
        ItemEntity bonusEntity = new ItemEntity(target.level(), first.getX(), first.getY(), first.getZ(), bonus);
        bonusEntity.setDefaultPickUpDelay();
        event.getDrops().add(bonusEntity);
    }
}