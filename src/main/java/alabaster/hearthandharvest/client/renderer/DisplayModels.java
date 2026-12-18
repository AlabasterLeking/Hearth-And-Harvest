package alabaster.hearthandharvest.client.renderer;

import alabaster.hearthandharvest.common.item.VintageHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public final class DisplayModels {
    public static final String FOLDER = "display";
    private static final Map<Item, BakedModel> ITEM_MODELS = new HashMap<>();
    private static final Map<ResourceLocation, BakedModel> MODELS = new HashMap<>();
    @Nullable
    private static BakedModel missing;

    private DisplayModels() {
    }

    @Nullable
    public static BakedModel get(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ModelManager models = checkReload();
        BakedModel model = ITEM_MODELS.computeIfAbsent(stack.getItem(), item -> {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
            return models.getModel(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), FOLDER + "/" + itemId.getPath())));
        });
        return model == missing ? null : model;
    }

    @Nullable
    public static BakedModel vintageOverlay(ItemStack stack) {
        ResourceLocation model = VintageHelper.overlayModel(stack);
        return model == null ? null : get(model);
    }

    @Nullable
    public static BakedModel get(ResourceLocation modelId) {
        ModelManager models = checkReload();
        BakedModel model = MODELS.computeIfAbsent(modelId, id -> models.getModel(ModelResourceLocation.standalone(id)));
        return model == missing ? null : model;
    }

    private static ModelManager checkReload() {
        ModelManager models = Minecraft.getInstance().getModelManager();
        if (models.getMissingModel() != missing) {
            ITEM_MODELS.clear();
            MODELS.clear();
            missing = models.getMissingModel();
        }
        return models;
    }
}
