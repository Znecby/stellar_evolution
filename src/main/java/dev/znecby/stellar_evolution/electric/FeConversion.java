package dev.znecby.stellar_evolution.electric;

/**
 * FE ↔ 热压差的换算口径（纯数值，不依赖 Minecraft，便于单测）。
 *
 * <p>需求口径（2026-12-13）：
 * <ul>
 *   <li><strong>温差模块</strong>：网络占用 {@code DP = HP × 4}，输出 {@code FE/t = HP × 4}；</li>
 *   <li><strong>电热模块</strong>：接受的 {@code FE/t ÷ 16 = HP}，该 {@code HP × 4 = 网络 DP}；</li>
 *   <li>两边换算<strong>一律向上取整</strong>（不足 1 点也按 1 点算）。</li>
 * </ul>
 *
 * <p>因此 1 HP 的热流在账本上固定占 4 DP，和材料加工机械的基础热阻同档。
 */
public final class FeConversion {
    /** 1 HP 对应的网络占用（DP）：与材料机同口径的热阻 4。 */
    public static final double DP_PER_HP = 4.0D;
    /** FE → HP：每 {@value} FE/t 换 1 HP/t。 */
    public static final long FE_PER_HP = 16L;
    /** HP → FE：每 1 HP/t 换 {@value} FE/t。 */
    public static final long FE_OUT_PER_HP = 4L;

    /** FE/t → HP/t：向上取整；非正数返回 0。 */
    public static long hpFromFe(long fe) {
        if (fe <= 0L) {
            return 0L;
        }
        // 先除后补，避免 fe + 15 溢出
        return fe / FE_PER_HP + (fe % FE_PER_HP == 0L ? 0L : 1L);
    }

    /** HP/t → FE/t：向上取整，并夹到 int 上限（能量句柄用 int 记账）。 */
    public static long feFromHp(double hp) {
        if (!(hp > 0.0D)) {
            return 0L;   // 0 / 负数 / NaN
        }
        double raw = hp * FE_OUT_PER_HP;
        if (raw >= (double) Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (long) Math.ceil(raw);
    }

    /** HP/t → 网络占用（DP）：{@code HP × 4}；非正数返回 0。 */
    public static double dpFromHp(double hp) {
        return hp > 0.0D ? hp * DP_PER_HP : 0.0D;
    }

    private FeConversion() {}
}
