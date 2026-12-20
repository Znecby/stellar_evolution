package dev.znecby.stellar_evolution.recipe.data;

import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * 配方 JSON 的可选模组条件（{@code needed_mod}）：声明了模组 id 且该模组未加载时，
 * 加载器跳过该条配方（不计错误、不进快照 / JEI）。
 */
final class RecipeModCondition {
    static boolean isSatisfied(@Nullable String neededMod) {
        return neededMod == null || neededMod.isBlank() || ModList.get().isLoaded(neededMod);
    }

    private RecipeModCondition() {}
}
