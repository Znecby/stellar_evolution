package dev.znecby.stellar_evolution.recipe;

import java.util.List;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * 代码内置配方表的公共容器：表序即优先级，{@link #firstMatch} 返回第一条满足条件的配方。
 */
public final class RecipeTable<T> {
    private final List<T> entries;

    public RecipeTable(List<T> entries) {
        this.entries = List.copyOf(entries);
    }

    public List<T> entries() {
        return entries;
    }

    @Nullable
    public T firstMatch(Predicate<T> predicate) {
        for (T entry : entries) {
            if (predicate.test(entry)) {
                return entry;
            }
        }
        return null;
    }
}
