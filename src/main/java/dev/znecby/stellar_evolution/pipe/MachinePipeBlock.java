package dev.znecby.stellar_evolution.pipe;

import com.mojang.serialization.MapCodec;
import dev.znecby.stellar_evolution.fission.ReactionChamberBlock;
import dev.znecby.stellar_evolution.large.LargeMachineBlock;
import dev.znecby.stellar_evolution.large.LargeMachines;
import dev.znecby.stellar_evolution.tank.TankBlock;
import dev.znecby.stellar_evolution.thermal.CopperHeat;
import dev.znecby.stellar_evolution.thermal.HotChamber;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * <strong>机械管</strong>：大机器<b>物流网络</b>专用的管子 —— 外形与互连手感照铜管（{@link CopperPipeBlock}），
 * 但更粗、且中心空心：
 * <ul>
 *   <li><strong>断面</strong>：外径 <b>6×6</b>、壁厚 <b>2px</b>、中心 <b>2×2 空心</b>（沿轴向贯通）；
 *       外表面用<strong>切制铜块</strong>、空心内壁与中心空腔面用<strong>磨制黑石</strong>（见 {@code tools/gen_large_copper_pipe.ps1}）。</li>
 *   <li><strong>连接</strong>：6 面各一个连接属性，值 = 该方向方块是不是「可接管」；放置时定初值，之后靠
 *       {@link #updateShape} 跟随邻居变化。另有一套 6 个 {@code *_cut} 属性记「该端被手动切断」，
 *       手持<strong>剪刀</strong>右键某段管臂即切换该端连接。</li>
 *   <li><strong>互连范围</strong>（见 {@link #connectsTo}）：<b>只与同类机械管</b>互连；另外接
 *       <b>大机器</b>（底排 / 正下方，与压力管 / 束流管相同）与<b>物流容器</b>
 *       （铜箱子=任意面、储罐=任意面、反应仓=任意面、铜格栅=任意面）。
 *       「<b>热室</b>」（底部垫铜块的铜箱子，热压差结构）例外：<b>不接机械管</b>。
 *       <b>不与铜管对接</b>、也不接铜块 / 引擎 / 创造差压。</li>
 *   <li><strong>纯物流</strong>：<b>不实现</b> {@code ThermalTransmitter} —— 不导电、不参与热压差网络，
 *       所以也没有「超载红闪」那套状态。大机器物流网络（{@code large.LargeMachines}）<b>只认本方块</b>：
 *       普通铜管不再参与大机器网络。</li>
 * </ul>
 * 模型见 {@code assets/stellar_evolution/blockstates/machine_pipe.json}：中心空腔框常驻 + 6 个方向各叠一个管臂
 * （臂模型只画 -Z 方向，其余方向用 {@code y/x} 旋转复用）。
 */
public class MachinePipeBlock extends AbstractPipeBlock {
    /** 六个方向 → 连接状态属性（与其它管道共用同一份定义，见 {@link PipeParts}）。 */
    public static final Map<Direction, BooleanProperty> CONNECTIONS = PipeParts.CONNECTIONS;

    /** 六个方向 → 「该端被手动切断」属性。为 true 时强制该方向不连接（剪刀右键切换）。 */
    public static final Map<Direction, BooleanProperty> CUTS = PipeParts.CUTS;

    /** 6px 管身几何（中心 5..11）由基类按尺寸生成。 */
    public MachinePipeBlock(Properties properties) {
        super(properties, 5.0, 11.0);
    }

    @Override
    protected MapCodec<? extends MachinePipeBlock> codec() {
        return simpleCodec(MachinePipeBlock::new);
    }

    /** 放置前先按「六面是否碰到多台机器」定夺，其余交给基类逐面判定。 */
    @Override
    protected BlockState placementState(BlockPlaceContext context) {
        // 一台机器一张物流网络：这个位置六面能碰到两台不同的机器时，直接放成孤立短接头，
        // 不允许把两台机器的管系接起来（旧存档里已经连在一起的由 LargeMachines 的归属分区兜底）。
        return LargeMachines.nearbyMachineOrigins(context.getLevel(), context.getClickedPos()).size() > 1
                ? defaultBlockState()
                : null;
    }

    /**
     * 放置机械管时，把贴着它的铜格栅登记进「泵模式待办」。
     * <p>格栅是原版方块、没有方块实体，泵逻辑靠 {@code GrateSource} 的登记表驱动；
     * 这里补一条「放置即登记」，避免机器空闲（不查物流能力）时格栅一直不工作。
     */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide()) {
            return;
        }
        // 管网拓扑变了：AE2 样板链接的物品能力按「管子归属的机器」解析，缓存必须一起失效
        level.invalidateCapabilities(pos);
        invalidateComponent(level, pos);
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (dev.znecby.stellar_evolution.tank.GrateSource.isGrate(level.getBlockState(neighbor))) {
                dev.znecby.stellar_evolution.tank.GrateSource.register(level, neighbor);
            }
        }
    }

    /** 邻居变化（例如在已有机械管旁放下铜格栅 / AE2 样板供应器）时同样登记，并失效本管的能力缓存。 */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   net.minecraft.world.level.redstone.Orientation orientation,
                                   boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.isClientSide()) {
            return;
        }
        // 旁边新贴了 / 拆了 AE2 样板供应器：本管的插入口要重新解析（管-管连通性变化也会走这里）
        level.invalidateCapabilities(pos);
        if (dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks.AE2_LOADED) {
            // AE2 供应器的方块实体是在 onPlace 之后才创建的：放置当拍的 updateShape 看不到它，
            // 这个管口会漏掉连接臂（功能正常但看起来没接上）。延迟一拍重算一次。
            level.scheduleTick(pos, this, 1);
        }
        boolean topologyChanged = false;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighbor);
            Block neighborBlock = neighborState.getBlock();
            // 机器 / 管 / 样板供应器的增删都可能让「整片管系」的归属变化：这时要清整片，光清自己不够
            if (neighborBlock instanceof dev.znecby.stellar_evolution.large.LargeMachineBlock
                    || neighborBlock instanceof MachinePipeBlock
                    || dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks.isPatternProviderAt(level, neighbor)) {
                topologyChanged = true;
            }
            if (dev.znecby.stellar_evolution.tank.GrateSource.isGrate(neighborState)) {
                dev.znecby.stellar_evolution.tank.GrateSource.register(level, neighbor);
            }
        }
        if (topologyChanged) {
            invalidateComponent(level, pos);
        }
    }

    /** 拆掉一根管：相邻管系的归属可能整体变化，把它们的物品能力缓存清掉。 */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level,
                                               BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        level.invalidateCapabilities(pos);
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (level.getBlockState(neighbor).getBlock() instanceof MachinePipeBlock) {
                invalidateComponent(level, neighbor);
            }
        }
    }

    /** 剪刀切断 / 复原同样改变管网归属：清掉本管与所在管系的能力缓存。 */
    @Override
    protected net.minecraft.world.InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,
                                                              BlockState state, Level level, BlockPos pos,
                                                              net.minecraft.world.entity.player.Player player,
                                                              net.minecraft.world.InteractionHand hand,
                                                              net.minecraft.world.phys.BlockHitResult hitResult) {
        net.minecraft.world.InteractionResult result = super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        if (!level.isClientSide() && result.consumesAction()) {
            level.invalidateCapabilities(pos);
            invalidateComponent(level, pos);
        }
        return result;
    }

    /** 延迟一拍的连接重算（见 {@link #neighborChanged}）：补上 AE2 供应器方块实体晚一拍创建漏掉的管口。 */
    @Override
    protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos,
                        net.minecraft.util.RandomSource random) {
        BlockState updated = state;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            boolean connectable = connectsTo(level, pos, neighbor, level.getBlockState(neighbor), direction);
            BooleanProperty connection = PipeParts.CONNECTIONS.get(direction);
            BooleanProperty cut = PipeParts.CUTS.get(direction);
            boolean cutValue = state.getValue(cut) && connectable;
            updated = updated.setValue(cut, cutValue).setValue(connection, connectable && !cutValue);
        }
        if (updated != state) {
            level.setBlock(pos, updated, Block.UPDATE_ALL);
            level.invalidateCapabilities(pos);
        }
    }

    /** 把这根管所在连通片里每根管的物品能力缓存清掉（只影响机械管，开销 = 一次 BFS）。 */
    private static void invalidateComponent(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        for (BlockPos pipe : LargeMachines.componentPipes(level, pos)) {
            level.invalidateCapabilities(pipe);
        }
    }

    /**
     * 互连规则（机械管 = 纯物流管）：
     * <ul>
     *   <li><strong>同类机械管</strong>：永远互连（<b>不与普通铜管对接</b> —— 两者是两套管子）；</li>
     *   <li><strong>大机器</strong>（生化 / 石化，主方块或填充格）：只接<strong>底排</strong> —— 四个水平侧面接机器
     *       最底那一层，底面从正下方接上来（机器顶面不接管）。接上后对应那个「接管口」会变成铜垫态；</li>
     *   <li><strong>物流容器</strong>：铜箱子与储罐<strong>任意面</strong>皆可接管；
     *       但<strong>热室</strong>（底部垫铜块的铜箱子，见 {@link HotChamber}）<strong>不接</strong> —— 它是热压差结构；</li>
     *   <li>其余一律不接（铜块 / 热力引擎 / 燃烧引擎 / 创造差压 / 普通铜管 都不是本管的对接面）。</li>
     * </ul>
     */
    @Override
    protected boolean connectsTo(BlockGetter level, BlockPos pipePos, BlockPos neighborPos,
                                 BlockState neighborState, Direction direction) {
        if (neighborState.getBlock() instanceof MachinePipeBlock) {
            // 管-管：两边若已分别归属不同机器，就不连；这样新放置/邻居更新都会在归属边界自动断开。
            BlockPos myOwner = LargeMachines.pipeOwner(level, pipePos);
            BlockPos theirOwner = LargeMachines.pipeOwner(level, neighborPos);
            return myOwner == null || theirOwner == null || myOwner.equals(theirOwner);
        }
        Block neighbor = neighborState.getBlock();
        if (neighborState.is(CopperHeat.COPPER_CHESTS)) {
            // 物品容器：任意面都能接管 —— 但「热室」（底部垫铜块的热压差结构）不接机械管
            return HotChamber.stateAt(level, neighborPos) == HotChamber.State.NONE;
        }
        if (neighbor instanceof TankBlock) {
            // 储罐：任意面都可接管（与铜箱子同口径），不再限制上下
            return true;
        }
        if (neighbor instanceof ReactionChamberBlock) {
            return true;   // 反应仓：任意面接入，作为反应堆专属燃料容器
        }
        if (dev.znecby.stellar_evolution.tank.GrateSource.isGrate(neighborState)) {
            return true;   // 原版铜格栅：机械管网络的虚拟水/流体源，任意面都能接管
        }
        if (neighbor instanceof dev.znecby.stellar_evolution.hatch.HatchBlock) {
            // 机械物流仓：只有正面（铜块覆盖层那一面）能接机械管；且必须已被多方块控制器认领
            Direction facing = neighborState.getValue(dev.znecby.stellar_evolution.hatch.HatchBlock.FACING);
            return facing == direction.getOpposite() && LargeMachines.originOf(level, neighborPos) != null;
        }
        if (dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks.isPatternProviderAt(level, neighborPos)) {
            // AE2 样板供应器：直接贴机械管即可接入（管网内虚拟缓冲，见 MePatternLinkManager）
            return true;
        }
        if (dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks.isInterfaceAt(level, neighborPos)) {
            // AE2 ME 接口：贴机械管即接入（双向按资源直连），管口要画连接臂
            return true;
        }
        if (neighbor instanceof LargeMachineBlock) {
            // 机器-管：若这根管已归属另一台机器，禁止再接第二台。
            BlockPos candidate = LargeMachines.originOf(level, neighborPos);
            BlockPos owner = LargeMachines.pipeOwner(level, pipePos);
            if (owner != null && candidate != null && !owner.equals(candidate)) {
                return false;
            }
            // 所有大机器（生化 / 石化 / 裂变……）共用同一套「底排接管」规则
            return connectsToMachineBottomRow(level, pipePos, neighborPos, direction);
        }
        return false;
    }

    /**
     * 大机器（生化 / 石化 / 裂变同规则）：只在<strong>底排</strong>接管 —— 四个水平侧面接机器最底那一层，
     * 底面从正下方接上来，顶面不接。
     * <p>机器占 2×2×2（主方块在最小角，另外 7 格是填充格），所以管子可能贴着主方块、也可能贴着填充格，
     * 两种都要能反查出机器原点。
     */
    private static boolean connectsToMachineBottomRow(BlockGetter level, BlockPos pipePos,
                                                       BlockPos neighborPos, Direction direction) {
        return LargeMachines.pipeConnectsToMachineBottomRow(level, pipePos, neighborPos, direction);
    }
}
