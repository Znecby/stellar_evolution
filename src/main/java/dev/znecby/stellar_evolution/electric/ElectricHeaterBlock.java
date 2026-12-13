package dev.znecby.stellar_evolution.electric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 电热模块（方块）：FE 驱动的热压差<strong>生成端</strong>。
 *
 * <p>数值口径见 {@link FeConversion}：接受的 {@code FE/t ÷ 16 = HP}（向上取整），
 * 该 {@code HP × 4 = 网络 DP}（容量）。不设 FE 接收上限。
 */
public class ElectricHeaterBlock extends FeBlock {
    public ElectricHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends ElectricHeaterBlock> codec() {
        return simpleCodec(ElectricHeaterBlock::new);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectricHeaterBlockEntity(pos, state);
    }

    /** 两端都 tick：服务端把本 tick 收到的 FE 换算成 HP。 */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ElectricBlocks.ELECTRIC_HEATER_ENTITY.get(), ElectricHeaterBlockEntity::tick);
    }
}
