package dev.znecby.stellar_evolution.chip;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 切割机四档纯净度冷却水：流体映射、产出数量与概率（纯逻辑）。 */
class CutterPurityTest {
    @Test
    @DisplayName("四档流体 id 映射：超纯 / 去离子 / 蒸馏 / 原版水，其它流体返回 null")
    void fluidMapping() {
        assertEquals(CutterPurity.ULTRAPURE, CutterPurity.byFluidId("stellar_evolution:ultrapure_water"));
        assertEquals(CutterPurity.DEIONIZED, CutterPurity.byFluidId("stellar_evolution:deionized_water"));
        assertEquals(CutterPurity.DISTILLED, CutterPurity.byFluidId("stellar_evolution:distilled_water"));
        assertEquals(CutterPurity.RAW, CutterPurity.byFluidId("minecraft:water"));
        assertNull(CutterPurity.byFluidId("minecraft:lava"));
        assertNull(CutterPurity.byFluidId(""));
    }

    @Test
    @DisplayName("产量：超纯水取最高产量，其余档取标准数量")
    void outputCount() {
        assertEquals(16, CutterPurity.ULTRAPURE.outputCount(12, 16));
        assertEquals(12, CutterPurity.DEIONIZED.outputCount(12, 16));
        assertEquals(12, CutterPurity.DISTILLED.outputCount(12, 16));
        assertEquals(12, CutterPurity.RAW.outputCount(12, 16));
    }

    @Test
    @DisplayName("概率：超纯 / 去离子必出，蒸馏 50%，原版水 10%")
    void chanceRolls() {
        assertEquals(1.0D, CutterPurity.ULTRAPURE.chance());
        assertEquals(1.0D, CutterPurity.DEIONIZED.chance());
        assertEquals(0.5D, CutterPurity.DISTILLED.chance());
        assertEquals(0.10D, CutterPurity.RAW.chance());
        assertTrue(CutterPurity.DISTILLED.succeeds(0.49D));
        assertFalse(CutterPurity.DISTILLED.succeeds(0.5D));
        assertTrue(CutterPurity.RAW.succeeds(0.09D));
        assertFalse(CutterPurity.RAW.succeeds(0.10D));
        assertTrue(CutterPurity.ULTRAPURE.succeeds(0.99D));
    }
}
