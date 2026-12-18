package alabaster.hearthandharvest.common;

import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class HHWoodTypes {
    public static final BlockSetType CINNAMON_SET = BlockSetType.register(new BlockSetType(HearthAndHarvest.MODID + ":cinnamon"));
    public static final WoodType CINNAMON = WoodType.register(new WoodType(HearthAndHarvest.MODID + ":cinnamon", CINNAMON_SET));
}
