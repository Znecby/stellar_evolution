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
 * 温差模块（方块）：热压差网络的<strong>消耗端</strong>，把热流换成 FE。
 *
 * <p>数值口径见 {@link FeConversion}：占用 {@code DP = HP × 4}、输出 {@code FE/t = HP × 4}，
 * 其中 HP 取所在网络的<strong>全网热流率</strong>（模块本身不封顶，多台各自按全网 HP 发电、DP 占用叠加，
 * 由网络容量自然限制）。超载 / 无热流率时停转。
 */
public class ThermoelectricBlock extends FeBlock {
    public ThermoelectricBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends ThermoelectricBlock> codec() {
        return simpleCodec(ThermoelectricBlock::new);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThermoelectricBlockEntity(pos, state);
    }

    /** 两端都 tick：服务端结算发电，客户端无逻辑（发电量不进客户端渲染）。 */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ElectricBlocks.THERMOELECTRIC_ENTITY.get(), ThermoelectricBlockEntity::tick);
    }
}
