package alabaster.hearthandharvest.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue TRELLIS_PLACEMENT_PREVIEW;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        TRELLIS_PLACEMENT_PREVIEW = builder.comment("Whether a ghost preview of the trellis piece is shown before placing").define("trellisPlacementPreview", true);
        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
