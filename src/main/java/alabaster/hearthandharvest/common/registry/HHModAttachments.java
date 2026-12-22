package alabaster.hearthandharvest.common.registry;

import alabaster.hearthandharvest.HearthAndHarvest;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class HHModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, HearthAndHarvest.MODID);

    // Game time a fed animal drops manure. Only present while a drop is pending.
    public static final Supplier<AttachmentType<Long>> MANURE_POOP_AT =
            ATTACHMENT_TYPES.register("manure_poop_timer", () ->
                    AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build()
            );

    // Game time an entity can poop again. Only present while on cooldown.
    public static final Supplier<AttachmentType<Long>> MANURE_COOLDOWN_UNTIL =
            ATTACHMENT_TYPES.register("manure_poop_cooldown", () ->
                    AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build()
            );

    // Game time of the player's last manual poop. -300 default = no cooldown on first use.
    public static final Supplier<AttachmentType<Long>> PLAYER_LAST_POOP_TIME =
            ATTACHMENT_TYPES.register("player_last_poop_time", () ->
                    AttachmentType.builder(() -> -300L).serialize(Codec.LONG).build()
            );

    // Game time fly particles stop following an entity hit by manure. Only present while flies are active.
    public static final Supplier<AttachmentType<Long>> MANURE_FLIES_UNTIL =
            ATTACHMENT_TYPES.register("manure_fly_ticks", () ->
                    AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build()
            );

    // Game time a chicken can be plucked again.
    public static final Supplier<AttachmentType<Long>> PLUCK_COOLDOWN_UNTIL =
            ATTACHMENT_TYPES.register("pluck_cooldown", () ->
                    AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build()
            );

    // Packed position of the nest a chicken is walking to. 0 = no claim. Not saved.
    public static final Supplier<AttachmentType<Long>> CLAIMED_NEST =
            ATTACHMENT_TYPES.register("claimed_nest", () ->
                    AttachmentType.builder(() -> 0L).build()
            );

    // Stores the actual ItemStack so enchantments are preserved on removal.
    // Empty stack = no horseshoe equipped.
    public static final Supplier<AttachmentType<ItemStack>> HORSESHOE_ITEM =
            ATTACHMENT_TYPES.register("horseshoe_item",
                    () -> AttachmentType.builder(() -> ItemStack.EMPTY)
                            .serialize(ItemStack.OPTIONAL_CODEC)
                            .sync(ItemStack.OPTIONAL_STREAM_CODEC).build());
}