package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.HearthAndHarvest;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class TrellisPlantVisuals {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DIRECTORY = HearthAndHarvest.MODID + "/trellis_plant";
    public static final ResourceLocation DEFAULT_TEMPLATE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/trellis/base/vine_overlay");
    private static final String[] SHAPES = {"middle_ew", "middle_ns", "side", "flat", "top"};
    private static final Direction[] FACES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private static volatile Map<ResourceLocation, Visual> visuals = Map.of();
    private static volatile Map<ResourceLocation, BakedModel[]> templates = Map.of();
    private static final Map<Key, List<BakedQuad>> QUAD_CACHE = new ConcurrentHashMap<>();

    private TrellisPlantVisuals() {
    }

    public static void load(ResourceManager resources, Consumer<ModelResourceLocation> register) {
        Map<ResourceLocation, Visual> loaded = new HashMap<>();
        Set<ResourceLocation> templateIds = new HashSet<>();
        for (Map.Entry<ResourceLocation, Resource> entry : resources.listResources(DIRECTORY, path -> path.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation file = entry.getKey();
            String path = file.getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(file.getNamespace(), path.substring(DIRECTORY.length() + 1, path.length() - ".json".length()));
            try (Reader reader = entry.getValue().openAsReader()) {
                Visual.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                        .resultOrPartial(error -> LOGGER.error("Couldn't parse trellis plant visual {}: {}", file, error))
                        .ifPresent(visual -> {
                            loaded.put(id, visual);
                            visual.stages().forEach(stage -> templateIds.add(stage.template()));
                        });
            } catch (Exception e) {
                LOGGER.error("Couldn't read trellis plant visual {}", file, e);
            }
        }
        for (ResourceLocation template : templateIds) {
            for (String shape : SHAPES) register.accept(ModelResourceLocation.standalone(template.withSuffix("_" + shape)));
        }
        visuals = Map.copyOf(loaded);
    }

    public static void bake(Map<ModelResourceLocation, BakedModel> models) {
        Map<ResourceLocation, BakedModel[]> baked = new HashMap<>();
        for (Visual visual : visuals.values()) {
            for (Stage stage : visual.stages()) {
                baked.computeIfAbsent(stage.template(), template -> {
                    BakedModel[] shapes = new BakedModel[SHAPES.length];
                    for (int i = 0; i < SHAPES.length; i++) {
                        shapes[i] = models.get(ModelResourceLocation.standalone(template.withSuffix("_" + SHAPES[i])));
                    }
                    return shapes;
                });
            }
        }
        templates = Map.copyOf(baked);
        QUAD_CACHE.clear();
    }

    public static void clearCache() {
        QUAD_CACHE.clear();
    }

    public static List<BakedQuad> getQuads(ResourceLocation id, int age, int shapeMask) {
        if (shapeMask == 0) return List.of();
        return QUAD_CACHE.computeIfAbsent(new Key(id, age, shapeMask), TrellisPlantVisuals::build);
    }

    private static List<BakedQuad> build(Key key) {
        Visual visual = visuals.get(key.id());
        if (visual == null || visual.stages().isEmpty()) return List.of();
        Stage stage = visual.stages().get(Mth.clamp(key.age(), 0, visual.stages().size() - 1));
        BakedModel[] shapes = templates.get(stage.template());
        if (shapes == null) return List.of();

        TextureAtlasSprite sprite = stage.texture()
                .map(texture -> Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(texture))
                .orElse(null);
        int tint = visual.tint().index;
        int mask = key.shapeMask();
        List<BakedQuad> quads = new ArrayList<>();
        if ((mask & 1) != 0) addShape(quads, shapes[0], 0, sprite, tint);
        if ((mask & 2) != 0) addShape(quads, shapes[1], 0, sprite, tint);
        if ((mask & 4) != 0) addShape(quads, shapes[2], 0, sprite, tint);
        if ((mask & 8) != 0) addShape(quads, shapes[2], 180, sprite, tint);
        if ((mask & 16) != 0) addShape(quads, shapes[2], 90, sprite, tint);
        if ((mask & 32) != 0) addShape(quads, shapes[2], 270, sprite, tint);
        if ((mask & 64) != 0) addShape(quads, shapes[3], 0, sprite, tint);
        if ((mask & 128) != 0) addShape(quads, shapes[4], 0, sprite, tint);
        return List.copyOf(quads);
    }

    private static void addShape(List<BakedQuad> out, @Nullable BakedModel model, int rotationY, @Nullable TextureAtlasSprite sprite, int tint) {
        if (model == null) return;
        Transformation transform = rotationY == 0 ? null : BlockModelRotation.by(0, rotationY).getRotation().blockCenterToCorner();
        RandomSource random = RandomSource.create(42L);
        for (Direction face : FACES) {
            for (BakedQuad quad : model.getQuads(null, face, random, ModelData.EMPTY, null)) {
                out.add(transformQuad(quad, transform, sprite, tint));
            }
        }
    }

    private static BakedQuad transformQuad(BakedQuad quad, @Nullable Transformation transform, @Nullable TextureAtlasSprite sprite, int tint) {
        int[] vertices = quad.getVertices().clone();
        Direction direction = quad.getDirection();
        if (transform != null) {
            QuadTransformers.applying(transform).processInPlace(new BakedQuad(vertices, quad.getTintIndex(), direction, quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
            direction = Direction.rotate(transform.getMatrix(), direction);
        }
        TextureAtlasSprite source = quad.getSprite();
        TextureAtlasSprite target = sprite == null ? source : sprite;
        if (target != source) {
            for (int i = 0; i < 4; i++) {
                int offset = i * IQuadTransformer.STRIDE + IQuadTransformer.UV0;
                float u = Float.intBitsToFloat(vertices[offset]);
                float v = Float.intBitsToFloat(vertices[offset + 1]);
                float fu = (u - source.getU0()) / (source.getU1() - source.getU0());
                float fv = (v - source.getV0()) / (source.getV1() - source.getV0());
                vertices[offset] = Float.floatToRawIntBits(target.getU(fu));
                vertices[offset + 1] = Float.floatToRawIntBits(target.getV(fv));
            }
        }
        return new BakedQuad(vertices, tint, direction, target, quad.isShade(), quad.hasAmbientOcclusion());
    }

    private record Key(ResourceLocation id, int age, int shapeMask) {
    }

    public record Visual(List<Stage> stages, Tint tint) {
        public static final Codec<Visual> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Stage.CODEC.listOf().fieldOf("stages").forGetter(Visual::stages),
                Tint.CODEC.optionalFieldOf("tint", Tint.NONE).forGetter(Visual::tint)
        ).apply(instance, Visual::new));
    }

    public record Stage(Optional<ResourceLocation> texture, ResourceLocation template) {
        private static final Codec<Stage> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(Stage::texture),
                ResourceLocation.CODEC.optionalFieldOf("template", DEFAULT_TEMPLATE).forGetter(Stage::template)
        ).apply(instance, Stage::new));

        public static final Codec<Stage> CODEC = Codec.either(ResourceLocation.CODEC, FULL_CODEC).xmap(
                either -> either.map(texture -> new Stage(Optional.of(texture), DEFAULT_TEMPLATE), stage -> stage),
                stage -> stage.template().equals(DEFAULT_TEMPLATE) && stage.texture().isPresent() ? Either.<ResourceLocation, Stage>left(stage.texture().get()) : Either.<ResourceLocation, Stage>right(stage));
    }

    public enum Tint implements StringRepresentable {
        NONE("none", -1),
        FOLIAGE("foliage", 0),
        GRASS("grass", 1);

        public static final Codec<Tint> CODEC = StringRepresentable.fromEnum(Tint::values);

        private final String name;
        private final int index;

        Tint(String name, int index) {
            this.name = name;
            this.index = index;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
