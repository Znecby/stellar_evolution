package dev.znecby.stellar_evolution.recipe;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 物品原料 / 产物的公共视图。
 * <p>三条产线的配方记录各自保留自己的 record，但都实现本接口，匹配与结算走同一套逻辑。
 */
public interface ItemIngredient {
    ItemResource resource();

    int count();

    /** 产物概率；原料恒为 1.0。 */
    default double chance() {
        return 1.0D;
    }

    /** 非空时按物品标签匹配；{@code null} = 单物品。 */
    @Nullable
    default TagKey<Item> tag() {
        return null;
    }

    /** 给 JEI / 命令看的一格物品堆。 */
    default ItemStack stack() {
        return resource().toStack(count());
    }
}
