package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 装配机界面：4×4 共 16 格无序配方格 + 玩家背包；附带 1 条等压同步数据。
 */
public class AssemblerMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOTS = AssemblerBlockEntity.SLOTS;
    public static final int GRID_X = 52;
    public static final int GRID_Y = 17;
    /** 自定义底图尺寸（4 行配方格 + 玩家背包整体下移）。 */
    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 184;
    public static final int INVENTORY_Y = 101;

    private final Container container;
    private final ContainerData data;

    /** 客户端占位。 */
    public AssemblerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(1));
    }

    /** 服务端真实容器与同步数据。 */
    public AssemblerMenu(int containerId, Inventory playerInventory, AssemblerBlockEntity assembler) {
        this(containerId, playerInventory, assembler, assembler.data());
    }

    private AssemblerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ChipBlocks.ASSEMBLER_MENU.get(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        for (int i = 0; i < MACHINE_SLOTS; i++) {
            this.addSlot(new Slot(container, i, GRID_X + i % 4 * 18, GRID_Y + i / 4 * 18));
        }
        this.addStandardInventorySlots(playerInventory, 8, INVENTORY_Y);
        this.addDataSlots(data);
    }

    public ContainerData data() {
        return data;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index < MACHINE_SLOTS) {
            if (!this.moveItemStackTo(stack, MACHINE_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
