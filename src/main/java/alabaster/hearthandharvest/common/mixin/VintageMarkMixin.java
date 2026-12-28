package alabaster.hearthandharvest.common.mixin;

import alabaster.hearthandharvest.client.renderer.VintageMarkModel;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
public abstract class VintageMarkMixin {
    @ModifyReturnValue(method = "getModel", at = @At("RETURN"), require = 0)
    private BakedModel hearthandharvest$addVintageMark(BakedModel original, @Local(argsOnly = true) ItemStack stack) {
        return VintageMarkModel.withMark(original, stack);
    }
}