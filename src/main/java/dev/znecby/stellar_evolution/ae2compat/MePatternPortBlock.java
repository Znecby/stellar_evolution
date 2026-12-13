package dev.znecby.stellar_evolution.ae2compat;

import com.mojang.serialization.MapCodec;
import dev.znecby.stellar_evolution.large.LogisticsPortBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

/**
 * <strong>ME 样板端口</strong>：把 AE2 样板供应器接到大机器机械管网的实体端口。
 *
 * <p>造型与朝向照单方块机器：模型 z=0 那侧是正面，放置时正面朝玩家。
 * 端口本身是物流容器（{@link LogisticsPortBlock}），库存由
 * {@link MePatternPortBlockEntity} 的输入 / 输出虚拟缓冲提供。
 */
public class MePatternPortBlock extends BaseEntityBlock implements LogisticsPortBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public MePatternPortBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MePatternPortBlock> codec() {
        return simpleCodec(MePatternPortBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MePatternPortBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, MePatternPortBlocks.PORT_ENTITY.get(), MePatternPortBlockEntity::tick);
    }
}
