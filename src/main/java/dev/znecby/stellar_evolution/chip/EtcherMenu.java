package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 蚀刻仪界面：3×3 共 9 格，最中心（索引 4）为掩膜专属槽（每格仅 1 个），其余 8 格为处理槽。
 */
public class EtcherMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOTS = EtcherBlockEntity.TOTAL_SLOTS;
    public static final int MASK_SLOT = EtcherBlockEntity.MASK_SLOT;
    public static final int GRID_X = 62;
    public static final int GRID_Y = 17;

    private final Container container;

    /** 客户端占位。 */
    public EtcherMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MACHINE_SLOTS));
    }

    /** 服务端真实容器。 */
    public EtcherMenu(int containerId, Inventory playerInventory, EtcherBlockEntity etcher) {
        this(containerId, playerInventory, (Container) etcher);
    }

    private EtcherMenu(int containerId, Inventory playerInventory, Container container) {
        super(ChipBlocks.ETCHER_MENU.get(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        this.container = container;
        container.startOpen(playerInventory.player);

        for (int i = 0; i < MACHINE_SLOTS; i++) {
            int x = GRID_X + i % 3 * 18;
            int y = GRID_Y + i / 3 * 18;
            this.addSlot(i == MASK_SLOT ? new MaskSlot(container, i, x, y) : new Slot(container, i, x, y));
        }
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
        } else if (stack.is(ChipTags.ETCH_MASKS)
                && this.moveItemStackTo(stack, MASK_SLOT, MASK_SLOT + 1, false)) {
            // 掩膜类物品优先放入中心掩膜槽
        } else if (!this.moveItemStackTo(stack, 0, MASK_SLOT, false)
                && !this.moveItemStackTo(stack, MASK_SLOT + 1, MACHINE_SLOTS, false)) {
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

    /** 掩膜槽：任意非空物品均可占位，每槽 1 个。 */
    private static final class MaskSlot extends Slot {
        MaskSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(ChipTags.ETCH_MASKS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
