package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.chip.AssemblerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 装配机界面：自定义原版风格底图（4×4 配方格 + 玩家背包），右上角显示当前等压。
 */
public class AssemblerScreen extends AbstractContainerScreen<AssemblerMenu> {
    private static final Identifier BACKGROUND =
            Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, "textures/gui/assembler.png");

    public AssemblerScreen(AssemblerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, AssemblerMenu.GUI_WIDTH, AssemblerMenu.GUI_HEIGHT);
        this.inventoryLabelY = AssemblerMenu.INVENTORY_Y - 12;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        // 底图是自绘 176×184（不是原版 256×256 画布），纹理尺寸必须传实际尺寸，否则 UV 采样会被拉伸/裁切。
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos,
                0, 0, this.imageWidth, this.imageHeight,
                AssemblerMenu.GUI_WIDTH, AssemblerMenu.GUI_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        int pressure = this.menu.data().get(0);
        Component text = Component.translatable("container.stellar_evolution.assembler.pressure", pressure);
        graphics.text(this.font, text,
                this.leftPos + this.imageWidth - 8 - this.font.width(text),
                this.topPos + 6, 0xFF404040);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
