package alabaster.hearthandharvest.integration.moonlight.mixin;

import alabaster.hearthandharvest.common.item.WineBottleItem;
import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.fluids.FluidContainerList;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SoftFluidStack.class, remap = false)
public abstract class SoftFluidStackMixin {

    @Inject(method = "fromItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/HolderLookup$Provider;)Lcom/mojang/datafixers/util/Pair;", at = @At("RETURN"))
    private static void hearthandharvest$countServings(ItemStack stack, HolderLookup.Provider registries, CallbackInfoReturnable<Pair<SoftFluidStack, FluidContainerList.Category>> cir) {
        Pair<SoftFluidStack, FluidContainerList.Category> result = cir.getReturnValue();
        if (result != null && stack.getItem() instanceof WineBottleItem bottle && bottle.isOpened(stack)) {
            result.getFirst().setCount(bottle.getGlasses(stack));
        }
    }
}
