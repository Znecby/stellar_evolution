package dev.znecby.stellar_evolution.recipe;

import java.util.List;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * 一条代码内置配方的公共视图：id + 物品 / 流体输入输出 + 可选催化剂。
 * <p>温度带、热流率门槛、周期等机器专属条件仍留在各自的 recipe 记录里，由调用方先判断。
 */
public interface MachineRecipe {
    String id();

    List<? extends ItemIngredient> itemInputs();

    List<? extends FluidIngredient> fluidInputs();

    List<? extends ItemIngredient> itemOutputs();

    List<? extends FluidIngredient> fluidOutputs();

    /** 可选催化剂：只检查输入容器里有没有，不消耗；{@code null} = 无。 */
    @Nullable
    default Item catalyst() {
        return null;
    }
}
