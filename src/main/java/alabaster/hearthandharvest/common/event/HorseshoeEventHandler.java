package alabaster.hearthandharvest.common.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class HorseshoeEventHandler {

    public static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "horseshoe_speed");

    public static ItemStack getHorseshoe(AbstractHorse horse) {
        return horse.hasData(HHModAttachments.HORSESHOE_ITEM) ? horse.getData(HHModAttachments.HORSESHOE_ITEM) : ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack shears = event.getItemStack();
        if (!(event.getTarget() instanceof AbstractHorse horse) || !shears.is(Tags.Items.TOOLS_SHEAR)) return;
        if (player.isSecondaryUseActive() || !horse.isTamed() || horse.isVehicle()) return;
        ItemStack shoe = getHorseshoe(horse).copy();
        if (shoe.isEmpty()) return;
        if (!horse.level().isClientSide()) {
            horse.removeData(HHModAttachments.HORSESHOE_ITEM);
            if (!player.getInventory().add(shoe)) player.drop(shoe, false);
            shears.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            horse.level().playSound(null, horse, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 1.0f, 0.8f);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(horse.level().isClientSide()));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractHorse horse)) return;
        if (horse.level().isClientSide()) return;

        AttributeInstance speedAttr = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (getHorseshoe(horse).isEmpty()) {
            if (speedAttr != null && speedAttr.hasModifier(SPEED_MODIFIER_ID))
                speedAttr.removeModifier(SPEED_MODIFIER_ID);
            return;
        }

        if (!horse.hasEffect(MobEffects.FIRE_RESISTANCE))
            horse.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));

        if (speedAttr == null) return;
        double bonus = 0.0D;
        if (horse.onGround()) {
            float factor = horse.level().getBlockState(horse.blockPosition().below()).getBlock().getSpeedFactor();
            if (factor < 1.0f) bonus = (1.0f / factor) - 1.0f;
        }
        AttributeModifier current = speedAttr.getModifier(SPEED_MODIFIER_ID);
        if (bonus > 0.0D) {
            if (current == null || current.amount() != bonus)
                speedAttr.addOrUpdateTransientModifier(new AttributeModifier(SPEED_MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (current != null) {
            speedAttr.removeModifier(SPEED_MODIFIER_ID);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof AbstractHorse horse)) return;
        ItemStack shoe = getHorseshoe(horse);
        if (shoe.isEmpty()) return;
        if (horse.level().isClientSide()) return;
        horse.spawnAtLocation(shoe.copy());
        horse.removeData(HHModAttachments.HORSESHOE_ITEM);
    }
}