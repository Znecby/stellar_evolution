package dev.znecby.stellar_evolution.engine;

/**
 * 燃料等级：决定哪种机器能烧它。
 *
 * <ul>
 *   <li>{@link #LOW}：只有早期<strong>燃烧引擎</strong>（丙酮 / 杂酚油）；</li>
 *   <li>{@link #MEDIUM} / {@link #HIGH}：燃烧引擎 + <strong>工业内燃机组</strong>；</li>
 *   <li>{@link #GAS} / {@link #AERO}：<strong>联合燃气机组</strong>（气体燃料 / 航空煤油）；</li>
 *   <li>{@link #ROCKET}：<strong>航空航天火箭引擎</strong>（煤油氧 / 甲烷氧 / 自燃，燃料自带氧化剂）。</li>
 * </ul>
 *
 * <p>「哪台机器能烧哪些等级」的<strong>唯一事实源</strong>是本枚举的四个判定方法：
 * 运行期（各机器选料）与 JEI 燃料分类都调它们，避免出现「JEI 显示可用、实际不烧」。
 * <p>丁醇 / 甲醇 / 萘已退出燃料表，只作化工中间体；燃气轮机也不再接受 MEDIUM。
 */
public enum EngineFuelGrade {
    LOW,
    MEDIUM,
    HIGH,
    AERO,
    GAS,
    ROCKET;

    /** 燃烧引擎（往复式内燃）能烧：LOW / MEDIUM / HIGH。 */
    public boolean piston() {
        return this == LOW || this == MEDIUM || this == HIGH;
    }

    /** 工业内燃机组能烧：MEDIUM / HIGH（LOW 留给早期燃烧引擎）。 */
    public boolean industrial() {
        return this == MEDIUM || this == HIGH;
    }

    /** 联合燃气机组能烧：GAS / AERO。 */
    public boolean gasTurbine() {
        return this == GAS || this == AERO;
    }

    /** 航空航天火箭引擎能烧：ROCKET。 */
    public boolean rocket() {
        return this == ROCKET;
    }
}
