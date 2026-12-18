package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import alabaster.hearthandharvest.common.block.entity.ScarecrowBlockEntity;
import alabaster.hearthandharvest.common.entity.crow.CrowEntity;
import alabaster.hearthandharvest.client.renderer.crow.CrowModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

public class ScarecrowRenderer implements BlockEntityRenderer<ScarecrowBlockEntity> {
    private static final ResourceLocation CROW_TEXTURE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "textures/entity/crow.png");
    private static final float CROW_SCALE = 0.9F;
    private static final float LOOK_INTERVAL = 25.0F;
    private static final float LOOK_TURN_TICKS = 3.0F;
    private static final float LOOK_YAW = 1.0F;
    private static final float LOOK_PITCH = 0.3F;
    private static final float FLAP_INTERVAL = 60.0F;
    private static final float FLAP_TICKS = 10.0F;
    private static final float FLAP_BEATS = 2.0F;
    private static final float FLAP_ANGLE = 1.2F;

    private final BlockRenderDispatcher blockRenderer;
    private final CrowModel<CrowEntity> crowModel;

    public ScarecrowRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.crowModel = new CrowModel<>(context.bakeLayer(CrowModel.LAYER_LOCATION));
    }

    @Override
    public void render(ScarecrowBlockEntity scarecrow, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = scarecrow.getBlockState();
        if (!(state.getBlock() instanceof ScarecrowBlock)) return;
        float yaw = scarecrow.hasYaw() ? scarecrow.getYaw(partialTick) : ScarecrowBlock.facingYaw(state.getValue(ScarecrowBlock.ROTATION));

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        BakedModel model = blockRenderer.getBlockModel(state);
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), state, model,
                1.0F, 1.0F, 1.0F, light, overlay, ModelData.EMPTY, RenderType.cutout());

        int crows = Math.min(scarecrow.getPerchedCrows(), ScarecrowBlockEntity.PERCHES.length);
        float time = scarecrow.getLevel() != null ? scarecrow.getLevel().getGameTime() % 24000L + partialTick : 0.0F;
        for (int slot = 0; slot < crows; slot++) {
            renderCrow(poseStack, buffer, light, slot, scarecrow.getBlockPos().asLong() * 31L + slot, time);
        }
        poseStack.popPose();
    }

    private void renderCrow(PoseStack poseStack, MultiBufferSource buffer, int light, int slot, long seed, float time) {
        Vec3 perch = ScarecrowBlockEntity.PERCHES[slot];
        poseStack.pushPose();
        poseStack.translate(perch.x / 16.0D, perch.y / 16.0D, perch.z / 16.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(ScarecrowBlockEntity.PERCH_YAWS[slot]));
        poseStack.scale(-CROW_SCALE, -CROW_SCALE, CROW_SCALE);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        crowModel.root().getAllParts().forEach(ModelPart::resetPose);
        lookAround(crowModel.root().getChild("head"), seed, time);
        ModelPart wings = crowModel.root().getChild("wings");
        flap(wings.getChild("leftwing"), wings.getChild("rightwing"), seed, time);
        crowModel.renderToBuffer(poseStack, buffer.getBuffer(crowModel.renderType(CROW_TEXTURE)), light, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
    }

    private static void lookAround(ModelPart head, long seed, float time) {
        float t = (time + (seed & 31L)) / LOOK_INTERVAL;
        long index = Mth.floor(t);
        float blend = Mth.clamp((t - index) * LOOK_INTERVAL / LOOK_TURN_TICKS, 0.0F, 1.0F);
        head.yRot += Mth.lerp(blend, lookValue(seed, index - 1, 0), lookValue(seed, index, 0)) * LOOK_YAW;
        head.xRot += Mth.lerp(blend, lookValue(seed, index - 1, 1), lookValue(seed, index, 1)) * LOOK_PITCH;
    }

    private static void flap(ModelPart left, ModelPart right, long seed, float time) {
        float t = (time + (seed & 63L)) / FLAP_INTERVAL;
        long index = Mth.floor(t);
        if (lookValue(seed, index, 3) < 0.0F) return;
        float start = (lookValue(seed, index, 2) * 0.5F + 0.5F) * (FLAP_INTERVAL - FLAP_TICKS);
        float progress = ((t - index) * FLAP_INTERVAL - start) / FLAP_TICKS;
        if (progress < 0.0F || progress > 1.0F) return;
        float angle = Mth.abs(Mth.sin(progress * FLAP_BEATS * Mth.PI)) * FLAP_ANGLE;
        left.zRot -= angle;
        right.zRot += angle;
    }

    private static float lookValue(long seed, long index, int axis) {
        long hash = HashCommon.mix(seed * 0x9E3779B97F4A7C15L + index * 8L + axis);
        return ((hash >>> 40) / (float) (1 << 24)) * 2.0F - 1.0F;
    }

    @Override
    public AABB getRenderBoundingBox(ScarecrowBlockEntity scarecrow) {
        BlockPos pos = scarecrow.getBlockPos();
        return new AABB(pos.getX() - 0.5D, pos.getY(), pos.getZ() - 0.5D, pos.getX() + 1.5D, pos.getY() + 2.4D, pos.getZ() + 1.5D);
    }
}