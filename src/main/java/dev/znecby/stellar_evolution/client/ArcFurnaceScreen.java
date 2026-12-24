package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.chip.ArcFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 电弧炉界面：原版发射器底图（3×3 料仓）+ 左侧 1×3 电极槽（额外绘制）+ 右侧温度条。
 */
public class ArcFurnaceScreen extends AbstractContainerScreen<ArcFurnaceMenu> {
    private static final Identifier BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final int BAR_X = 118;
    private static final int BAR_Y = 22;
    private static final int BAR_W = 46;
    private static final int BAR_H = 8;
    private static final int TEXT_CENTER_X = 141;
    private static final int TEXT_Y = 34;

    public ArcFurnaceScreen(ArcFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos,
                0, 0, this.imageWidth, this.imageHeight, 256, 256);
        for (int i = 0; i < 3; i++) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE,
                    this.leftPos + ArcFurnaceMenu.ELECTRODE_X - 1,
                    this.topPos + ArcFurnaceMenu.ELECTRODE_Y + i * 18 - 1, 18, 18);
        }
        drawTemperatureBar(graphics);
    }

    private void drawTemperatureBar(GuiGraphicsExtractor graphics) {
        int temp = this.menu.data().get(0);
        int max = this.menu.data().get(1);
        int x = this.leftPos + BAR_X;
        int y = this.topPos + BAR_Y;
        graphics.fill(x, y, x + BAR_W, y + BAR_H, 0xFF373737);
        if (temp > 0 && max > 0) {
            int width = (int) Math.round(BAR_W * Math.min(1.0D, temp / (double) max));
            if (width > 0) {
                graphics.fill(x, y, x + width, y + BAR_H, 0xFFFF6A00);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        int temp = this.menu.data().get(0);
        int max = this.menu.data().get(1);
        Component text = max > 0
                ? Component.translatable("container.stellar_evolution.arc_furnace.temp", temp, max)
                : Component.translatable("container.stellar_evolution.arc_furnace.temp_off");
        graphics.centeredText(this.font, text,
                this.leftPos + TEXT_CENTER_X, this.topPos + TEXT_Y, 0xFF404040);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot != null
                && this.hoveredSlot.index >= ArcFurnaceMenu.INPUT_SLOTS
                && this.hoveredSlot.index < ArcFurnaceMenu.MACHINE_SLOTS
                && !this.hoveredSlot.hasItem()) {
            graphics.setTooltipForNextFrame(this.font,
                    Component.translatable("container.stellar_evolution.arc_furnace.electrode_hint"),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
