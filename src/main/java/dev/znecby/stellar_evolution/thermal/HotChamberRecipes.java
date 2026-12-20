package dev.znecby.stellar_evolution.thermal;

import dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks;
import dev.znecby.stellar_evolution.equipment.SteelCrafting;
import dev.znecby.stellar_evolution.equipment.TungstenSteelGearItem;
import dev.znecby.stellar_evolution.equipment.TungstenSteelTool;
import dev.znecby.stellar_evolution.recipe.data.HotChamberRecipeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.Nullable;

/**
 * <strong>热室</strong>的配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>配方在 {@code data/stellar_evolution/recipe_data/hot_chamber/*.json}（P4 已整体迁入）：
 * 只吃物品（精确物品 + 可选标签输入）、能源走热压差网络，网络热流率<strong>只决定倍速</strong>。
 *
 * <p><strong>命中策略 = 「输入最具体优先」</strong>：先比<strong>输入种类数</strong>（越多越优先），
 * 再比<strong>输入总件数</strong>（种类并列时，吃料多那条优先），最后按表序。这样「钢板 + 钢杆」这类
 * 基础料的大配方不会压过专用配方；想造框架就只放钢板 / 钢杆，换料即换产物。
 *
 * <p><strong>等压分组</strong>：只考虑与当前等压值相同的配方组（0 = 默认组）；玩家蹲下 + 剪刀右键拨等压。
 * <p><strong>槽位</strong>：热室把整个箱子库存当输入 / 输出，不分区 —— 匹配「输入够 + 产物放得下」。
 */
public final class HotChamberRecipes {

    /** 全部配方（服务端机器 / 命令用；表序 = priority）。 */
    public static List<HotChamberRecipe> all() {
        return HotChamberRecipeData.server().all();
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<HotChamberRecipe> clientAll() {
        return HotChamberRecipeData.client().all();
    }

    /**
     * 找一条配方（驱动结算用）：在<strong>所有满足</strong>「输入够 + 产物放得下」的配方里取
     * <strong>输入种类最多</strong>的那条（种类并列取件数最多，再并列按表序）；找不到返回空。
     */
    public static Optional<HotChamberRecipe> find(Container container, int pressure) {
        return best(container, true, pressure);
    }

    /**
     * 找一条配方（<strong>只看输入</strong>、不看产物空间）——Jade 给「当前热流率」封顶用；
     * 与熔炉的 {@code cookerMaxFlowRate} 同一口径：产物满了也不该让显示的热流率无上限。
     */
    public static Optional<HotChamberRecipe> byInputs(Container container, int pressure) {
        return best(container, false, pressure);
    }

    /**
     * 命中策略实现：<strong>先按「输入种类数」、再按「输入总件数」从多到少</strong>扫一遍，
     * 取第一条满足的（完全并列时保留表序在前的那条）。
     *
     * @param needSpace 是否还要检查产物放得下（Jade 封顶用 false）
     * @param pressure  只考虑<strong>等压值相同</strong>的配方组
     */
    private static Optional<HotChamberRecipe> best(Container container, boolean needSpace, int pressure) {
        HotChamberRecipe best = null;
        int bestTypes = -1;
        int bestItems = -1;
        for (HotChamberRecipe recipe : all()) {
            if (recipe.pressure() != pressure) {
                continue;
            }
            int types = recipe.inputSlotCount();
            int items = itemCount(recipe);
            if (!HotChamberRanking.moreSpecific(types, items, bestTypes, bestItems)) {
                continue;   // 不比当前最优更具体（完全并列也不换，保留表序在前的）
            }
            if (!hasInputs(container, recipe)) {
                continue;
            }
            if (needSpace && !hasOutputSpace(container, recipe)) {
                continue;
            }
            best = recipe;
            bestTypes = types;
            bestItems = items;
        }
        return Optional.ofNullable(best);
    }

    /** 配方的输入总件数（具体度比较的第二关键字）。 */
    private static int itemCount(HotChamberRecipe recipe) {
        int total = 0;
        for (ItemStack need : recipe.itemInputs()) {
            total += need.getCount();
        }
        for (HotChamberRecipe.TagInput tag : recipe.tagInputs()) {
            total += tag.count();
        }
        return total;
    }

    /** 按配方扣掉输入（调用前须确认 {@link #hasInputs} 通过）。 */
    public static void consume(Container container, HotChamberRecipe recipe) {
        for (ItemStack need : recipe.itemInputs()) {
            int left = need.getCount();
            for (int i = 0; i < container.getContainerSize() && left > 0; i++) {
                ItemStack stack = container.getItem(i);
                if (!sameInput(stack, need)) {
                    continue;
                }
                int take = Math.min(left, stack.getCount());
                container.removeItem(i, take);
                left -= take;
            }
        }
        for (HotChamberRecipe.TagInput tag : recipe.tagInputs()) {
            int left = tag.count();
            for (int i = 0; i < container.getContainerSize() && left > 0; i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty() || !stack.is(tag.tag())) {
                    continue;
                }
                int take = Math.min(left, stack.getCount());
                container.removeItem(i, take);
                left -= take;
            }
        }
        container.setChanged();
    }

    /**
     * 把配方产出并回箱内（调用前须确认 {@link #hasOutputSpace} 通过）。
     * <p>钨铜升级产物不是工作台合成，不会触发 {@code onCraftedBy}，所以在这里补上
     * 「耐久 III」与护甲的「火焰保护 IV」。
     */
    public static void produce(ServerLevel level, Container container, HotChamberRecipe recipe) {
        produce(level, container, recipe, null);
    }

    /**
     * 产出：传入 {@code providerPos}（热室四周唯一贴着的 AE2 样板供应器）时，产物优先写入供应器的返回槽，
     * 返回槽放不下的余量再落回铜箱子；没有供应器或返回槽满时等同原逻辑。
     * <p>匹配阶段已确认铜箱子放得下全部产物，所以余量回箱不会溢出丢料。
     */
    public static void produce(ServerLevel level, Container container, HotChamberRecipe recipe,
                               @Nullable BlockPos providerPos) {
        for (ItemStack output : recipe.itemOutputs()) {
            ItemStack stack = output.copy();
            applyBuiltInEnchantments(level, stack);
            if (providerPos != null && !stack.isEmpty()) {
                int moved = Ae2LinkHooks.pushStackToReturn(level, providerPos, stack);
                if (moved > 0) {
                    stack.shrink(moved);
                }
            }
            if (!stack.isEmpty()) {
                CopperHeat.addToContainer(container, stack);
            }
        }
        container.setChanged();
    }

    private static void applyBuiltInEnchantments(ServerLevel level, ItemStack stack) {
        if (stack.getItem() instanceof TungstenSteelGearItem) {
            SteelCrafting.applyEnchantment(stack, level.registryAccess(), Enchantments.UNBREAKING, 3);
            SteelCrafting.applyEnchantment(stack, level.registryAccess(), Enchantments.FIRE_PROTECTION, 4);
        } else if (stack.getItem() instanceof TungstenSteelTool) {
            SteelCrafting.applyEnchantment(stack, level.registryAccess(), Enchantments.UNBREAKING, 3);
        }
    }

    /**
     * 输入匹配：可损坏物品（工具 / 护甲）只看物品类型，忽略耐久与附魔等组件，
     * 这样热室能用<strong>任意耐久</strong>的钢装备升级成钨钢；其它材料仍精确匹配组件。
     */
    private static boolean sameInput(ItemStack stack, ItemStack need) {
        if (stack.isEmpty()) {
            return false;
        }
        if (need.isDamageableItem()) {
            return stack.is(need.getItem());
        }
        return ItemStack.isSameItemSameComponents(stack, need);
    }

    /** 箱内这几种物品各够不够（数量累加，忽略槽位分布；标签输入按「任意属于该标签的物品」累加）。 */
    private static boolean hasInputs(Container container, HotChamberRecipe recipe) {
        for (ItemStack need : recipe.itemInputs()) {
            int total = 0;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (sameInput(stack, need)) {
                    total += stack.getCount();
                }
            }
            if (total < need.getCount()) {
                return false;
            }
        }
        for (HotChamberRecipe.TagInput tag : recipe.tagInputs()) {
            int total = 0;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (!stack.isEmpty() && stack.is(tag.tag())) {
                    total += stack.getCount();
                }
            }
            if (total < tag.count()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 产物放不放得下：先在<strong>副本</strong>里扣掉输入（腾出的格子要能被产物用上），
     * 再按「并入同类堆 → 填空槽」模拟一遍，任一产物溢出即 false。
     */
    private static boolean hasOutputSpace(Container container, HotChamberRecipe recipe) {
        int size = container.getContainerSize();
        List<ItemStack> simulated = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            simulated.add(container.getItem(i).copy());
        }
        for (ItemStack need : recipe.itemInputs()) {
            int left = need.getCount();
            for (int i = 0; i < size && left > 0; i++) {
                ItemStack stack = simulated.get(i);
                if (!sameInput(stack, need)) {
                    continue;
                }
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                left -= take;
            }
        }
        for (HotChamberRecipe.TagInput tag : recipe.tagInputs()) {
            int left = tag.count();
            for (int i = 0; i < size && left > 0; i++) {
                ItemStack stack = simulated.get(i);
                if (stack.isEmpty() || !stack.is(tag.tag())) {
                    continue;
                }
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                left -= take;
            }
        }
        for (ItemStack output : recipe.itemOutputs()) {
            int left = output.getCount();
            int max = output.getMaxStackSize();
            for (int i = 0; i < size && left > 0; i++) {
                ItemStack stack = simulated.get(i);
                if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, output)) {
                    continue;
                }
                int move = Math.min(max - stack.getCount(), left);
                stack.grow(move);
                left -= move;
            }
            for (int i = 0; i < size && left > 0; i++) {
                if (!simulated.get(i).isEmpty()) {
                    continue;
                }
                int move = Math.min(max, left);
                simulated.set(i, output.copyWithCount(move));
                left -= move;
            }
            if (left > 0) {
                return false;
            }
        }
        return true;
    }

    private HotChamberRecipes() {}
}
