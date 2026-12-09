package alabaster.hearthandharvest.common.mixin;

import alabaster.hearthandharvest.common.utilities.VillagerFarming;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerPickUpMixin {

    @Inject(method = "wantsToPickUp", at = @At("RETURN"), cancellable = true)
    private void hearthandharvest$pickUpHarvest(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && VillagerFarming.wantsHarvest((Villager) (Object) this, stack)) cir.setReturnValue(true);
    }
}
