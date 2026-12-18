package alabaster.hearthandharvest.common.registry;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.effect.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HHModEffects {

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, HearthAndHarvest.MODID);

    public static final Holder<MobEffect> PUNGENT = EFFECTS.register("pungent", () -> new HHMobEffect(MobEffectCategory.HARMFUL, 0xD2E962));
    public static final Holder<MobEffect> TEMPTING = EFFECTS.register("tempting", () -> new HHMobEffect(MobEffectCategory.BENEFICIAL, 0xF26F17));
    public static final Holder<MobEffect> DRUNK = EFFECTS.register("drunk", DrunkEffect::new);
    public static final Holder<MobEffect> PRICKLY = EFFECTS.register("prickly", PricklyEffect::new);
    public static final Holder<MobEffect> CLARITY = EFFECTS.register("clarity", () -> new HHMobEffect(MobEffectCategory.BENEFICIAL, 0x64B1F1));
    public static final Holder<MobEffect> PINNED = EFFECTS.register("pinned", PinnedEffect::new);
    public static final Holder<MobEffect> HORSE_BOOST = EFFECTS.register("horse_boost", HorseBoostEffect::new);
    public static final Holder<MobEffect> WARMTH = EFFECTS.register("warmth", WarmthEffect::new);
}