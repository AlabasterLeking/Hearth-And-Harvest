package alabaster.hearthandharvest.client.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.client.renderer.TrellisPlantModel;
import alabaster.hearthandharvest.client.renderer.TrellisPlantVisuals;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisMaterial;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, value = Dist.CLIENT)
public class TrellisModelEvents {

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        TrellisPlantVisuals.load(Minecraft.getInstance().getResourceManager(), event::register);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        TrellisPlantVisuals.bake(models);
        Map<TrellisMaterial, TextureAtlasSprite> particles = new EnumMap<>(TrellisMaterial.class);
        Map<TrellisMaterial, Map<BakedModel, BakedModel>> wrapped = new EnumMap<>(TrellisMaterial.class);
        for (TrellisMaterial material : TrellisMaterial.values()) {
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/" + material.woodTexture);
            particles.put(material, event.getTextureGetter().apply(new Material(InventoryMenu.BLOCK_ATLAS, texture)));
            wrapped.put(material, new IdentityHashMap<>());
        }
        for (Block block : List.of(HHModBlocks.TRELLIS.get(), HHModBlocks.CROP_TRELLIS.get())) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
                BakedModel model = models.get(location);
                if (model == null) continue;
                TrellisMaterial material = state.getValue(TrellisBlock.MATERIAL);
                models.put(location, wrapped.get(material).computeIfAbsent(model, original -> new TrellisPlantModel(original, particles.get(material))));
            }
        }
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        TrellisPlantVisuals.clearCache();
    }
}