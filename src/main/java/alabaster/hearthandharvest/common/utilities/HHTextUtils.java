package alabaster.hearthandharvest.common.utilities;

import alabaster.hearthandharvest.HearthAndHarvest;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class HHTextUtils
{
    public static MutableComponent getTranslation(String key, Object... args) {
        return Component.translatable(HearthAndHarvest.MODID + "." + key, args);
    }

    public static MutableComponent formatDuration(int seconds) {
        if (seconds >= 3600) {
            return Component.translatable("container.hearthandharvest.cask.hours", seconds / 3600, (seconds % 3600) / 60);
        }
        if (seconds >= 60) {
            return Component.translatable("container.hearthandharvest.cask.minutes", seconds / 60);
        }
        return Component.translatable("container.hearthandharvest.cask.seconds", seconds);
    }
}