package dev.znecby.stellar_evolution.recipe.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.minecraft.resources.Identifier;

/**
 * 数据包配方的<strong>排序与禁用</strong>口径（纯逻辑，可直接单测）。
 *
 * <p>资源包里的文件没有顺序，所以「表序 = 优先级」靠两个显式因素决定：
 * <ol>
 *   <li>{@code priority} 小的先匹配（缺省 1000）；</li>
 *   <li>同 priority 时按配方 id 字典序，保证每次加载结果一致。</li>
 * </ol>
 * {@code disabled = true} 的条目在排序前直接剔除。
 */
public final class RecipeDataOrdering {
    /** 一条待装配的数据包配方：id、优先级、是否禁用、解析后的内容。 */
    public record Entry<T>(Identifier id, int priority, boolean disabled, T value) {}

    /** 过滤禁用条目并排序（priority 升序，其次 id 字典序）；返回不可变列表。 */
    public static <T> List<Entry<T>> activeSorted(Collection<Entry<T>> entries) {
        List<Entry<T>> active = new ArrayList<>(entries.size());
        for (Entry<T> entry : entries) {
            if (!entry.disabled()) {
                active.add(entry);
            }
        }
        active.sort(Comparator.<Entry<T>>comparingInt(Entry::priority)
                .thenComparing(entry -> entry.id().toString()));
        return List.copyOf(active);
    }

    private RecipeDataOrdering() {}
}
