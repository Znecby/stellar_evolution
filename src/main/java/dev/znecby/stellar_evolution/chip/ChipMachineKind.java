package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.machine.MachinePart;
import java.util.List;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * 芯片线四台单方块工艺机的机种 id 与热压差负载规格。
 *
 * <p>芯片线定位为<strong>超高耗能工业</strong>：四台机器的 1× 基准热流率统一为
 * {@value #BASE_FLOW_RATE} HP/t；<strong>不设超频上限</strong>（与模组统一口径一致：
 * 单件时长 = max(1t, 配方刻数 ÷ 超频倍率)），占用按「热阻 × 网络热流率」全额计费（不封顶），
 * 因此高速超频的代价由热阻体现：
 * <ul>
 *   <li>电弧炉：热阻 {@value #ARC_RESISTANCE}；</li>
 *   <li>切割机 / 蚀刻仪 / 装配机：热阻 {@value #STANDARD_RESISTANCE}。</li>
 * </ul>
 * 每条配方可通过 {@code min_flow_rate} 设最低热流率门槛（默认见 {@link #defaultMinFlowRate()}），
 * 该门槛只限制启动，不限制超频。
 */
public enum ChipMachineKind {
    /** 电弧炉：9 格并行 + 左侧 1×3 电极槽，带温度场与烧结 / 熔融双模式。 */
    ARC_FURNACE("arc_furnace", 16.0D, 2_048.0D, 2_048.0D),
    /** 切割机：9 格并行 + 左右刀具槽，底部储罐按刻供液。 */
    CUTTER("cutter", 8.0D, 2_048.0D, 1_024.0D),
    /** 蚀刻仪：9 格（中心 4 号为掩膜槽）+ 最多 8 并行，底部储罐按刻供液。 */
    ETCHER("etcher", 8.0D, 2_048.0D, 1_024.0D),
    /** 装配机：4×4 配方格、单工位、等压分组、底部储罐（按配方需求）。 */
    ASSEMBLER("assembler", 8.0D, 2_048.0D, 1_024.0D);

    /** 芯片线机器统一的 1× 基准热流率（HP/t）。 */
    public static final double BASE_FLOW_RATE = 2_048.0D;
    /** 电弧炉基础热阻（DP·t/HP）。 */
    public static final double ARC_RESISTANCE = 16.0D;
    /** 切割机 / 蚀刻仪 / 装配机基础热阻。 */
    public static final double STANDARD_RESISTANCE = 8.0D;

    private final String id;
    private final double thermalResistance;
    private final double baseFlowRate;
    private final double defaultMinFlowRate;

    ChipMachineKind(String id, double thermalResistance, double baseFlowRate, double defaultMinFlowRate) {
        this.id = id;
        this.thermalResistance = thermalResistance;
        this.baseFlowRate = baseFlowRate;
        this.defaultMinFlowRate = defaultMinFlowRate;
    }

    public String id() {
        return id;
    }

    /** 基础热阻：占用 DP = 本值 × 网络热流率（不封顶）。 */
    public double thermalResistance() {
        return thermalResistance;
    }

    /** 1× 速度所需的热流率（HP/t）。 */
    public double baseFlowRate() {
        return baseFlowRate;
    }

    /** 配方未写 {@code min_flow_rate} 时的默认最低热流率（HP/t），只限制启动、不限制超频。 */
    public double defaultMinFlowRate() {
        return defaultMinFlowRate;
    }

    /**
     * 工作动画的可动部件（各自隐藏载体方块，只按名字取模型；见 client.ChipMachineRenderer）：
     * <ul>
     *   <li>电弧炉：三根电极独立上下抽动（错相）、炉口电弧上下闪烁、观察窗熔液上下涌动；</li>
     *   <li>切割机：锯盘绕 Z 高速自转、晶圆沿 Z 进给、冷却水滴沿 Y 下滴（均不旋转机身其它部分）；</li>
     *   <li>蚀刻仪：掩膜 / 晶圆台沿 X 往复扫描、窗口蚀刻液上下涌动、两侧等离子柱上下流动；</li>
     *   <li>装配机：贴装头沿 X 在托盘上往返、前部双升降缸沿 Y 升降、元件沿 Z 送进。</li>
     * </ul>
     */
    public List<MachinePart> parts() {
        return switch (this) {
            case ARC_FURNACE -> List.of(
                    MachinePart.slide("arc_furnace_electrode", Direction.Axis.Y, 3.0F, 0.8F),
                    MachinePart.slide("arc_furnace_electrode", Direction.Axis.Y, 3.8F, 1.0F, 2.9F, 0.0F, 0.0F),
                    MachinePart.slide("arc_furnace_electrode", Direction.Axis.Y, 4.6F, 0.8F, 5.8F, 0.0F, 0.0F),
                    MachinePart.slide("arc_furnace_arc", Direction.Axis.Y, 14.0F, 0.35F),
                    MachinePart.slide("arc_furnace_melt", Direction.Axis.Y, 1.8F, 0.8F));
            case CUTTER -> List.of(
                    MachinePart.spin("cutter_saw", Direction.Axis.Z, 22.0F, 8.0F, 8.0F, 6.0F),
                    MachinePart.slide("cutter_workpiece", Direction.Axis.Z, 2.6F, 1.3F),
                    MachinePart.slide("cutter_coolant", Direction.Axis.Y, 4.5F, 0.9F));
            case ETCHER -> List.of(
                    MachinePart.slide("etcher_stage", Direction.Axis.X, 2.2F, 1.5F),
                    MachinePart.slide("etcher_bath", Direction.Axis.Y, 1.8F, 0.3F),
                    MachinePart.slide("etcher_plasma", Direction.Axis.Y, 3.2F, 0.9F));
            case ASSEMBLER -> List.of(
                    MachinePart.slide("assembler_head", Direction.Axis.X, 2.4F, 3.0F),
                    MachinePart.slide("assembler_lift", Direction.Axis.Y, 3.0F, 0.9F),
                    MachinePart.slide("assembler_component", Direction.Axis.Z, 1.9F, 1.4F));
        };
    }

    @Nullable
    public static ChipMachineKind byId(String id) {
        for (ChipMachineKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }
}
