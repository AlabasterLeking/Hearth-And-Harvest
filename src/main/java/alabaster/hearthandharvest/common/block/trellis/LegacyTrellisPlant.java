package alabaster.hearthandharvest.common.block.trellis;

import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;

// TEMP: the old hardcoded plant list, only used to read trellises saved before plants were data-driven
public enum LegacyTrellisPlant implements StringRepresentable {
    NONE, VINE, ROSE, RED_GRAPE, GREEN_GRAPE, HOPS;

    @Override
    public String getSerializedName() {
        return name().toLowerCase();
    }

    @Nullable
    public ResourceLocation id() {
        return this == NONE ? null : ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, getSerializedName());
    }
}
