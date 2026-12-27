package alabaster.hearthandharvest.common.entity.cleaver;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.entity.ThrownTool;
import alabaster.hearthandharvest.common.registry.HHModEntities;
import alabaster.hearthandharvest.common.registry.HHModSounds;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ThrownCleaver extends ThrownTool {

    public ThrownCleaver(EntityType<? extends ThrownCleaver> type, Level level) {
        super(type, level);
    }

    public ThrownCleaver(Level level, LivingEntity shooter, ItemStack stack) {
        super(HHModEntities.THROWN_CLEAVER.get(), level, shooter, stack, 2.0);
    }

    @Override
    protected HHSimpleTrigger killTrigger() {
        return HHModTriggers.CLEAVER_KILL.get();
    }

    @Override
    protected DamageSource playerDamageSource(Player player) {
        return new DamageSource(super.playerDamageSource(player).typeHolder(), this, player);
    }

    @Override
    protected void afterHitEntity() {
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return HHModSounds.CLEAVER_HIT.get();
    }
}