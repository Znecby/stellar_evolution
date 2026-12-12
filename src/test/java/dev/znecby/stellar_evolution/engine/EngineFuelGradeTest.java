package dev.znecby.stellar_evolution.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 燃料等级 → 机器的归属表（纯枚举，不需要 Minecraft 环境）。
 *
 * <p>运行期各机组选料与 JEI 燃料分类都调这几个判定，所以这里锁住的是「JEI 显示 = 实际能烧」。
 * 关键回归：LOW（丙酮 / 杂酚油）只属于早期燃烧引擎，<strong>不能</strong>出现在工业内燃机组。
 */
class EngineFuelGradeTest {

    @Test
    @DisplayName("工业内燃机组只吃 MEDIUM / HIGH（LOW 留给燃烧引擎）")
    void industrialAcceptsOnlyMediumAndHigh() {
        assertEquals(EnumSet.of(EngineFuelGrade.MEDIUM, EngineFuelGrade.HIGH), accepted(EngineFuelGrade::industrial));
        assertFalse(EngineFuelGrade.LOW.industrial());
        assertFalse(EngineFuelGrade.GAS.industrial());
        assertFalse(EngineFuelGrade.AERO.industrial());
        assertFalse(EngineFuelGrade.ROCKET.industrial());
    }

    @Test
    @DisplayName("燃烧引擎吃 LOW / MEDIUM / HIGH")
    void pistonAcceptsLowMediumHigh() {
        assertEquals(EnumSet.of(EngineFuelGrade.LOW, EngineFuelGrade.MEDIUM, EngineFuelGrade.HIGH),
                accepted(EngineFuelGrade::piston));
    }

    @Test
    @DisplayName("联合燃气机组只吃 GAS / AERO")
    void gasTurbineAcceptsGasAndAero() {
        assertEquals(EnumSet.of(EngineFuelGrade.GAS, EngineFuelGrade.AERO), accepted(EngineFuelGrade::gasTurbine));
    }

    @Test
    @DisplayName("火箭引擎只吃 ROCKET")
    void rocketAcceptsOnlyRocket() {
        assertEquals(EnumSet.of(EngineFuelGrade.ROCKET), accepted(EngineFuelGrade::rocket));
    }

    @Test
    @DisplayName("三台新机组的燃料集合互不重叠，且每个等级至少有一台机器能烧")
    void machineGradeSetsAreDisjointAndCoverEveryGrade() {
        Set<EngineFuelGrade> industrial = accepted(EngineFuelGrade::industrial);
        Set<EngineFuelGrade> gasTurbine = accepted(EngineFuelGrade::gasTurbine);
        Set<EngineFuelGrade> rocket = accepted(EngineFuelGrade::rocket);

        for (EngineFuelGrade grade : EngineFuelGrade.values()) {
            int machines = (industrial.contains(grade) ? 1 : 0)
                    + (gasTurbine.contains(grade) ? 1 : 0)
                    + (rocket.contains(grade) ? 1 : 0);
            assertTrue(machines <= 1, grade + " 同时被多台新机组接受：" + machines);
            assertTrue(machines == 1 || grade.piston(), grade + " 没有任何机器能烧");
        }
    }

    private static Set<EngineFuelGrade> accepted(java.util.function.Predicate<EngineFuelGrade> rule) {
        List<EngineFuelGrade> list = new ArrayList<>();
        for (EngineFuelGrade grade : EngineFuelGrade.values()) {
            if (rule.test(grade)) {
                list.add(grade);
            }
        }
        return EnumSet.copyOf(list);
    }
}
