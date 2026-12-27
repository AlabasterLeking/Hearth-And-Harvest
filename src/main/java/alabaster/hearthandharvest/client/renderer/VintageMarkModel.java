package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.common.item.VintageHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class VintageMarkModel extends BakedModelWrapper<BakedModel> {
    private static final Map<ResourceLocation, List<BakedQuad>> MARK_QUADS = new HashMap<>();
    private static final Map<BakedModel, Map<ResourceLocation, BakedModel>> MARKED = new WeakHashMap<>();

    private final ItemOverrides overrides;

    public VintageMarkModel(BakedModel originalModel) {
        super(originalModel);
        this.overrides = new MarkOverrides(originalModel);
    }

    public static void clearCaches() {
        MARK_QUADS.clear();
        MARKED.clear();
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    private static List<BakedQuad> markQuads(ResourceLocation texture) {
        return MARK_QUADS.computeIfAbsent(texture, VintageMarkModel::bakeMark);
    }

    private static List<BakedQuad> bakeMark(ResourceLocation texture) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(texture);
        if (MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name())) return List.of();

        List<BakedQuad> baked = UnbakedGeometryHelper.bakeElements(UnbakedGeometryHelper.createUnbakedItemElements(0, sprite), material -> sprite, BlockModelRotation.X0_Y0);
        List<BakedQuad> untinted = new ArrayList<>(baked.size());
        for (BakedQuad quad : baked) {
            untinted.add(new BakedQuad(quad.getVertices(), -1, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return List.copyOf(untinted);
    }

    private static class MarkOverrides extends ItemOverrides {
        private final BakedModel original;

        MarkOverrides(BakedModel original) {
            this.original = original;
        }

        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            BakedModel target = model instanceof VintageMarkModel ? original : model;
            BakedModel resolved = original.getOverrides().resolve(target, stack, level, entity, seed);
            if (resolved == null) resolved = target;

            ResourceLocation mark = VintageHelper.markTexture(stack);
            if (mark == null) return resolved;

            BakedModel base = resolved;
            return MARKED.computeIfAbsent(base, key -> new HashMap<>()).computeIfAbsent(mark, key -> new Marked(base, key));
        }
    }

    private static class Marked extends BakedModelWrapper<BakedModel> {
        private final ResourceLocation mark;
        private final Map<BakedModel, BakedModel> layered = new IdentityHashMap<>();

        Marked(BakedModel model, ResourceLocation mark) {
            super(model);
            this.mark = mark;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
            BakedModel transformed = originalModel.applyTransform(context, poseStack, applyLeftHandTransform);
            if (transformed.isGui3d() || transformed.isCustomRenderer()) return transformed;

            List<BakedQuad> quads = markQuads(mark);
            if (quads.isEmpty()) return transformed;
            return layered.computeIfAbsent(transformed, key -> new Layered(key, quads));
        }
    }

    private static class Layered extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> mark;

        Layered(BakedModel model, List<BakedQuad> mark) {
            super(model);
            this.mark = mark;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return withMark(originalModel.getQuads(state, side, rand), side);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData, @Nullable RenderType renderType) {
            return withMark(originalModel.getQuads(state, side, rand, extraData, renderType), side);
        }

        private List<BakedQuad> withMark(List<BakedQuad> quads, @Nullable Direction side) {
            if (side != null) return quads;
            List<BakedQuad> out = new ArrayList<>(quads.size() + mark.size());
            out.addAll(quads);
            out.addAll(mark);
            return out;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
            return List.of(this);
        }
    }
}
