package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.crafting.SaltingRecipe;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, bus = EventBusSubscriber.Bus.GAME)
public class SaltedEffectEvents {

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        if (!event.getItem().has(HHModDataComponents.SALTED.get())) return;
        HHSimpleTrigger.trigger(HHModTriggers.ATE_SALTED_FOOD.get(), player);
    }

    // Mostly TEMP: converts salted food made before the stats were baked in at crafting.
    // It also re-applies the salt config if those numbers change, so keep that in mind before deleting it outright.
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.has(HHModDataComponents.SALTED.get())) continue;
            FoodProperties base = stack.getPrototype().get(DataComponents.FOOD);
            if (base == null) continue;
            FoodProperties current = stack.get(DataComponents.FOOD);
            FoodProperties expected = SaltingRecipe.saltedFood(base);
            if (!sameStats(current, expected)) stack.set(DataComponents.FOOD, expected);
        }
    }

    private static boolean sameStats(FoodProperties a, FoodProperties b) {
        return a != null && a.nutrition() == b.nutrition() && Float.compare(a.saturation(), b.saturation()) == 0
                && a.canAlwaysEat() == b.canAlwaysEat() && Float.compare(a.eatSeconds(), b.eatSeconds()) == 0;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getLevel().getGameTime() % 20 != 0) return;

        ServerLevel level = (ServerLevel) event.getLevel();

        List<Slime> slimes = new ArrayList<>();
        level.getEntities(EntityTypeTest.forClass(Slime.class), Slime::isAlive, slimes);

        List<Slime> toHurt = new ArrayList<>();
        for (Slime slime : slimes) {
            AABB check = slime.getBoundingBox().inflate(0.001);
            boolean touchingSalt = BlockPos.betweenClosedStream(
                    BlockPos.containing(check.minX, check.minY, check.minZ),
                    BlockPos.containing(check.maxX, check.maxY, check.maxZ)
            ).anyMatch(pos -> level.getBlockState(pos).is(HHModTags.SALT_BLOCKS));
            if (touchingSalt) toHurt.add(slime);
        }
        for (Slime slime : toHurt) {
            slime.hurt(level.damageSources().magic(), 2.0f);
        }
    }
}