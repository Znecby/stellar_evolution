package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.chip.EtcherMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 蚀刻仪界面：原版发射器底图 3×3；中心格是掩膜专属槽，额外描边突出。
 */
public class EtcherScreen extends AbstractContainerScreen<EtcherMenu> {
    private static final Identifier BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");

    public EtcherScreen(EtcherMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos,
                0, 0, this.imageWidth, this.imageHeight, 256, 256);
        int maskX = EtcherMenu.GRID_X + (EtcherMenu.MASK_SLOT % 3) * 18;
        int maskY = EtcherMenu.GRID_Y + (EtcherMenu.MASK_SLOT / 3) * 18;
        int x0 = this.leftPos + maskX - 1;
        int y0 = this.topPos + maskY - 1;
        int x1 = this.leftPos + maskX + 17;
        int y1 = this.topPos + maskY + 17;
        int color = 0xFFD8A040;
        graphics.fill(x0, y0, x1, y0 + 1, color);
        graphics.fill(x0, y1 - 1, x1, y1, color);
        graphics.fill(x0, y0, x0 + 1, y1, color);
        graphics.fill(x1 - 1, y0, x1, y1, color);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot != null
                && this.hoveredSlot.index == EtcherMenu.MASK_SLOT
                && !this.hoveredSlot.hasItem()) {
            graphics.setTooltipForNextFrame(this.font,
                    Component.translatable("container.stellar_evolution.etcher.mask_hint"),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
