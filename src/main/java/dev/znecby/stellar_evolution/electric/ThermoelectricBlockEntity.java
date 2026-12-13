package dev.znecby.stellar_evolution.electric;

import dev.znecby.stellar_evolution.thermal.ThermalConsumer;
import dev.znecby.stellar_evolution.thermal.ThermalLoad;
import dev.znecby.stellar_evolution.thermal.ThermalNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/**
 * 温差模块方块实体：热压差网络的<strong>消耗端</strong> + FE <strong>发电端</strong>。
 *
 * <p><strong>数值</strong>（需求 2026-12-13）：
 * <ul>
 *   <li>占用 {@code DP = HP × 4}（{@link #thermalResistance()} 固定 4，与材料机同档）；</li>
 *   <li>输出 {@code FE/t = HP × 4}（向上取整，见 {@link FeConversion#feFromHp(double)}）；</li>
 *   <li>HP 取所在网络的<strong>全网热流率</strong>：本机不设满速阈值（{@link #maxUsefulFlowRate()} 返回 0），
 *       多台并存时各自按全网 HP 发电、DP 占用叠加，靠网络容量自然限制；</li>
 *   <li>超载 / 无热流率 → {@link ThermalLoad#speedFor(double)} 返回 0 → 停转。</li>
 * </ul>
 *
 * <p><strong>缓冲</strong>：内部 FE 缓冲 {@value #FE_CAPACITY} FE，抽不完就攒着；
 * 缓冲<strong>满了就停止占网</strong>（{@link #thermalResistance()} 返回 0），不白占 DP。
 *
 * <p><strong>接入方式</strong>：与其它消耗端一致 —— 贴着铜管 / 铜块即进入热压差网络；
 * FE 侧走 NeoForge {@code Capabilities.Energy.BLOCK}（{@link EnergyHandler}），所有面都可抽。
 */
public class ThermoelectricBlockEntity extends BlockEntity implements ThermalConsumer {
    /** 内部 FE 缓冲上限。 */
    public static final int FE_CAPACITY = 1_000_000;
    /** 基准热流率：取 1 HP/t，让 {@code speedFor} 直接返回全网热流率。 */
    public static final double BASE_FLOW_RATE = 1.0D;

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(FE_CAPACITY, 0, FE_CAPACITY);

    public ThermoelectricBlockEntity(BlockPos pos, BlockState state) {
        super(ElectricBlocks.THERMOELECTRIC_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ThermoelectricBlockEntity module) {
        if (level.isClientSide()) {
            return;
        }
        double flow = ThermalNetwork.loadAt(level, pos).speedFor(BASE_FLOW_RATE);
        if (flow <= 0.0D) {
            return;
        }
        int stored = module.energy.getAmountAsInt();
        int room = FE_CAPACITY - stored;
        if (room <= 0) {
            return;
        }
        long produced = FeConversion.feFromHp(flow);
        int added = (int) Math.min(produced, room);
        if (added > 0) {
            module.energy.set(stored + added);
            module.setChanged();
        }
    }

    // ------------------------------------------------------------------ ThermalConsumer

    /** 缓冲满时不占网：返回 0 让账本跳过本机（占用 / 超载都按当前实际需求算）。 */
    @Override
    public double thermalResistance() {
        return energy.getAmountAsInt() < FE_CAPACITY ? FeConversion.DP_PER_HP : 0.0D;
    }

    @Override
    public double baseFlowRate() {
        return BASE_FLOW_RATE;
    }

    /** 不封顶：HP 取全网热流率（需求口径）。 */
    @Override
    public double maxUsefulFlowRate() {
        return 0.0D;
    }

    /** 框架不主动驱动消耗端；本机在 {@link #tick} 里自取账本，这里保持空实现。 */
    @Override
    public void onThermalTick(ThermalLoad load) {
        // 不使用外部驱动
    }

    // ------------------------------------------------------------------ FE 能力

    /** 对外暴露的 FE 句柄：只能抽、不能进（发电端）。 */
    public EnergyHandler energyHandler() {
        return energy;
    }

    // ------------------------------------------------------------------ 存盘

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input);
    }
}
