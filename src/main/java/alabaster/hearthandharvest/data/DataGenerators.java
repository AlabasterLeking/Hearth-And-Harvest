package alabaster.hearthandharvest.data;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.data.loot.HHBlockLoot;
import alabaster.hearthandharvest.data.recipe.Recipes;
import alabaster.hearthandharvest.data.tags.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = HearthAndHarvest.MODID)
public class DataGenerators {
    public DataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper helper = event.getExistingFileHelper();
        HHBlockTags blockTags = new HHBlockTags(output, lookupProvider, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new HHItemTags(output, lookupProvider, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new HHEntityTags(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new HHBiomeTags(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new HHEnchantmentTags(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new Recipes(output, lookupProvider));
        generator.addProvider(event.includeServer(), new Advancements(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Collections.emptySet(), List.of(
                new LootTableProvider.SubProviderEntry(HHBlockLoot::new, LootContextParamSets.BLOCK)
        ), lookupProvider));
        BlockStates blockStates = new BlockStates(output, helper);
        generator.addProvider(event.includeClient(), new HHSpriteSourceProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeClient(), blockStates);
        generator.addProvider(event.includeClient(), new ItemModels(output, blockStates.models().existingFileHelper));
        generator.addProvider(event.includeClient(), new JarItemModelProvider(output));
        generator.addProvider(event.includeClient(), new VintageItemModelProvider(output));
        generator.addProvider(event.includeServer(), new DatapackProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new DataMaps(output, lookupProvider));
        generator.addProvider(event.includeClient(), new SoundDefinitions(output, helper));
    }
}