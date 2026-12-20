package dev.znecby.stellar_evolution.machine;

import dev.znecby.stellar_evolution.recipe.data.MachineRecipeData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * 材料加工机械的配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>口径（2026-11-16 校正）：机器读取内部 9 格料仓，产物输出到正上方容器：
 * <ul>
 *   <li><strong>粉碎</strong>（破碎机）：金属矿 → 对应<strong>粗矿 ×3</strong>；粗矿 → 对应<strong>粉 ×2</strong>；
 *       无粗矿的矿（下界金矿 / 远古残骸 / 非金属）直接出<strong>粉（或煤 / 红石）×2</strong>；
 *       <strong>精砂 ×2 → 粉 ×1</strong>（选冶线取粉口）；石头一族走<strong>链式</strong>：石头 → 圆石 → 沙砾 → 沙。
 *       另接标签规则：<strong>任意原木 → 木质纤维 ×4</strong>、<strong>植物类 → 生物质</strong>（单件产量见
 *       {@code BiomassSources}）、小麦块固定 24；</li>
 *   <li><strong>压模</strong>（压模机）：必须装对应<strong>模具</strong>；板模具 → 锭出<strong>板 ×1</strong>，
 *       杆模具 → 锭 ×2 出<strong>杆 ×2</strong>，齿轮模具 → 锭 ×2 出<strong>齿轮 ×1</strong>；</li>
 *   <li><strong>轧线</strong>（线材轧机）：锭 → 对应<strong>线 ×8</strong>。</li>
 * </ul>
 *
 * <p>JSON 在 {@code data/stellar_evolution/recipe_data/machine/*.json}；行按 {@code priority} 顺序扫，先命中先算。
 * 钢炉没有内置表（执行原版熔炼配方），因此没有对应 JSON。
 */
public final class MachineRecipes {

    /** 一条命中结果：产物 + 输入数量 + 造石机所需相邻流体源（其它机器为空表）。 */
    public record Entry(ItemStack output, int inputCount, List<Fluid> requiredFluids) {
        public Entry {
            requiredFluids = List.copyOf(requiredFluids);
        }

        public Entry(ItemStack output, int inputCount) {
            this(output, inputCount, List.of());
        }
    }

    /**
     * 按「机种 + 输入物品 + 当前模具」查一条配方；查不到返回 {@code null}。
     * <p>压模机必须装对应模具（板 / 杆 / 齿轮），其它机种忽略模具。
     */
    @Nullable
    public static Entry find(MachineKind kind, ItemStack input, ItemStack mold) {
        if (input.isEmpty()) {
            return null;
        }
        for (MachineRecipe row : MachineRecipeData.server().rows(kind)) {
            if (row.inputTag() != null) {
                if (!input.is(row.inputTag())) {
                    continue;
                }
            } else if (!input.is(row.input().getItem())) {
                continue;
            }
            if (kind == MachineKind.DIE_PRESS && (mold.isEmpty() || !mold.is(row.mold().getItem()))) {
                continue;
            }
            return new Entry(row.output().copy(), row.input().getCount(), row.requiredFluids());
        }
        return null;
    }

    /** 全部配方行（诊断用；按机种枚举顺序，机内 = 表序）。 */
    public static List<MachineRecipe> allRows() {
        List<MachineRecipe> list = new ArrayList<>();
        for (MachineKind kind : MachineKind.values()) {
            list.addAll(samplesFor(kind));
        }
        return List.copyOf(list);
    }

    /** 某机种的全部配方（服务端 JEI / 命令用）。 */
    public static List<MachineRecipe> samplesFor(MachineKind kind) {
        return MachineRecipeData.server().rows(kind);
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<MachineRecipe> clientSamplesFor(MachineKind kind) {
        return MachineRecipeData.client().rows(kind);
    }

    private MachineRecipes() {}
}
