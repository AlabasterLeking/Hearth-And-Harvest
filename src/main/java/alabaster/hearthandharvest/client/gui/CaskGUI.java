package alabaster.hearthandharvest.client.gui;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.entity.container.CaskMenu;
import alabaster.hearthandharvest.common.utilities.HHTextUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.awt.*;

public class CaskGUI extends HHRecipeBookScreen<CaskMenu> {
    private static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "textures/gui/cask_gui.png");

    public static final Rectangle DIM_LIGHT = new Rectangle(72, 13, 13, 16);
    public static final Rectangle MEDIUM_LIGHT = new Rectangle(72, 13, 13, 16);
    public static final Rectangle BRIGHT_LIGHT = new Rectangle(72, 13, 13, 16);

    private static final Rectangle LEFT_BUBBLE = new Rectangle(10, 55, 9, 24);
    private static final Rectangle RIGHT_BUBBLE = new Rectangle(58, 54, 9, 24);
    private static final int LEFT_BUBBLE_U = 176;
    private static final int RIGHT_BUBBLE_U = 186;
    private static final int BUBBLE_V_BOTTOM = 111;

    private static final Rectangle TIMER_ICON = new Rectangle(94, 16, 8, 11);

    private static final int SEAL_BUTTON_X = 66;
    private static final int SEAL_BUTTON_Y = 56;
    private static final int SEAL_BUTTON_WIDTH = 44;
    private static final int SEAL_BUTTON_HEIGHT = 16;

    private static final int LOCKED_AREA_SIZE = 36;
    private static final int LOCKED_SLOT_COLOR = 0x80C6C6C6;
    private static final int INPUT_AREA_X = 20;
    private static final int INPUT_AREA_Y = 25;
    private static final int OUTPUT_AREA_X = 118;
    private static final int OUTPUT_AREA_Y = 25;

    private Button sealButton;

    public CaskGUI(CaskMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, new HHRecipeBookComponent("cask", "container.recipe_book.ageable"), 78, 33);
    }

    @Override
    protected void initWidgets() {
        this.titleLabelX = 8;
        this.sealButton = this.addRenderableWidget(Button.builder(sealButtonLabel(), button -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, CaskMenu.SEAL_BUTTON_ID);
                    }
                })
                .bounds(this.leftPos + SEAL_BUTTON_X, this.topPos + SEAL_BUTTON_Y, SEAL_BUTTON_WIDTH, SEAL_BUTTON_HEIGHT)
                .build());
        updateSealButton();
    }

    @Override
    protected void onScreenMoved() {
        updateSealButton();
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTicks, int mouseX, int mouseY) {
        // Render UI background
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        if (this.minecraft == null)
            return;

        gui.blit(BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        // Render bubbles
        if (menu.getProgression() != 0) {
            int bubScale = (int) ((((this.menu.getProgression() / 80)) * LEFT_BUBBLE.height) % (LEFT_BUBBLE.height + 1));
            gui.blit(BACKGROUND_TEXTURE, this.leftPos + LEFT_BUBBLE.x, this.topPos + LEFT_BUBBLE.y - bubScale, LEFT_BUBBLE_U, BUBBLE_V_BOTTOM - bubScale, LEFT_BUBBLE.width, bubScale + 1);
            gui.blit(BACKGROUND_TEXTURE, this.leftPos + RIGHT_BUBBLE.x, this.topPos + RIGHT_BUBBLE.y - bubScale, RIGHT_BUBBLE_U, BUBBLE_V_BOTTOM - bubScale, RIGHT_BUBBLE.width, bubScale + 1);
        }

        // Render light indicator
        int light = this.menu.blockEntity.getCurrentLightLevel();
        String lightCategory = light <= 5 ? "dim" : light <= 10 ? "medium" : "bright";
        switch (lightCategory) {
            case "dim" -> gui.blit(BACKGROUND_TEXTURE, this.leftPos + DIM_LIGHT.x, this.topPos + DIM_LIGHT.y, 176, 64, DIM_LIGHT.width, DIM_LIGHT.height);
            case "medium" -> gui.blit(BACKGROUND_TEXTURE, this.leftPos + MEDIUM_LIGHT.x, this.topPos + MEDIUM_LIGHT.y, 176, 48, MEDIUM_LIGHT.width, MEDIUM_LIGHT.height);
            case "bright" -> gui.blit(BACKGROUND_TEXTURE, this.leftPos + BRIGHT_LIGHT.x, this.topPos + BRIGHT_LIGHT.y, 176, 32, BRIGHT_LIGHT.width, BRIGHT_LIGHT.height);
        }
    }

    private void renderLockedSlots(GuiGraphics gui) {
        if (!this.menu.blockEntity.isSealed()) return;
        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) return;

        gui.pose().pushPose();
        gui.pose().translate(0.0F, 0.0F, 300.0F);

        int inputX = this.leftPos + INPUT_AREA_X;
        int inputY = this.topPos + INPUT_AREA_Y;
        gui.fill(inputX, inputY, inputX + LOCKED_AREA_SIZE, inputY + LOCKED_AREA_SIZE, LOCKED_SLOT_COLOR);

        int outputX = this.leftPos + OUTPUT_AREA_X;
        int outputY = this.topPos + OUTPUT_AREA_Y;
        gui.fill(outputX, outputY, outputX + LOCKED_AREA_SIZE, outputY + LOCKED_AREA_SIZE, LOCKED_SLOT_COLOR);

        gui.pose().popPose();
    }

    private void renderProgressTooltip(GuiGraphics gui, int mouseX, int mouseY) {
        if (!this.isHovering(TIMER_ICON.x, TIMER_ICON.y, TIMER_ICON.width, TIMER_ICON.height, mouseX, mouseY)) return;

        int remaining = this.menu.getRemainingSeconds();
        Component text = remaining <= 0
                ? Component.translatable("container.hearthandharvest.cask.idle")
                : Component.translatable("container.hearthandharvest.cask.remaining", HHTextUtils.formatDuration(remaining));
        gui.renderTooltip(this.font, text, mouseX, mouseY);
    }

    private void renderLightTooltip(GuiGraphics gui, int mouseX, int mouseY) {
        if (this.isHovering(DIM_LIGHT.x, DIM_LIGHT.y, DIM_LIGHT.width, DIM_LIGHT.height, mouseX, mouseY)) {
            int light = this.menu.blockEntity.getCurrentLightLevel();
            String lightCategory = light <= 5 ? "dim" : light <= 10 ? "medium" : "bright";
            String key = switch (lightCategory) {
                case "dim" -> "container.cask.dim";
                case "medium" -> "container.cask.medium";
                case "bright" -> "container.cask.bright";
                default -> "container.cask.default";
            };
            gui.renderTooltip(font, HHTextUtils.getTranslation(key), mouseX, mouseY);
        }
    }

    private Component sealButtonLabel() {
        return Component.translatable(this.menu.blockEntity.isSealed()
                ? "container.hearthandharvest.cask.unseal"
                : "container.hearthandharvest.cask.seal");
    }

    private void updateSealButton() {
        if (this.sealButton == null) return;
        this.sealButton.setPosition(this.leftPos + SEAL_BUTTON_X, this.topPos + SEAL_BUTTON_Y);
        this.sealButton.setMessage(sealButtonLabel());
        this.sealButton.setTooltip(Tooltip.create(Component.translatable(this.menu.blockEntity.isSealed()
                ? "container.hearthandharvest.cask.sealed.tooltip"
                : "container.hearthandharvest.cask.seal.tooltip")));
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTicks) {
        updateSealButton();
        super.render(gui, mouseX, mouseY, partialTicks);
    }

    @Override
    protected void renderExtras(GuiGraphics gui, int mouseX, int mouseY) {
        this.renderLockedSlots(gui);
        this.renderLightTooltip(gui, mouseX, mouseY);
        this.renderProgressTooltip(gui, mouseX, mouseY);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return (!this.widthTooNarrow && super.isHovering(x, y, width, height, mouseX, mouseY));
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        super.renderLabels(gui, mouseX, mouseY);
        gui.drawString(this.font, this.playerInventoryTitle, 8, (this.imageHeight - 96 + 2), 4210752, false);

    }
}
