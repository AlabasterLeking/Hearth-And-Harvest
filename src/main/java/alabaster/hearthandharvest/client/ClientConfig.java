package alabaster.hearthandharvest.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue TRELLIS_PLACEMENT_PREVIEW;
    public static final ModConfigSpec.EnumValue<FertilizerDisplay> WATERING_CAN_FERTILIZER_DISPLAY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        TRELLIS_PLACEMENT_PREVIEW = builder.comment("Whether a ghost preview of the trellis piece is shown before placing").define("trellisPlacementPreview", true);
        WATERING_CAN_FERTILIZER_DISPLAY = builder.comment("How a watering can's loaded fertilizer is shown on its inventory slot: BAR shows a green bar above the water bar, ICON shows the loaded fertilizer in the corner").defineEnum("wateringCanFertilizerDisplay", FertilizerDisplay.BAR);
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    public enum FertilizerDisplay {
        BAR,
        ICON
    }
}
