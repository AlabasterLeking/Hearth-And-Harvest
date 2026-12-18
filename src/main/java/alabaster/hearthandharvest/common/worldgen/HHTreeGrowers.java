package alabaster.hearthandharvest.common.worldgen;

import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

public class HHTreeGrowers {
    public static final TreeGrower CINNAMON = new TreeGrower(HearthAndHarvest.MODID + ":cinnamon", Optional.empty(), Optional.of(HHConfiguredFeatures.CINNAMON_TREE), Optional.empty());
    public static final TreeGrower APPLE = new TreeGrower(HearthAndHarvest.MODID + ":apple", Optional.empty(), Optional.of(HHConfiguredFeatures.APPLE_TREE), Optional.empty());
    public static final TreeGrower FRUITING_CHERRY = new TreeGrower(HearthAndHarvest.MODID + ":fruiting_cherry", Optional.empty(), Optional.of(HHConfiguredFeatures.FRUITING_CHERRY_TREE), Optional.empty());
}