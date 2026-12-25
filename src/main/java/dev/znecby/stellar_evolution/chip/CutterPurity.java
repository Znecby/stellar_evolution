package dev.znecby.stellar_evolution.chip;

import org.jetbrains.annotations.Nullable;

/**
 * 切割机冷却水的四档纯净度（纯数值，可直接单测）。
 *
 * <ul>
 *   <li>超纯水：必出，产量取配方的 {@code max_count}（最多）；</li>
 *   <li>去离子水：必出，产量取 {@code output.count}（标准）；</li>
 *   <li>蒸馏水：50% 概率，标准产量；</li>
 *   <li>普通水（原版 {@code minecraft:water}）：10% 概率，标准产量。</li>
 * </ul>
 */
public enum CutterPurity {
    ULTRAPURE("stellar_evolution:ultrapure_water", 1.0D, true),
    DEIONIZED("stellar_evolution:deionized_water", 1.0D, false),
    DISTILLED("stellar_evolution:distilled_water", 0.5D, false),
    RAW("minecraft:water", 0.10D, false);

    private final String fluidId;
    private final double chance;
    private final boolean maximumYield;

    CutterPurity(String fluidId, double chance, boolean maximumYield) {
        this.fluidId = fluidId;
        this.chance = chance;
        this.maximumYield = maximumYield;
    }

    /** 对应流体的注册名（如 {@code stellar_evolution:ultrapure_water}）。 */
    public String fluidId() {
        return fluidId;
    }

    /** 产出成功概率（0..1）。 */
    public double chance() {
        return chance;
    }

    /** 是否走配方的最高产量（超纯水档）。 */
    public boolean maximumYield() {
        return maximumYield;
    }

    /** 该档位下实际产出的件数。 */
    public int outputCount(int standardCount, int maxCount) {
        return maximumYield ? maxCount : standardCount;
    }

    /** 按一次 0..1 的随机数判定是否产出。 */
    public boolean succeeds(double random01) {
        return random01 < chance;
    }

    /** 按流体注册名反查档位；不是四档冷却水之一时返回 {@code null}。 */
    @Nullable
    public static CutterPurity byFluidId(String fluidId) {
        for (CutterPurity purity : values()) {
            if (purity.fluidId.equals(fluidId)) {
                return purity;
            }
        }
        return null;
    }
}
