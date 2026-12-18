package alabaster.hearthandharvest.data.tags;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.tag.HHModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class HHBiomeTags extends BiomeTagsProvider {
    public HHBiomeTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, HearthAndHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.registerModTags();
    }

    protected void registerModTags() {
        tag(HHModTags.HAS_CROWS)
                .addTag(Tags.Biomes.IS_PLAINS)
                .addTag(Tags.Biomes.IS_FOREST);

        tag(HHModTags.HAS_CORN_MAZE)
                .addTag(Tags.Biomes.IS_PLAINS);

        tag(HHModTags.HAS_LILLIPUT_LANE)
                .addTag(Tags.Biomes.IS_FOREST)
                .addTag(Tags.Biomes.IS_BIRCH_FOREST)
                .addTag(Tags.Biomes.IS_TAIGA);

        tag(HHModTags.HAS_SALT_CAVES)
                .addTag(Tags.Biomes.IS_DRY_OVERWORLD)
                .addTag(Tags.Biomes.IS_DESERT)
                .addTag(Tags.Biomes.IS_BADLANDS)
                .addTag(Tags.Biomes.IS_SAVANNA)
                .addTag(Tags.Biomes.IS_BEACH);

        tag(HHModTags.HAS_CINNAMON_TREES)
                .addTag(Tags.Biomes.IS_SAVANNA)
                .addTag(Tags.Biomes.IS_JUNGLE);

        tag(HHModTags.HAS_APPLE_TREES)
                .add(Biomes.PLAINS)
                .add(Biomes.SUNFLOWER_PLAINS)
                .add(Biomes.MEADOW);

        tag(HHModTags.HAS_FRUITING_CHERRY_TREES)
                .add(Biomes.CHERRY_GROVE);
    }
}