package alabaster.hearthandharvest.client.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.client.renderer.TrellisPlantModel;
import alabaster.hearthandharvest.client.renderer.TrellisPlantVisuals;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = HearthAndHarvest.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TrellisModelEvents {

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        TrellisPlantVisuals.load(Minecraft.getInstance().getResourceManager(), event::register);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        TrellisPlantVisuals.bake(models);
        Map<BakedModel, BakedModel> wrapped = new IdentityHashMap<>();
        for (Block block : List.of(HHModBlocks.TRELLIS.get(), HHModBlocks.CROP_TRELLIS.get())) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
                BakedModel model = models.get(location);
                if (model != null) models.put(location, wrapped.computeIfAbsent(model, TrellisPlantModel::new));
            }
        }
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        TrellisPlantVisuals.clearCache();
    }
}
