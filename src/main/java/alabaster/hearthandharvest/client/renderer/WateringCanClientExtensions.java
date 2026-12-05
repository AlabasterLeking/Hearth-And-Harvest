package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.common.item.WateringCanItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

public class WateringCanClientExtensions implements IClientItemExtensions {
    private static final float TILT_TICKS = 6.0F;
    private static final float HELD_YAW = 20.0F * Mth.DEG_TO_RAD;
    private static final Vector3f GRIP = new Vector3f(0.208F, 0.181F, 0.167F);

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack itemStack) {
        return entity.isUsingItem() && entity.getUsedItemHand() == hand ? WateringCanArmPose.POURING.getValue() : null;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;

        if (player.isUsingItem() && player.getUsedItemHand() == hand) {
            poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
            float ticksUsed = itemInHand.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTick + 1.0F);
            float progress = Mth.clamp(ticksUsed / TILT_TICKS, 0.0F, 1.0F);
            float tilt = progress * progress * (3.0F - 2.0F * progress);
            float sway = Mth.sin(ticksUsed * WateringCanItem.SWAY_SPEED) * tilt;

            poseStack.translate(0.0F, 0.08F * tilt, -0.1F * tilt);
            poseStack.translate(side * GRIP.x(), GRIP.y(), GRIP.z());
            poseStack.mulPose(Axis.YP.rotationDegrees(side * sway * 15.0F));
            poseStack.mulPose(Axis.of(new Vector3f(-Mth.cos(HELD_YAW), 0.0F, side * Mth.sin(HELD_YAW))).rotationDegrees(45.0F * tilt));
            poseStack.translate(side * -GRIP.x(), -GRIP.y(), -GRIP.z());
            return true;
        }

        float swingRoot = Mth.sin(Mth.sqrt(swingProcess) * Mth.PI);
        poseStack.translate(side * -0.4F * swingRoot, 0.2F * Mth.sin(Mth.sqrt(swingProcess) * Mth.TWO_PI), -0.2F * Mth.sin(swingProcess * Mth.PI));
        poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        float swing = Mth.sin(swingProcess * swingProcess * Mth.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * (45.0F + swing * -20.0F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * swingRoot * -20.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(swingRoot * -80.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -45.0F));
        return true;
    }
}