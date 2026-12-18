package alabaster.hearthandharvest.client.gui;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.Nonnull;
import java.util.Iterator;
import java.util.List;

public class HHRecipeBookComponent extends RecipeBookComponent {
    private final WidgetSprites filterSprites;
    private final String filterName;

    public HHRecipeBookComponent(String name, String filterName) {
        this.filterSprites = new WidgetSprites(
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "recipe_book/" + name + "_enabled"),
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "recipe_book/" + name + "_disabled"),
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "recipe_book/" + name + "_enabled_highlighted"),
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "recipe_book/" + name + "_disabled_highlighted"));
        this.filterName = filterName;
    }

    @Override
    protected void initFilterButtonTextures() {
        this.filterButton.initTextureValues(filterSprites);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.filterButton == null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        boolean stateBefore = this.filterButton.isStateTriggered();
        boolean clickedFilter = this.filterButton.visible && this.filterButton.isMouseOver(mouseX, mouseY);
        boolean handled = super.mouseClicked(mouseX, mouseY, button);

        if (clickedFilter && this.filterButton != null && this.filterButton.isStateTriggered() == stateBefore) {
            this.filterButton.setStateTriggered(!stateBefore);
        }
        return handled;
    }

    @Override
    @Nonnull
    protected Component getRecipeFilterName() {
        return HHTextUtils.getTranslation(filterName);
    }

    @Override
    public void setupGhostRecipe(RecipeHolder<?> recipe, List<Slot> slots) {
        ItemStack resultStack = recipe.value().getResultItem(this.minecraft.level.registryAccess());
        this.ghostRecipe.setRecipe(recipe);

        Slot resultSlot = slots.get(this.menu.getResultSlotIndex());
        if (resultSlot.getItem().isEmpty()) {
            this.ghostRecipe.addIngredient(Ingredient.of(resultStack), resultSlot.x, resultSlot.y);
        }

        this.placeRecipe(this.menu.getGridWidth(), this.menu.getGridHeight(), this.menu.getResultSlotIndex(), recipe, ghostIngredients(recipe), 0);
    }

    protected Iterator<Ingredient> ghostIngredients(RecipeHolder<?> recipe) {
        return recipe.value().getIngredients().iterator();
    }
}