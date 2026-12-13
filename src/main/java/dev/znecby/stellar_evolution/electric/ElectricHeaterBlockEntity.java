package dev.znecby.stellar_evolution.electric;

import dev.znecby.stellar_evolution.thermal.ThermalGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/**
 * 电热模块方块实体：FE <strong>消耗端</strong> + 热压差<strong>生成端</strong>。
 *
 * <p><strong>数值</strong>（需求 2026-12-13）：
 * <ul>
 *   <li>本 tick 接受的 {@code FE/t ÷ 16 = HP/t}（向上取整，见 {@link FeConversion#hpFromFe(long)}）；</li>
 *   <li>网络容量 {@code DP = HP × 4}（{@link FeConversion#dpFromHp(double)}），热流率就是该 HP；</li>
 *   <li><strong>不设 FE 接收上限</strong>：能推多少吃多少，内部句柄按 int 上限记账（实际等于无限）。</li>
 * </ul>
 *
 * <p><strong>结算顺序</strong>：FE 由外部随时推入内部句柄；{@link #tick} 每 tick 取走整份存量换算成
 * {@code activeHp}，因此网络看到的容量 / 热流率是<strong>上一 tick 收进来的 FE</strong>（1 tick 延迟），
 * 同一 tick 内数值稳定。没有 FE 进来时退出网络（容量 / 热流率都是 0）。
 *
 * <p><strong>接入方式</strong>：与引擎等生成端一致 —— 贴着铜管 / 铜块即把自己并入网络；
 * FE 侧走 NeoForge {@code Capabilities.Energy.BLOCK}（{@link EnergyHandler}），所有面都可进。
 */
public class ElectricHeaterBlockEntity extends BlockEntity implements ThermalGenerator {
    private final SimpleEnergyHandler energy =
            new SimpleEnergyHandler(Integer.MAX_VALUE, Integer.MAX_VALUE, 0);

    /** 上一 tick 换算出的 HP/t（对网络公布的热流率）。 */
    private long activeHp;
    /** 上一 tick 实际接受的 FE/t（Jade / 调试用）。 */
    private long lastInputFe;

    public ElectricHeaterBlockEntity(BlockPos pos, BlockState state) {
        super(ElectricBlocks.ELECTRIC_HEATER_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectricHeaterBlockEntity heater) {
        if (level.isClientSide()) {
            return;
        }
        int received = heater.energy.getAmountAsInt();
        boolean changed = false;
        if (received > 0) {
            heater.energy.set(0);
            changed = true;
        }
        long hp = FeConversion.hpFromFe(received);
        if (hp != heater.activeHp) {
            heater.activeHp = hp;
            changed = true;
        }
        heater.lastInputFe = received;
        if (changed) {
            heater.setChanged();
        }
    }

    // ------------------------------------------------------------------ ThermalGenerator

    /** 提供的差压容量：{@code HP × 4} DP。 */
    @Override
    public double capacity() {
        return FeConversion.dpFromHp(activeHp);
    }

    /** 固定热流率：就是换算出的 HP/t。 */
    @Override
    public double flowRate() {
        return activeHp;
    }

    /** 上一 tick 的 HP/t（Jade / 调试用）。 */
    public long activeHp() {
        return activeHp;
    }

    /** 上一 tick 实际接受的 FE/t（Jade / 调试用）。 */
    public long lastInputFe() {
        return lastInputFe;
    }

    // ------------------------------------------------------------------ FE 能力

    /** 对外暴露的 FE 句柄：只能进、不能抽（用电端）。 */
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
