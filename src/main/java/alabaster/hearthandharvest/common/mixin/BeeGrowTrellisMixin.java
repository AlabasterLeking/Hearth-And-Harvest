package alabaster.hearthandharvest.common.mixin;

import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.entity.animal.Bee$BeeGrowCropGoal")
public abstract class BeeGrowTrellisMixin {
    @Shadow
    @Final
    Bee this$0;

    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0))
    private boolean hearthandharvest$growTrellis(BlockState state, TagKey<Block> tag, Operation<Boolean> original, @Local BlockPos pos) {
        boolean growable = original.call(state, tag);
        if (!growable || !(state.getBlock() instanceof TrellisBlock) || !(this$0.level() instanceof ServerLevel level)) return growable;
        if (TrellisBlock.growByBee(level, pos, state)) {
            level.levelEvent(2011, pos, 15);
            ((BeeAccessor) this$0).hearthandharvest$incrementNumCropsGrownSincePollination();
        }
        return false;
    }
}