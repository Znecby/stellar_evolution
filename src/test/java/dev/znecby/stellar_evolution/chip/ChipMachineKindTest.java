package dev.znecby.stellar_evolution.chip;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 芯片线机种能耗规格：统一 2,048 HP/t 基准、热阻 16 / 8、不设超频上限（只由热量门槛限制启动）。 */
class ChipMachineKindTest {
    @Test
    @DisplayName("四台机器 1× 基准均为 2,048 HP/t；热阻电弧炉 16 / 其余 8")
    void baseFlowAndResistance() {
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            assertEquals(2_048.0D, kind.baseFlowRate());
        }
        assertEquals(16.0D, ChipMachineKind.ARC_FURNACE.thermalResistance());
        assertEquals(8.0D, ChipMachineKind.CUTTER.thermalResistance());
        assertEquals(8.0D, ChipMachineKind.ETCHER.thermalResistance());
        assertEquals(8.0D, ChipMachineKind.ASSEMBLER.thermalResistance());
    }

    @Test
    @DisplayName("默认最低热流率：电弧炉 2,048 / 其余 1,024（只限制启动，不是超频上限）")
    void defaultMinFlowRate() {
        assertEquals(2_048.0D, ChipMachineKind.ARC_FURNACE.defaultMinFlowRate());
        assertEquals(1_024.0D, ChipMachineKind.CUTTER.defaultMinFlowRate());
        assertEquals(1_024.0D, ChipMachineKind.ETCHER.defaultMinFlowRate());
        assertEquals(1_024.0D, ChipMachineKind.ASSEMBLER.defaultMinFlowRate());
    }
}
