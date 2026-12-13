package dev.znecby.stellar_evolution.hep;

import dev.znecby.stellar_evolution.recipe.data.CyclotronRecipeData;
import java.util.List;

/**
 * 回旋加速器的配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>配方在 {@code data/stellar_evolution/recipe_data/cyclotron/*.json}；行按<strong>差速需求从低到高</strong>排列：
 * 同一轮里先做便宜的行，剩余预算再给贵的行。
 * <p>时间口径：{@code 秒数 = 3.2 × 需求 ÷ 网络 HP}。以 2048 HP 为基准，115,200 ≈ 180 秒、57,600 ≈ 90 秒。
 */
public final class CyclotronRecipes {

    /** 全部配方（服务端机器 / 命令用）。 */
    public static List<CyclotronRecipe> all() {
        return CyclotronRecipeData.server().table().entries();
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<CyclotronRecipe> clientAll() {
        return CyclotronRecipeData.client().table().entries();
    }

    private CyclotronRecipes() {}
}
