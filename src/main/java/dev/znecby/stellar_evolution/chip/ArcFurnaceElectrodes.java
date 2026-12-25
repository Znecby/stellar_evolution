package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.coal.CoalMaterials;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 电弧炉电极属性表（芯片线超高耗能口径，2026-12-25 调整）。
 *
 * <p>电极属性单位：
 * <ul>
 *   <li>{@code maxTemperature}：该电极允许的炉温上限（℃）；</li>
 *   <li>{@code heatRatePerTick}：通电时每 tick 升温（℃/t）；</li>
 *   <li>{@code hpDemand}：该电极要求的最低网络热流率（HP/t）—— 三槽必须同时装齐 3 根电极，
 *       多根时取<strong>最高值</strong>（不相加）。</li>
 * </ul>
 * 电极有耐久（每完成一次电弧炉配方，所有已装可损毁电极各 -1），归零即损毁清空；
 * 稀土合金电极不注册耐久（永不损毁）。
 */
public final class ArcFurnaceElectrodes {
    /** 电极属性。 */
    public record Spec(double maxTemperature, double heatRatePerTick, double hpDemand) {}

    /** 石墨电极耐久（每完成一次配方 -1）。 */
    public static final int GRAPHITE_DURABILITY = 256;
    /** 钨电极耐久（每完成一次配方 -1）。 */
    public static final int TUNGSTEN_DURABILITY = 1_024;

    /** 任意其余物品的兜底默认属性（正常槽位只接受电极标签物品）。 */
    public static final Spec DEFAULT = new Spec(1200.0D, 2.0D, 512.0D);
    /** 现有石墨电极：低温档，HP 需求 512 HP/t。 */
    public static final Spec GRAPHITE = new Spec(1800.0D, 4.0D, 512.0D);
    /** 钨电极：中温档，HP 需求 2048 HP/t（单晶硅锭最低门槛）。 */
    public static final Spec TUNGSTEN = new Spec(2400.0D, 7.0D, 2_048.0D);
    /** 稀土合金电极：最高温档，HP 需求 4096 HP/t（电子级硅锭最低门槛），永不损毁。 */
    public static final Spec RARE_EARTH = new Spec(3000.0D, 10.0D, 4_096.0D);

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
