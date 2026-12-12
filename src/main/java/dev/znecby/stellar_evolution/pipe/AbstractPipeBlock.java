package dev.znecby.stellar_evolution.pipe;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 四种管道（铜管 / 机械管 / 压力管 / 束流管）的公共方块层：
 * 连接属性登记、放置时逐面定初值、邻居变化时只改一个方向位、剪刀右键切断 / 复原、管身选择框与碰撞箱。
 *
 * <p>各管<strong>互连规则</strong>不同，集中在 {@link #connectsTo} 回调里；规则之外的差异（放置前的额外守卫、
 * 束流的「接上 / 换流」交互、铜管的超载告警）仍由各管自己覆盖。
 */
public abstract class AbstractPipeBlock extends Block {
    /** 本管的管身几何：单根管臂（剪刀瞄准）+ 64 个预合并形状（选择框 / 碰撞箱）。 */
    protected final PipeParts.ShapeSet shapeSet;

    /**
     * @param coreMin 管身截面的最小坐标（铜管 6，其余 5）
     * @param coreMax 管身截面的最大坐标（铜管 10，其余 11）
     */
    protected AbstractPipeBlock(Properties properties, double coreMin, double coreMax) {
        super(properties);
        this.shapeSet = PipeParts.shapeSet(coreMin, coreMax);
        // BooleanProperty 的隐式默认值是 true（VALUES = [true, false]）—— 不显式登记默认态的话，
        // 6 个连接位与 6 个切断位都会是 true，后者会让 updateShape 每次都把连接强制关掉。
        // 子类若还有额外状态（铜管的超载 / 束流的流类型），在自己的构造里再 registerDefaultState 一次即可。
        registerDefaultState(PipeParts.allDisconnected(defaultBlockState()));
    }

    /**
     * 本管在 {@code direction} 端是否接管邻居（只看邻居与其方块实体，不看本管当前状态）。
     *
     * @param pipePos       本管位置
     * @param neighborPos   邻居位置（{@code pipePos.relative(direction)}）
     * @param neighborState 邻居方块状态
     */
    protected abstract boolean connectsTo(BlockGetter level, BlockPos pipePos, BlockPos neighborPos,
                                          BlockState neighborState, Direction direction);

    /** 放置时额外的初始态（返回非 {@code null} 就直接采用，不再逐面判定；例如机械管的「一机一网」守卫）。 */
    @Nullable
    protected BlockState placementState(BlockPlaceContext context) {
        return null;
    }

    /** 选择框 = 管身形状（中心块 + 已连接的管臂）。 */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeSet.shapes()[PipeParts.mask(state)];
    }

    /** 碰撞箱与选择框一致，只按管身占位。 */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeSet.shapes()[PipeParts.mask(state)];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PipeParts.addProperties(builder);
    }

    /** 放置时按「6 个邻居各自是不是可接管方块」定初始连接状态；默认态（全 false）就是一根孤立的短接头。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState preset = placementState(context);
        if (preset != null) {
            return preset;
        }
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState();
        for (Map.Entry<Direction, BooleanProperty> entry : PipeParts.CONNECTIONS.entrySet()) {
            Direction direction = entry.getKey();
            BlockPos neighborPos = pos.relative(direction);
            state = state.setValue(entry.getValue(),
                    connectsTo(context.getLevel(), pos, neighborPos,
                            context.getLevel().getBlockState(neighborPos), direction));
        }
        return state;
    }

    /**
     * 邻居变化时只改「朝向该邻居」的那一个方向位。
     * <p>{@code direction} 是<strong>从本方块指向邻居</strong>的方向（原版约定）。若邻居已不可接管，
     * 则顺手清掉该端的「手动切断」标记，避免标残留导致以后放回管子却不连。
     */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     RandomSource random) {
        BooleanProperty connection = PipeParts.CONNECTIONS.get(direction);
        BooleanProperty cut = PipeParts.CUTS.get(direction);
        if (connection == null || cut == null) {
            return state;
        }
        boolean connectable = connectsTo(level, pos, neighborPos, neighborState, direction);
        boolean cutValue = state.getValue(cut) && connectable;
        return state.setValue(cut, cutValue).setValue(connection, connectable && !cutValue);
    }

    /**
     * 手持剪刀右键：切换「对准的这一端」的连接 —— 切 → 断，再右键 → 复。
     * <p>方向判定优先看命中的<strong>管臂</strong>（细管四周的面法线是垂直的，靠法线分不出是哪根臂）；
     * 瞄到中心块（或已断端没有臂）时退回用命中面的法线，这样断开后点中心块的对应面即可复原。
     * 切断会同步作用到对面的同类管；非剪刀一律放行。
     */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(Items.SHEARS)) {
            return InteractionResult.PASS;
        }
        Direction direction = aimedDirection(state, pos, hitResult);
        BooleanProperty connection = PipeParts.CONNECTIONS.get(direction);
        BooleanProperty cut = PipeParts.CUTS.get(direction);
        boolean cutNow = !state.getValue(cut);
        if (cutNow && !state.getValue(connection)) {
            // 该端既没连上、也没被切过，无从切断
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighborState = level.getBlockState(neighborPos);
        level.setBlock(pos, state
                .setValue(cut, cutNow)
                .setValue(connection, !cutNow && connectsTo(level, pos, neighborPos, neighborState, direction)),
                Block.UPDATE_ALL);
        cutNeighbor(level, neighborPos, neighborState, direction.getOpposite(), cutNow);
        level.playSound(null, pos, SoundEvents.SHEARS_SNIP, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    /** 对面若是同类管，同步切换它这一端，避免单边断开后管臂插进对方的格子里。 */
    private void cutNeighbor(Level level, BlockPos neighborPos, BlockState neighborState, Direction direction,
                             boolean cutNow) {
        if (!neighborState.is(this)) {
            return;
        }
        BlockPos nextPos = neighborPos.relative(direction);
        boolean connectable = connectsTo(level, neighborPos, nextPos, level.getBlockState(nextPos), direction);
        level.setBlock(neighborPos, neighborState
                .setValue(PipeParts.CUTS.get(direction), cutNow)
                .setValue(PipeParts.CONNECTIONS.get(direction), !cutNow && connectable), Block.UPDATE_ALL);
    }

    /** 判定玩家「对准的那一端」：命中管臂用该臂方向，否则退回命中面法线。 */
    protected Direction aimedDirection(BlockState state, BlockPos pos, BlockHitResult hitResult) {
        Vec3 local = hitResult.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        for (int i = 0; i < PipeParts.DIRECTIONS.length; i++) {
            if (state.getValue(PipeParts.CONNECTIONS.get(PipeParts.DIRECTIONS[i]))
                    && shapeSet.arms()[i].bounds().inflate(0.01).contains(local)) {
                return PipeParts.DIRECTIONS[i];
            }
        }
        return hitResult.getDirection();
    }
}
