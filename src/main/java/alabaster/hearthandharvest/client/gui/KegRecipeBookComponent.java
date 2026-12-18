package alabaster.hearthandharvest.client.gui;

import alabaster.hearthandharvest.common.crafting.KegRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Iterator;

public class KegRecipeBookComponent extends HHRecipeBookComponent {

    public KegRecipeBookComponent() {
        super("keg", "container.recipe_book.fermentable");
    }

    @Override
    protected Iterator<Ingredient> ghostIngredients(RecipeHolder<?> recipe) {
        if (recipe.value() instanceof KegRecipe kegRecipe)
            return kegRecipe.getSlotIngredients().stream().map(KegRecipe.SlotIngredient::ingredient).iterator();
        return super.ghostIngredients(recipe);
    }
}
