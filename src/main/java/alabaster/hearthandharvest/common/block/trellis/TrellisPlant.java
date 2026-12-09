package alabaster.hearthandharvest.common.block.trellis;

import alabaster.hearthandharvest.HearthAndHarvest;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, bus = EventBusSubscriber.Bus.MOD)
public record TrellisPlant(Ingredient plantingItem, int maxAge, float growthChance, Optional<Spread> spread,
                           Optional<TagKey<Block>> soil, Optional<Harvest> harvest, Optional<ItemStack> shearDrop,
                           boolean bonemealable, boolean crowEdible, Optional<Item> seasonItem,
                           Optional<ContactEffect> contactEffect, Optional<Glow> glow) {

    public static final Codec<TrellisPlant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("planting_item").forGetter(TrellisPlant::plantingItem),
            Codec.intRange(0, 15).optionalFieldOf("max_age", 0).forGetter(TrellisPlant::maxAge),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("growth_chance", 0.2F).forGetter(TrellisPlant::growthChance),
            Spread.CODEC.optionalFieldOf("spread").forGetter(TrellisPlant::spread),
            TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("soil").forGetter(TrellisPlant::soil),
            Harvest.CODEC.optionalFieldOf("harvest").forGetter(TrellisPlant::harvest),
            ItemStack.CODEC.optionalFieldOf("shear_drop").forGetter(TrellisPlant::shearDrop),
            Codec.BOOL.optionalFieldOf("bonemealable", false).forGetter(TrellisPlant::bonemealable),
            Codec.BOOL.optionalFieldOf("crow_edible", false).forGetter(TrellisPlant::crowEdible),
            BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("season_item").forGetter(TrellisPlant::seasonItem),
            ContactEffect.CODEC.optionalFieldOf("contact_effect").forGetter(TrellisPlant::contactEffect),
            Glow.CODEC.optionalFieldOf("glow").forGetter(TrellisPlant::glow)
    ).apply(instance, TrellisPlant::new));

    public static final ResourceKey<Registry<TrellisPlant>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "trellis_plant"));

    @SubscribeEvent
    public static void onNewRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY_KEY, CODEC, CODEC);
    }

    @Nullable
    public static TrellisPlant get(RegistryAccess access, @Nullable ResourceLocation id) {
        if (id == null) return null;
        return access.registry(REGISTRY_KEY).map(registry -> registry.get(id)).orElse(null);
    }

    @Nullable
    public static ResourceLocation findByPlantingItem(RegistryAccess access, ItemStack stack) {
        if (stack.isEmpty()) return null;
        Registry<TrellisPlant> registry = access.registry(REGISTRY_KEY).orElse(null);
        if (registry == null) return null;
        for (Map.Entry<ResourceKey<TrellisPlant>, TrellisPlant> entry : registry.entrySet()) {
            if (entry.getValue().plantingItem().test(stack)) return entry.getKey().location();
        }
        return null;
    }

    public boolean isMature(int age) {
        return age >= maxAge;
    }

    public boolean canHarvest(int age) {
        return harvest.isPresent() && isMature(age);
    }

    public boolean glows(int age) {
        return glow.map(mode -> mode == Glow.ALWAYS || isMature(age)).orElse(false);
    }

    public record Spread(Pattern pattern, float chance, Optional<Integer> maxHeight) {
        public static final Codec<Spread> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Pattern.CODEC.optionalFieldOf("pattern", Pattern.CREEPING).forGetter(Spread::pattern),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Spread::chance),
                Codec.intRange(0, 384).optionalFieldOf("max_height").forGetter(Spread::maxHeight)
        ).apply(instance, Spread::new));
    }

    public record Harvest(Item item, IntProvider count, int resetAge, Optional<Holder<SoundEvent>> sound, List<BonusDrop> bonus) {
        public static final Codec<Harvest> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Harvest::item),
                IntProvider.POSITIVE_CODEC.optionalFieldOf("count", ConstantInt.of(1)).forGetter(Harvest::count),
                Codec.intRange(0, 15).optionalFieldOf("reset_age", 0).forGetter(Harvest::resetAge),
                SoundEvent.CODEC.optionalFieldOf("sound").forGetter(Harvest::sound),
                BonusDrop.CODEC.listOf().optionalFieldOf("bonus", List.of()).forGetter(Harvest::bonus)
        ).apply(instance, Harvest::new));
    }

    public record BonusDrop(Item item, float chance, IntProvider count) {
        public static final Codec<BonusDrop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(BonusDrop::item),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(BonusDrop::chance),
                IntProvider.POSITIVE_CODEC.optionalFieldOf("count", ConstantInt.of(1)).forGetter(BonusDrop::count)
        ).apply(instance, BonusDrop::new));
    }

    public record ContactEffect(Holder<MobEffect> effect, int duration, int amplifier, boolean matureOnly,
                                Optional<TagKey<EntityType<?>>> immune) {
        public static final Codec<ContactEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                MobEffect.CODEC.fieldOf("effect").forGetter(ContactEffect::effect),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 40).forGetter(ContactEffect::duration),
                Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(ContactEffect::amplifier),
                Codec.BOOL.optionalFieldOf("mature_only", false).forGetter(ContactEffect::matureOnly),
                TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("immune").forGetter(ContactEffect::immune)
        ).apply(instance, ContactEffect::new));
    }

    public enum Pattern implements StringRepresentable {
        CREEPING("creeping"),
        CLIMBING("climbing"),
        HANGING("hanging");

        public static final Codec<Pattern> CODEC = StringRepresentable.fromEnum(Pattern::values);

        private final String name;

        Pattern(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum Glow implements StringRepresentable {
        ALWAYS("always"),
        MATURE("mature");

        public static final Codec<Glow> CODEC = StringRepresentable.fromEnum(Glow::values);

        private final String name;

        Glow(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
