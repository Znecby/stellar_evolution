package dev.znecby.stellar_evolution.chip;

import org.jetbrains.annotations.Nullable;

/**
 * 芯片线四台单方块工艺机的机种 id。
 * <p>既用作方块注册名，也用作 {@code recipe_data/process} 配方 JSON 的 {@code machine} 字段。
 */
public enum ChipMachineKind {
    /** 电弧炉：9 格并行 + 左侧 1×3 电极槽，带温度场与烧结 / 熔融双模式。 */
    ARC_FURNACE("arc_furnace"),
    /** 切割机：9 格并行 + 左右刀具槽，底部储罐按刻供液。 */
    CUTTER("cutter"),
    /** 蚀刻仪：9 格（中心 4 号为掩膜槽）+ 最多 8 并行，底部储罐按刻供液。 */
    ETCHER("etcher"),
    /** 装配机：4×4 配方格、单工位、等压分组、底部储罐（按配方需求）。 */
    ASSEMBLER("assembler");

    private final String id;

    ChipMachineKind(String id) {
        this.id = id;
    }

    public String id() {
        return id;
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
