package dev.znecby.stellar_evolution.recipe;

import dev.znecby.stellar_evolution.large.LargeMachineFluidHandler;
import dev.znecby.stellar_evolution.large.LargeMachineItemHandler;
import java.util.function.Predicate;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 配方结算的公共实现：催化剂检查 → 抽物品 / 流体输入 → 放物品 / 流体产出，全在一条根事务里。
 * <p>{@code execute=false} 时事务开完即关（等于回滚），只当「能不能做」的干跑。
 */
public final class RecipeCrafting {
    private static final RandomSource RANDOM = RandomSource.create();

    public static boolean apply(MachineRecipe recipe, LargeMachineItemHandler items,
                                LargeMachineFluidHandler fluids, boolean execute) {
        return apply(recipe, items, fluids, execute, RANDOM);
    }

    public static boolean apply(MachineRecipe recipe, LargeMachineItemHandler items,
                                LargeMachineFluidHandler fluids, boolean execute, RandomSource random) {
        return inTransaction(execute, transaction -> {
            // 催化剂：只判定「在不在输入容器里」，不消耗
            if (recipe.catalyst() != null
                    && !items.hasInInputs(ItemResource.of(new ItemStack(recipe.catalyst())), 1)) {
                return false;
            }
            for (ItemIngredient input : recipe.itemInputs()) {
                int moved = input.tag() == null
                        ? items.extractFromInputs(input.resource(), input.count(), transaction)
                        : items.extractTagFromInputs(input.tag(), input.count(), transaction);
                if (moved < input.count()) {
                    return false;
                }
            }
            for (FluidIngredient input : recipe.fluidInputs()) {
                if (fluids.extractFromInputs(input.resource(), input.amount(), transaction) < input.amount()) {
                    return false;
                }
            }
            for (ItemIngredient output : recipe.itemOutputs()) {
                // 概率产物：真结算时先掷点，不中就不产；干跑（容量校验）按「会产」处理
                if (execute && output.chance() < 1.0D && random.nextFloat() >= (float) output.chance()) {
                    continue;
                }
                if (items.insertIntoOutputs(output.resource(), output.count(), transaction) < output.count()) {
                    return false;
                }
            }
            for (FluidIngredient output : recipe.fluidOutputs()) {
                if (output.amount() <= 0) {
                    continue;   // 量为 0 的路视为「无需放」
                }
                if (fluids.insertIntoOutputs(output.resource(), output.amount(), transaction) < output.amount()) {
                    return false;
                }
            }
            return true;
        });
    }

    /** 在一条根事务里跑「抽料 + 产出」；{@code execute=false} 时事务开完即关（等于回滚）。 */
    public static boolean inTransaction(boolean execute, Predicate<TransactionContext> body) {
        try (Transaction transaction = Transaction.openRoot()) {
            if (!body.test(transaction)) {
                return false;
            }
            if (execute) {
                transaction.commit();
            }
            return true;
        }
    }

    private RecipeCrafting() {}
}
