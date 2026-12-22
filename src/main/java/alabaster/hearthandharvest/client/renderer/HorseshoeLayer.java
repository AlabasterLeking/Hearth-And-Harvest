package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.event.HorseshoeEventHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public class HorseshoeLayer<T extends AbstractHorse, M extends HorseModel<T>> extends RenderLayer<T, M> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "horseshoes"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "textures/entity/horse/horseshoes.png");

    private final HorseModel<T> model;

    public HorseshoeLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        this.model = new HorseModel<>(models.bakeLayer(LAYER_LOCATION));
    }

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(HorseModel.createBodyMesh(new CubeDeformation(0.25F, 0.05F, 0.25F)), 64, 64);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T horse, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (horse.isBaby() || HorseshoeEventHandler.getHorseshoe(horse).isEmpty()) return;
        getParentModel().copyPropertiesTo(model);
        model.prepareMobModel(horse, limbSwing, limbSwingAmount, partialTick);
        model.setupAnim(horse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
    }
}