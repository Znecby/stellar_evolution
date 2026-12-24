package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.coal.CoalMaterials;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 电弧炉电极属性表。
 *
 * <p>本轮不新增电极物品：专属槽位接受任意非空物品作为占位（统一走 {@link #DEFAULT}），
 * 同时为现有 {@code graphite_electrode} 提供更强的默认属性；后续电极物品可直接调用
 * {@link #register(Item, Spec)} 注册独立属性。
 *
 * <p>属性单位：
 * <ul>
 *   <li>{@code maxTemperature}：该电极允许的炉温上限（℃）；</li>
 *   <li>{@code heatRatePerTick}：通电时每 tick 升温（℃/t）；</li>
 *   <li>{@code hpDemand}：该电极要求的最低网络热流率（HP/t）。</li>
 * </ul>
 */
public final class ArcFurnaceElectrodes {
    /** 电极属性。 */
    public record Spec(double maxTemperature, double heatRatePerTick, double hpDemand) {}

    /** 任意其余物品的兜底默认属性（正常槽位只接受电极标签物品）。 */
    public static final Spec DEFAULT = new Spec(1200.0D, 2.0D, 32.0D);
    /** 现有石墨电极。 */
    public static final Spec GRAPHITE = new Spec(1800.0D, 4.0D, 64.0D);
    /** 钨电极：更高温度与升温速率，HP 需求提高。 */
    public static final Spec TUNGSTEN = new Spec(2400.0D, 7.0D, 128.0D);
    /** 稀土合金电极：最高温度与升温速率，HP 需求最高。 */
    public static final Spec RARE_EARTH = new Spec(3000.0D, 10.0D, 256.0D);

    private static final Map<Item, Spec> REGISTERED = new IdentityHashMap<>();

    /** 后续电极物品注册独立属性。 */
    public static void register(Item item, Spec spec) {
        REGISTERED.put(item, spec);
    }

    /** 读取一个电极槽内物品的属性；空槽返回 {@code null}。 */
    @Nullable
    public static Spec spec(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof ElectrodeItem electrode) {
            return electrode.spec();
        }
        Spec custom = REGISTERED.get(item);
        if (custom != null) {
            return custom;
        }
        try {
            if (item == CoalMaterials.GRAPHITE_ELECTRODE.get()) {
                return GRAPHITE;
            }
        } catch (RuntimeException ignored) {
            // 注册表尚未就绪：按默认属性处理
        }
        return DEFAULT;
    }

    private ArcFurnaceElectrodes() {}
}
