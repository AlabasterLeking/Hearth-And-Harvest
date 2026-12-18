package alabaster.hearthandharvest.data.tags;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModEntities;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class HHEntityTags extends EntityTypeTagsProvider
{
    public HHEntityTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, HearthAndHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(HHModTags.CAN_BE_BUTCHERED).add(
                EntityType.CHICKEN,
                EntityType.COW,
                EntityType.PIG,
                EntityType.SHEEP,
                EntityType.RABBIT
        );

        this.tag(HHModTags.DOES_NOT_POOP).add(
                EntityType.CHICKEN,
                HHModEntities.CROW.get(),
                EntityType.BEE,
                EntityType.PARROT,
                EntityType.AXOLOTL,
                EntityType.FROG,
                EntityType.TURTLE,
                EntityType.STRIDER,
                EntityType.CAT,
                EntityType.OCELOT
        );

        this.tag(HHModTags.CAN_POOP).add(
                EntityType.COW,
                EntityType.MOOSHROOM,
                EntityType.PIG,
                EntityType.SHEEP,
                EntityType.GOAT,
                EntityType.HORSE,
                EntityType.DONKEY,
                EntityType.MULE,
                EntityType.LLAMA,
                EntityType.TRADER_LLAMA,
                EntityType.CAMEL,
                EntityType.RABBIT,
                EntityType.SNIFFER
        );

        this.tag(HHModTags.SCARY_FOR_CROW).add(
                EntityType.PLAYER,
                EntityType.VILLAGER
        );

        this.tag(HHModTags.NEST_LAYERS)
                .add(EntityType.CHICKEN)
                .addOptional(ResourceLocation.fromNamespaceAndPath("environmental", "duck"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "turkey"));
    }
}