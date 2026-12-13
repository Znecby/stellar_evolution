package dev.znecby.stellar_evolution.electric;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * FE ↔ 热压差换算的口径测试（纯数值层，不需要 Minecraft 环境）。
 * <p>
 * 需求 2026-12-13：温差模块 {@code DP = HP × 4}、{@code FE/t = HP × 4}；
 * 电热模块 {@code FE/t ÷ 16 = HP}、{@code HP × 4 = DP}；换算一律向上取整。
 */
class FeConversionTest {
    @Test
    @DisplayName("FE → HP：16 FE/t 换 1 HP/t，不足 16 也按 1 点算")
    void hpFromFeRoundsUp() {
        assertEquals(0L, FeConversion.hpFromFe(0L));
        assertEquals(0L, FeConversion.hpFromFe(-16L));
        assertEquals(1L, FeConversion.hpFromFe(1L));
        assertEquals(1L, FeConversion.hpFromFe(15L));
        assertEquals(1L, FeConversion.hpFromFe(16L));
        assertEquals(2L, FeConversion.hpFromFe(17L));
        assertEquals(256L, FeConversion.hpFromFe(4096L));
        assertEquals(62_500L, FeConversion.hpFromFe(1_000_000L));
    }

    @Test
    @DisplayName("HP → FE：1 HP/t 换 4 FE/t，向上取整")
    void feFromHpRoundsUp() {
        assertEquals(0L, FeConversion.feFromHp(0.0D));
        assertEquals(0L, FeConversion.feFromHp(-3.0D));
        assertEquals(0L, FeConversion.feFromHp(Double.NaN));
        assertEquals(1L, FeConversion.feFromHp(0.1D));
        assertEquals(4L, FeConversion.feFromHp(1.0D));
        assertEquals(5L, FeConversion.feFromHp(1.25D));
        assertEquals(10L, FeConversion.feFromHp(2.5D));
    }

    @Test
    @DisplayName("HP → FE：超出 int 上限时夹到 Integer.MAX_VALUE")
    void feFromHpClampsToIntMax() {
        assertEquals(Integer.MAX_VALUE, FeConversion.feFromHp(1.0E9D));
        assertEquals(Integer.MAX_VALUE, FeConversion.feFromHp(Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("HP → DP：占用固定为 HP × 4")
    void dpFromHpUsesRatioFour() {
        assertEquals(0.0D, FeConversion.dpFromHp(0.0D), 1.0E-9D);
        assertEquals(0.0D, FeConversion.dpFromHp(-8.0D), 1.0E-9D);
        assertEquals(4.0D, FeConversion.dpFromHp(1.0D), 1.0E-9D);
        assertEquals(1026.0D, FeConversion.dpFromHp(256.5D), 1.0E-9D);
    }

    @Test
    @DisplayName("口径闭环：4096 FE/t 的电热模块 → 256 HP/t / 1024 DP → 温差模块回 1024 FE/t")
    void bridgeRoundTripFollowsSpec() {
        long hp = FeConversion.hpFromFe(4096L);
        assertEquals(256L, hp);
        assertEquals(1024.0D, FeConversion.dpFromHp(hp), 1.0E-9D);
        assertEquals(1024L, FeConversion.feFromHp(hp));
        // 17 FE/t 的碎料也要按 2 HP 算（向上取整），对应 8 DP / 8 FE/t
        assertEquals(2L, FeConversion.hpFromFe(17L));
        assertEquals(8.0D, FeConversion.dpFromHp(2L), 1.0E-9D);
        assertEquals(8L, FeConversion.feFromHp(2L));
    }
}
