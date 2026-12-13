package dev.znecby.stellar_evolution.fission;

import dev.znecby.stellar_evolution.bio.FermentationKinetics;
import dev.znecby.stellar_evolution.large.LargeMachineFluidHandler;
import dev.znecby.stellar_evolution.large.LargeMachineItemHandler;
import dev.znecby.stellar_evolution.recipe.RecipeCrafting;
import dev.znecby.stellar_evolution.recipe.data.FissionRecipeData;
import java.util.List;

/**
 * 裂变线普通配方的入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>配方在 {@code data/stellar_evolution/recipe_data/fission/*.json}（P3 已整体迁入）；
 * 表序 = {@code priority}，机器结算与 JEI 读同一份内容（服务端 / 客户端各一份快照）。
 *
 * <p><strong>2026-11-06</strong>：选冶线 / 矿石线的酸浸与氟化已整体迁到 {@code bio.BioRecipes} 的
 * <strong>反应器（BIOREACTION）</strong>，让选冶线在生化级就能跑完；本表只保留裂变前段
 * （铀锭 → 黄饼、放射性污泥 → 钍粉）、铀转化（UF6）、残骸线与高端离心分离。
 */
public final class FissionRecipes {

    /** 全部配方（命令 / 诊断遍历用）。 */
    public static List<FissionRecipe> all() {
        return FissionRecipeData.server().all();
    }

    /** 某个机种的配方（按表内顺序）；服务端机器结算用。 */
    public static List<FissionRecipe> forKind(FissionMachineKind kind) {
        return FissionRecipeData.server().table(kind).entries();
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<FissionRecipe> clientForKind(FissionMachineKind kind) {
        return FissionRecipeData.client().table(kind).entries();
    }

    /** 只试不落：当前料情下本机种能不能结算一次（事务开完即关 = 整体回滚）。 */
    public static boolean canCraft(FissionMachineKind kind, LargeMachineItemHandler items,
                                   LargeMachineFluidHandler fluids, FermentationKinetics.Band band,
                                   double flowRate) {
        return find(kind, items, fluids, band, flowRate) != null;
    }

    /**
     * 找到当前料情会结算的那条配方（按表序）；没有返回 {@code null}。
     * <p>机器用它的 {@link FissionRecipe#ticks()} 当周期，所以同一台机器上的不同配方可以有不同时长。
     * <p>{@code band} 只对罐装机的三档配方生效；其它机种的配方 {@code requiredBand == null}，不受影响。
     */
    public static FissionRecipe find(FissionMachineKind kind, LargeMachineItemHandler items,
                                     LargeMachineFluidHandler fluids, FermentationKinetics.Band band,
                                     double flowRate) {
        for (FissionRecipe recipe : forKind(kind)) {
            if (tryRecipe(recipe, items, fluids, false, band, flowRate)) {
                return recipe;
            }
        }
        return null;
    }

    /** 按机种结算一次：抽输入 + 放输出同事务提交。 */
    public static boolean craftOnce(FissionMachineKind kind, LargeMachineItemHandler items,
                                    LargeMachineFluidHandler fluids, FermentationKinetics.Band band,
                                    double flowRate) {
        for (FissionRecipe recipe : forKind(kind)) {
            if (tryRecipe(recipe, items, fluids, true, band, flowRate)) {
                return true;
            }
        }
        return false;
    }

    /** 跑一条配方：抽输入 + 放输出，全在一条根事务里；{@code execute=false} 时事务开完即关（等于回滚）。 */
    private static boolean tryRecipe(FissionRecipe recipe, LargeMachineItemHandler items,
                                     LargeMachineFluidHandler fluids, boolean execute,
                                     FermentationKinetics.Band band, double flowRate) {
        if (!recipe.availableIn(band) || !recipe.availableAt(flowRate)) {
            return false;
        }
        return RecipeCrafting.apply(recipe, items, fluids, execute);
    }

    private FissionRecipes() {}
}
