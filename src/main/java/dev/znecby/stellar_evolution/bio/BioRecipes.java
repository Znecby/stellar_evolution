package dev.znecby.stellar_evolution.bio;

import dev.znecby.stellar_evolution.large.LargeMachineFluidHandler;
import dev.znecby.stellar_evolution.large.LargeMachineItemHandler;
import dev.znecby.stellar_evolution.recipe.RecipeCrafting;
import dev.znecby.stellar_evolution.recipe.data.BioRecipeData;
import java.util.List;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * 生化线的配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>配方在 {@code data/stellar_evolution/recipe_data/bio/*.json}（P2 已整体迁入），六类配方按
 * {@link BioRecipeType} 分组；机器结算与 JEI 读同一份内容（服务端 / 客户端各一份快照）。
 *
 * <p>匹配口径：
 * <ul>
 *   <li>原料从<strong>输入容器</strong>（标 {@code INPUT} 的铜箱子 / 储罐）取，产物进<strong>输出容器</strong>（标 {@code OUTPUT}）；
 *       抽料 + 产出在<strong>同一条事务</strong>里，任一步不成立就整体回滚；</li>
 *   <li>按表内顺序<strong>取第一条「条件满足 且 料够 且 放得下」</strong>的配方 —— 发酵罐的三条靠
 *       {@link BioRecipe#requiredBand 温度带}互斥，所以同一份进料会按当前铜块数分到不同产物。</li>
 * </ul>
 */
public final class BioRecipes {
    /** 配方基准时长（刻）的缺省值；机器实际按<strong>结算配方的 {@code baseTicks}</strong> 推进，这个只当兜底缺省。 */
    public static final int DEFAULT_TICKS = 200;

    /** 概率产物的掷点源（只在 execute 结算时用）。 */
    private static final RandomSource RANDOM = RandomSource.create();

    /** 全部配方（命令 / 诊断遍历用）。 */
    public static List<BioRecipe> all() {
        return BioRecipeData.server().all();
    }

    /** 某类配方（按表内顺序）；服务端机器结算用。 */
    public static List<BioRecipe> forType(BioRecipeType type) {
        return BioRecipeData.server().table(type).entries();
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<BioRecipe> clientForType(BioRecipeType type) {
        return BioRecipeData.client().table(type).entries();
    }

    /**
     * 尝试按该类配方结算一次：从前往后取第一条「条件满足 + 料够 + 放得下」的，抽料与产出同事务提交。
     *
     * @param band      当前温度带（由机器上的供能铜块数量决定，见 {@link FermentationKinetics#bandForCopper}）
     * @param flowRate  当前网络热流率（HP/t）
     * @return 真正结算的那条配方；一条都没成则 null（机器据此把周期改成该配方的 {@code baseTicks}）
     */
    @Nullable
    public static BioRecipe craftOnce(BioRecipeType type, LargeMachineItemHandler items, LargeMachineFluidHandler fluids,
                                      FermentationKinetics.Band band, double flowRate) {
        for (BioRecipe recipe : forType(type)) {
            if (!recipe.conditionsMet(band, flowRate)) {
                continue;
            }
            if (apply(recipe, items, fluids, true)) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * 找出当前<strong>第一条</strong>能结算的配方（干跑不落）。
     * <p>机器用它拿「当前配方」的时长（Jade 占用显示 / 超频计算），并在切换配方时重置进度。
     */
    @Nullable
    public static BioRecipe find(BioRecipeType type, LargeMachineItemHandler items, LargeMachineFluidHandler fluids,
                                 FermentationKinetics.Band band, double flowRate) {
        for (BioRecipe recipe : forType(type)) {
            if (recipe.conditionsMet(band, flowRate) && apply(recipe, items, fluids, false)) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * 只试不落：当前条件 / 料情下有没有一条配方能结算（事务开完就关，等于整体回滚）。
     * <p>机器用它判断<strong>「有没有活干」</strong> —— 没活就停在这一刻（进度清零、Jade 不画配方槽、可动部件也停）。
     */
    public static boolean canCraft(BioRecipeType type, LargeMachineItemHandler items, LargeMachineFluidHandler fluids,
                                   FermentationKinetics.Band band, double flowRate) {
        return find(type, items, fluids, band, flowRate) != null;
    }

    /** 该类配方里是否有一条带「温度带」条件（Jade 据此决定显示「XX 模式」还是通用状态行）。 */
    public static boolean requiresBand(BioRecipeType type) {
        for (BioRecipe recipe : forType(type)) {
            if (recipe.requiredBand() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * 抽料 + 产出；任一步不成立就关掉事务（自动回滚）返回 false。
     *
     * @param execute {@code false} = 只试不落（不提交事务）—— 供 {@link #canCraft} 干跑
     */
    private static boolean apply(BioRecipe recipe, LargeMachineItemHandler items, LargeMachineFluidHandler fluids,
                                 boolean execute) {
        return RecipeCrafting.apply(recipe, items, fluids, execute, RANDOM);
    }

    private BioRecipes() {}
}
