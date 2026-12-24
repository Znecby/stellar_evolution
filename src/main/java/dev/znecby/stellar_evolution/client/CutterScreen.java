package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.chip.CutterMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 切割机界面：原版发射器底图（3×3 料仓）+ 左右各 1 个刀具槽（额外绘制）。
 */
public class CutterScreen extends AbstractContainerScreen<CutterMenu> {
    private static final Identifier BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    public CutterScreen(CutterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos,
                0, 0, this.imageWidth, this.imageHeight, 256, 256);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE,
                this.leftPos + CutterMenu.TOOL_LEFT_X - 1, this.topPos + CutterMenu.TOOL_Y - 1, 18, 18);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE,
                this.leftPos + CutterMenu.TOOL_RIGHT_X - 1, this.topPos + CutterMenu.TOOL_Y - 1, 18, 18);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot != null
                && (this.hoveredSlot.index == CutterMenu.INPUT_SLOTS
                || this.hoveredSlot.index == CutterMenu.INPUT_SLOTS + 1)
                && !this.hoveredSlot.hasItem()) {
            graphics.setTooltipForNextFrame(this.font,
                    Component.translatable("container.stellar_evolution.cutter.tool_hint"),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
