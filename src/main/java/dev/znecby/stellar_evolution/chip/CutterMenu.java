package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 切割机界面：3×3 输入格 + 左右各 1 个隔开距离的刀具专属槽 + 玩家背包。
 * <p>两侧刀具槽都接受任意非空物品、每格仅 1 个；必须两侧都有物品才工作。
 */
public class CutterMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOTS = CutterBlockEntity.INPUT_SLOTS;
    public static final int MACHINE_SLOTS = CutterBlockEntity.TOTAL_SLOTS;
    public static final int GRID_X = 62;
    public static final int GRID_Y = 17;
    public static final int TOOL_LEFT_X = 26;
    public static final int TOOL_RIGHT_X = 134;
    public static final int TOOL_Y = 35;

    private final Container container;

    /** 客户端占位。 */
    public CutterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MACHINE_SLOTS));
    }

    /** 服务端真实容器。 */
    public CutterMenu(int containerId, Inventory playerInventory, CutterBlockEntity cutter) {
        this(containerId, playerInventory, (Container) cutter);
    }

    private CutterMenu(int containerId, Inventory playerInventory, Container container) {
        super(ChipBlocks.CUTTER_MENU.get(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        this.container = container;
        container.startOpen(playerInventory.player);

        for (int i = 0; i < INPUT_SLOTS; i++) {
            this.addSlot(new Slot(container, i, GRID_X + i % 3 * 18, GRID_Y + i / 3 * 18));
        }
        this.addSlot(new ToolSlot(container, CutterBlockEntity.TOOL_LEFT_SLOT, TOOL_LEFT_X, TOOL_Y));
        this.addSlot(new ToolSlot(container, CutterBlockEntity.TOOL_RIGHT_SLOT, TOOL_RIGHT_X, TOOL_Y));
        this.addStandardInventorySlots(playerInventory, 8, 84);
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
        } else if (stack.is(ChipTags.CUTTING_TOOLS)
                && this.moveItemStackTo(stack, INPUT_SLOTS, MACHINE_SLOTS, false)) {
            // 刀具类物品优先放入左右刀具槽
        } else if (!this.moveItemStackTo(stack, 0, INPUT_SLOTS, false)) {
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

    /** 刀具槽：任意非空物品均可占位，每槽 1 个。 */
    private static final class ToolSlot extends Slot {
        ToolSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(ChipTags.CUTTING_TOOLS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
