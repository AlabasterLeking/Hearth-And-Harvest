package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.entity.SprinklerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix4f;

public class SprinklerRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {

    public static final ResourceLocation HEAD = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/sprinkler_head");

    private static final float INNER_MIN = 3f / 16f;
    private static final float INNER_MAX = 13f / 16f;
    private static final float FLUID_BOTTOM = 1f / 16f;
    private static final float FLUID_TOP = 7f / 16f;

    private final ModelBlockRenderer modelRenderer;

    public SprinklerRenderer(BlockEntityRendererProvider.Context ctx) {
        this.modelRenderer = ctx.getBlockRenderDispatcher().getModelRenderer();
    }

    @Override
    public void render(SprinklerBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        renderHead(be, partialTick, poseStack, buffer, packedLight, packedOverlay);
        renderFluid(be, poseStack, buffer, packedLight, packedOverlay);
    }

    private void renderHead(SprinklerBlockEntity be, float partialTick, PoseStack poseStack,
                            MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BakedModel head = DisplayModels.get(HEAD);
        if (head == null) return;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(be.getAngle(partialTick)));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        modelRenderer.renderModel(poseStack.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), be.getBlockState(), head,
                1.0F, 1.0F, 1.0F, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();
    }

    private void renderFluid(SprinklerBlockEntity be, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        FluidStack fluid = be.tank.getFluid();
        if (fluid.isEmpty()) return;

        float fill = (float) fluid.getAmount() / SprinklerBlockEntity.CAPACITY;
        float surfaceY = FLUID_BOTTOM + fill * (FLUID_TOP - FLUID_BOTTOM);

        Level level = be.getLevel();
        int biomeColor = level != null
                ? BiomeColors.getAverageWaterColor(level, be.getBlockPos())
                : 0x3F76E4;
        float r = ((biomeColor >> 16) & 0xFF) / 255f;
        float g = ((biomeColor >> 8) & 0xFF) / 255f;
        float b = (biomeColor & 0xFF) / 255f;

        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ext.getStillTexture(fluid));

        float du = sprite.getU1() - sprite.getU0();
        float dv = sprite.getV1() - sprite.getV0();
        float u0 = sprite.getU0(), u1 = u0 + du * (INNER_MAX - INNER_MIN);
        float v0 = sprite.getV0(), v1 = v0 + dv * (INNER_MAX - INNER_MIN);

        Matrix4f pose = poseStack.last().pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));

        vc.addVertex(pose, INNER_MIN, surfaceY, INNER_MIN).setColor(r, g, b, 0.8f).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        vc.addVertex(pose, INNER_MIN, surfaceY, INNER_MAX).setColor(r, g, b, 0.8f).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        vc.addVertex(pose, INNER_MAX, surfaceY, INNER_MAX).setColor(r, g, b, 0.8f).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        vc.addVertex(pose, INNER_MAX, surfaceY, INNER_MIN).setColor(r, g, b, 0.8f).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
    }
}
