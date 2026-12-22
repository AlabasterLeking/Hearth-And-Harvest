package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.common.block.entity.TrellisBlockEntity;
import alabaster.hearthandharvest.common.block.trellis.LegacyTrellisPlant;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TrellisPlantModel extends BakedModelWrapper<BakedModel> {

    private final TextureAtlasSprite particle;

    public TrellisPlantModel(BakedModel original, TextureAtlasSprite particle) {
        super(original);
        this.particle = particle;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return particle;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData, @Nullable RenderType renderType) {
        List<BakedQuad> base = super.getQuads(state, side, rand, extraData, renderType);
        if (side != null || state == null || !(state.getBlock() instanceof TrellisBlock trellis)) return base;
        if (renderType != null && renderType != RenderType.cutout()) return base;

        ResourceLocation id;
        int age;
        LegacyTrellisPlant legacy = trellis.getLegacyPlant(state);
        TrellisBlockEntity.PlantModel data = extraData.get(TrellisBlockEntity.PLANT_MODEL);
        if (legacy != LegacyTrellisPlant.NONE) {
            // TEMP: old trellises keep their plant in the blockstate until they migrate
            id = legacy.id();
            age = trellis.getLegacyAge(state);
        } else if (data != null) {
            id = data.id();
            age = data.age();
        } else {
            return base;
        }

        List<BakedQuad> overlay = TrellisPlantVisuals.getQuads(id, age, TrellisBlock.shapeMask(state));
        if (overlay.isEmpty()) return base;
        List<BakedQuad> quads = new ArrayList<>(base.size() + overlay.size());
        quads.addAll(base);
        quads.addAll(overlay);
        return quads;
    }
}