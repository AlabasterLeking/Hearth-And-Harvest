package alabaster.hearthandharvest.common.mixin;

import alabaster.hearthandharvest.common.utilities.VillagerFarming;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(HarvestFarmland.class)
public abstract class HarvestFarmlandMixin {

    @Shadow
    @Nullable
    private BlockPos aboveFarmlandPos;

    @Shadow
    private long nextOkStartTime;

    @Shadow
    @Final
    private List<BlockPos> validFarmlandAroundVillager;

    @Shadow
    @Nullable
    private BlockPos getValidFarmland(ServerLevel level) {
        throw new AssertionError();
    }

    @Inject(method = "validPos", at = @At("HEAD"), cancellable = true)
    private void hearthandharvest$targetMatureCorn(BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (VillagerFarming.hasMatureCorn(level, pos)) cir.setReturnValue(true);
    }

    @Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;J)V", at = @At("HEAD"))
    private void hearthandharvest$harvestCorn(ServerLevel level, Villager villager, long gameTime, CallbackInfo ci) {
        BlockPos target = aboveFarmlandPos;
        if (target == null || gameTime <= nextOkStartTime || !VillagerFarming.isCornStalk(level, target) || !VillagerFarming.canReachCorn(target, villager)) return;
        VillagerFarming.harvestCorn(level, target, villager);
        validFarmlandAroundVillager.remove(target);
        aboveFarmlandPos = getValidFarmland(level);
        if (aboveFarmlandPos == null) return;
        nextOkStartTime = gameTime + 20L;
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(aboveFarmlandPos), 0.5F, 1));
        villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(aboveFarmlandPos));
    }

    @ModifyArg(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;J)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"), index = 1)
    private BlockState hearthandharvest$plantPassableCorn(BlockState state) {
        return VillagerFarming.villagerPlanted(state);
    }
}