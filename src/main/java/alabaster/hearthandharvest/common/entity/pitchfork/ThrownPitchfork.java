package alabaster.hearthandharvest.common.entity.pitchfork;

import alabaster.hearthandharvest.common.advancement.HHSimpleTrigger;
import alabaster.hearthandharvest.common.entity.ThrownTool;
import alabaster.hearthandharvest.common.registry.HHModEffects;
import alabaster.hearthandharvest.common.registry.HHModEntities;
import alabaster.hearthandharvest.common.registry.HHModSounds;
import alabaster.hearthandharvest.common.registry.HHModTriggers;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ThrownPitchfork extends ThrownTool {

    public ThrownPitchfork(EntityType<? extends ThrownPitchfork> type, Level level) {
        super(type, level);
    }

    public ThrownPitchfork(Level level, LivingEntity shooter, ItemStack stack) {
        super(HHModEntities.THROWN_PITCHFORK.get(), level, shooter, stack, 2.5);
    }

    @Override
    protected HHSimpleTrigger killTrigger() {
        return HHModTriggers.PITCHFORK_KILL.get();
    }

    @Override
    protected boolean ignoresEntities() {
        return this.isNoPhysics();
    }

    @Override
    protected void onHurtEntity(Entity entity) {
        if (entity instanceof LivingEntity target)
            target.addEffect(new MobEffectInstance(HHModEffects.PINNED, 200, 0));
    }

    @Override
    public byte getPierceLevel() {
        return 2;
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return HHModSounds.PITCHFORK_HIT.get();
    }
}