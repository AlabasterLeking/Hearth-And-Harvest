package alabaster.hearthandharvest.common.effect;

import alabaster.hearthandharvest.Config;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class WarmthEffect extends MobEffect {

    public WarmthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF2893C);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.getTicksFrozen() > 0) entity.setTicksFrozen(0);
        if (!entity.level().isClientSide() && Config.WARMTH_FIRE_HEALING.get() && entity.getHealth() < entity.getMaxHealth()
                && entity.tickCount % Math.max(20, 80 >> amplifier) == 0 && isNearWarmth(entity)) {
            entity.heal(1.0F);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    public static boolean isNearWarmth(LivingEntity entity) {
        Level level = entity.level();
        BlockPos center = entity.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(HHModTags.WARMTH_SOURCES) && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT))) {
                return true;
            }
        }
        return false;
    }
}
