package dev.znecby.stellar_evolution.recipe.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 数据包配方的排序 / 禁用口径（纯逻辑，不需要 Minecraft 环境）。
 *
 * <p>锁住的是「文件没有顺序，但运行时表序必须稳定」：priority 升序、同 priority 按 id 字典序、禁用条目剔除。
 */
class RecipeDataOrderingTest {

    private static RecipeDataOrdering.Entry<String> entry(String path, int priority, boolean disabled) {
        return new RecipeDataOrdering.Entry<>(
                Identifier.fromNamespaceAndPath("stellar_evolution", path), priority, disabled, path);
    }

    @Test
    @DisplayName("priority 小的先匹配，与输入顺序无关")
    void sortsByPriorityAscending() {
        List<RecipeDataOrdering.Entry<String>> sorted = RecipeDataOrdering.activeSorted(List.of(
                entry("c", 300, false),
                entry("a", 100, false),
                entry("b", 200, false)));

        assertEquals(List.of("a", "b", "c"), sorted.stream().map(RecipeDataOrdering.Entry::value).toList());
    }

    @Test
    @DisplayName("同 priority 时按 id 字典序，保证每次加载结果一致")
    void tiesBreakByRecipeId() {
        List<RecipeDataOrdering.Entry<String>> sorted = RecipeDataOrdering.activeSorted(List.of(
                entry("second", 100, false),
                entry("first", 100, false)));

        assertEquals(List.of("first", "second"), sorted.stream().map(RecipeDataOrdering.Entry::value).toList());
    }

    @Test
    @DisplayName("disabled 的条目被剔除，但保留在来源列表里的 id 不参与排序")
    void disabledEntriesAreDropped() {
        List<RecipeDataOrdering.Entry<String>> sorted = RecipeDataOrdering.activeSorted(List.of(
                entry("keep", 100, false),
                entry("drop", 0, true)));

        assertEquals(List.of("keep"), sorted.stream().map(RecipeDataOrdering.Entry::value).toList());
    }

    @Test
    @DisplayName("返回的列表不可变")
    void resultIsImmutable() {
        List<RecipeDataOrdering.Entry<String>> sorted =
                RecipeDataOrdering.activeSorted(List.of(entry("a", 100, false)));

        assertTrue(sorted.size() == 1);
        assertThrows(UnsupportedOperationException.class, () -> sorted.add(entry("b", 100, false)));
    }
}
