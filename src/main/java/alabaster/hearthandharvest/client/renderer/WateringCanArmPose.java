package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.common.item.WateringCanItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public class WateringCanArmPose {
    public static final EnumProxy<HumanoidModel.ArmPose> POURING = new EnumProxy<>(
            HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) WateringCanArmPose::applyTransform
    );

    private static void applyTransform(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        float ticks = entity.getTicksUsingItem() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float progress = Mth.clamp(ticks / 6.0F, 0.0F, 1.0F);
        float ease = progress * progress * (3.0F - 2.0F * progress);
        float sway = Mth.sin(ticks * WateringCanItem.SWAY_SPEED) * 0.3F;
        part.xRot = Mth.lerp(ease, part.xRot, -1.4F + model.head.xRot * 0.5F);
        part.yRot = Mth.lerp(ease, part.yRot, sway);
    }
}
