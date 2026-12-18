package alabaster.hearthandharvest.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;

import java.util.function.BooleanSupplier;

public abstract class HHRecipeBookScreen<M extends RecipeBookMenu<?, ?>> extends AbstractContainerScreen<M> implements RecipeUpdateListener {
    private static final WidgetSprites RECIPE_BUTTON = new WidgetSprites(
            ResourceLocation.withDefaultNamespace("recipe_book/button"),
            ResourceLocation.withDefaultNamespace("recipe_book/button_highlighted"));

    protected final RecipeBookComponent recipeBookComponent;
    protected boolean widthTooNarrow;
    private final int recipeButtonX;
    private final int recipeButtonY;

    protected HHRecipeBookScreen(M menu, Inventory inventory, Component title, RecipeBookComponent recipeBookComponent, int recipeButtonX, int recipeButtonY) {
        super(menu, inventory, title);
        this.recipeBookComponent = recipeBookComponent;
        this.recipeButtonX = recipeButtonX;
        this.recipeButtonY = recipeButtonY;
    }

    @Override
    protected void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.menu);
        this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
        this.addRenderableWidget(new RecipeBookToggle(this.leftPos + recipeButtonX, this.topPos + recipeButtonY, this.recipeBookComponent::isVisible, button -> {
            this.recipeBookComponent.toggleVisibility();
            this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
            button.setPosition(this.leftPos + recipeButtonX, this.topPos + recipeButtonY);
            onScreenMoved();
        }));
        initWidgets();
        this.addWidget(this.recipeBookComponent);
        this.setInitialFocus(this.recipeBookComponent);
    }

    protected void initWidgets() {
    }

    protected void onScreenMoved() {
    }

    protected void renderExtras(GuiGraphics gui, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
            this.renderBackground(gui, mouseX, mouseY, partialTick);
            this.recipeBookComponent.render(gui, mouseX, mouseY, partialTick);
        } else {
            super.render(gui, mouseX, mouseY, partialTick);
            this.recipeBookComponent.render(gui, mouseX, mouseY, partialTick);
            this.recipeBookComponent.renderGhostRecipe(gui, this.leftPos, this.topPos, false, partialTick);
        }
        renderExtras(gui, mouseX, mouseY);
        this.renderTooltip(gui, mouseX, mouseY);
        this.recipeBookComponent.renderTooltip(gui, this.leftPos, this.topPos, mouseX, mouseY);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.recipeBookComponent.tick();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int buttonId) {
        if (this.recipeBookComponent.mouseClicked(mouseX, mouseY, buttonId)) {
            this.setFocused(this.recipeBookComponent);
            return true;
        }
        return this.widthTooNarrow && this.recipeBookComponent.isVisible() || super.mouseClicked(mouseX, mouseY, buttonId);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int x, int y, int buttonIdx) {
        boolean outside = mouseX < (double) x || mouseY < (double) y || mouseX >= (double) (x + this.imageWidth) || mouseY >= (double) (y + this.imageHeight);
        return outside && this.recipeBookComponent.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, buttonIdx);
    }

    @Override
    protected void slotClicked(Slot slot, int mouseX, int mouseY, ClickType clickType) {
        super.slotClicked(slot, mouseX, mouseY, clickType);
        this.recipeBookComponent.slotClicked(slot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookComponent.recipesUpdated();
    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }

    private static class RecipeBookToggle extends ImageButton {
        private static final ResourceLocation CLOSED = ResourceLocation.withDefaultNamespace("recipe_book/button");
        private static final ResourceLocation OPEN = ResourceLocation.withDefaultNamespace("recipe_book/button_highlighted");

        private final BooleanSupplier bookOpen;

        RecipeBookToggle(int x, int y, BooleanSupplier bookOpen, OnPress onPress) {
            super(x, y, 20, 18, RECIPE_BUTTON, onPress);
            this.bookOpen = bookOpen;
        }

        @Override
        public void renderWidget(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
            gui.blitSprite(this.bookOpen.getAsBoolean() ? OPEN : CLOSED, this.getX(), this.getY(), this.width, this.height);
        }
    }
}
