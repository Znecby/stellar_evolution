package dev.znecby.stellar_evolution.pipe;

import com.mojang.serialization.MapCodec;
import dev.znecby.stellar_evolution.large.LargeMachines;
import dev.znecby.stellar_evolution.steam.SteamEndpoint;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * <strong>压力管</strong>：<b>蒸汽网络的载体</b> —— 外形与连接手感照 {@link MachinePipeBlock}，
 * 但<b>实心</b>（不像机械管那样中心 2×2 空心）：中心 2×2 用<strong>原版深板岩瓦</strong>、
 * 其余外皮用<strong>原版下界合金块</strong>（见 {@code tools/gen_large_copper_pipe.ps1}）。
 * <ul>
 *   <li><strong>连接</strong>：6 面各一个连接属性，值 = 该方向方块是不是同类压力管 / 蒸汽端点；放置时定初值，之后靠
 *       基类的 {@code updateShape} 跟随邻居变化。另有一套 6 个 {@code *_cut} 属性记「该端被手动切断」，
 *       手持<strong>剪刀</strong>右键某段管臂即切换该端连接（与机械管相同）。</li>
 *   <li><strong>互连范围</strong>（见 {@link #connectsTo}）：同类压力管互连；另外接
 *       <strong>蒸汽网络的端点</strong>（{@link SteamEndpoint}：裂变堆 / 汽轮机 / 聚变仪），
 *       接法与机械管<strong>完全一致</strong>：只在机器<strong>底排</strong>接管（侧面最底一层 + 正下方），顶面不接。
 *       不接机械管 / 铜管。</li>
 *   <li><strong>只承载蒸汽</strong>：<b>不实现</b> {@code ThermalTransmitter}、也不是
 *       {@link MachinePipeBlock} 的子类 —— 不进热压差网络、不进大机器物流网络；蒸汽数据由
 *       {@link dev.znecby.stellar_evolution.steam.SteamNetwork} 沿压力管做连通聚合。</li>
 * </ul>
 * 模型见 {@code assets/stellar_evolution/blockstates/pressure_pipe.json}：中心接头常驻 + 6 个方向各叠一个管臂
 * （臂模型只画 -Z 方向，其余方向用 {@code y/x} 旋转复用）。
 */
public class PressurePipeBlock extends AbstractPipeBlock {
    /** 六个方向 → 连接状态属性（与其它管道共用同一份定义，见 {@link PipeParts}）。 */
    public static final Map<Direction, BooleanProperty> CONNECTIONS = PipeParts.CONNECTIONS;

    /** 六个方向 → 「该端被手动切断」属性。为 true 时强制该方向不连接（剪刀右键切换）。 */
    public static final Map<Direction, BooleanProperty> CUTS = PipeParts.CUTS;

    /** 6px 管身几何（中心 5..11）由基类按尺寸生成。 */
    public PressurePipeBlock(Properties properties) {
        super(properties, 5.0, 11.0);
    }

    @Override
    protected MapCodec<? extends PressurePipeBlock> codec() {
        return simpleCodec(PressurePipeBlock::new);
    }

    /**
     * 互连规则（压力管 = 蒸汽网络载体）：同类压力管，或蒸汽端点（裂变堆 / 汽轮机 / 聚变仪）。
     * <p>端点接法与机械管<strong>完全一致</strong>：只在机器<strong>底排</strong>接管 —— 四个水平侧面接最底那一层、
     * 底面从正下方接上来，顶面不接（机器占 2×2×2，管子可能贴着主方块也可能贴着填充格，都反查回原点再判）。
     */
    @Override
    protected boolean connectsTo(BlockGetter level, BlockPos pipePos, BlockPos neighborPos,
                                 BlockState neighborState, Direction direction) {
        if (neighborState.getBlock() instanceof PressurePipeBlock) {
            return true;
        }
        BlockPos origin = LargeMachines.originOf(level, neighborPos);
        if (origin == null || !(level.getBlockEntity(origin) instanceof SteamEndpoint)) {
            return false;
        }
        return connectsToMachineBottomRow(pipePos, origin, direction);
    }

    /** 大机器的「底排接管」判据（与 {@code MachinePipeBlock} 同口径）。 */
    private static boolean connectsToMachineBottomRow(BlockPos pipePos, BlockPos origin, Direction direction) {
        if (direction == Direction.UP) {
            return pipePos.getY() == origin.getY() - 1;    // 从正下方接上来
        }
        if (direction.getAxis().isHorizontal()) {
            return pipePos.getY() == origin.getY();        // 侧面最底那一排
        }
        return false;                                      // 机器顶面不接管
    }
}
