package alabaster.hearthandharvest.integration;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

public final class HHCompat {
    public static final String ENVIRONMENTAL = "environmental";
    public static final String UPGRADE_AQUATIC = "upgrade_aquatic";
    public static final String ATMOSPHERIC = "atmospheric";
    public static final String MY_NETHERS_DELIGHT = "mynethersdelight";
    public static final String NEAPOLITAN = "neapolitan";
    public static final String AUTUMNITY = "autumnity";

    private HHCompat() {
    }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId) || DatagenModLoader.isRunningDataGen();
    }
}
