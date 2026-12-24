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
 * 电弧炉界面：3×3 输入格 + 左侧隔开距离的 1×3 电极专属槽 + 玩家背包。
 * <p>电极槽接受任意非空物品、每格仅 1 个；输入格沿用单方块机的 9 格布局。
 */
public class ArcFurnaceMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOTS = ArcFurnaceBlockEntity.INPUT_SLOTS;
    public static final int ELECTRODE_START = ArcFurnaceBlockEntity.ELECTRODE_START;
    public static final int MACHINE_SLOTS = ArcFurnaceBlockEntity.TOTAL_SLOTS;
    public static final int GRID_X = 62;
    public static final int GRID_Y = 17;
    public static final int ELECTRODE_X = 26;
    public static final int ELECTRODE_Y = 17;

    private final Container container;
    private final ContainerData data;

    /** 客户端占位。 */
    public ArcFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(4));
    }

    /** 服务端真实容器与同步数据。 */
    public ArcFurnaceMenu(int containerId, Inventory playerInventory, ArcFurnaceBlockEntity furnace) {
        this(containerId, playerInventory, furnace, furnace.data());
    }

    private ArcFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ChipBlocks.ARC_FURNACE_MENU.get(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        for (int i = 0; i < INPUT_SLOTS; i++) {
            this.addSlot(new Slot(container, i, GRID_X + i % 3 * 18, GRID_Y + i / 3 * 18));
        }
        for (int i = 0; i < ArcFurnaceBlockEntity.ELECTRODE_SLOTS; i++) {
            this.addSlot(new ElectrodeSlot(container, ArcFurnaceBlockEntity.ELECTRODE_START + i,
                    ELECTRODE_X, ELECTRODE_Y + i * 18));
        }
        this.addStandardInventorySlots(playerInventory, 8, 84);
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
        } else if (stack.is(ChipTags.ARC_ELECTRODES)
                && this.moveItemStackTo(stack, ELECTRODE_START, MACHINE_SLOTS, false)) {
            // 电极类物品优先放入 1×3 电极槽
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

    /** 电极槽：任意非空物品均可占位，每槽 1 个。 */
    private static final class ElectrodeSlot extends Slot {
        ElectrodeSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(ChipTags.ARC_ELECTRODES);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
