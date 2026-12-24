package dev.znecby.stellar_evolution.chip;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 芯片线四台单方块工艺机共用的方块（电弧炉 / 切割机 / 蚀刻仪 / 装配机）。
 * <p>只负责朝向、方块实体 ticker、右键开各自界面与拆除掉落；机制在各 BlockEntity 里。
 */
public class ChipMachineBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public ChipMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends ChipMachineBlock> codec() {
        return simpleCodec(ChipMachineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (ChipBlocks.kindOf(this)) {
            case ARC_FURNACE -> new ArcFurnaceBlockEntity(pos, state);
            case CUTTER -> new CutterBlockEntity(pos, state);
            case ETCHER -> new EtcherBlockEntity(pos, state);
            case ASSEMBLER -> new AssemblerBlockEntity(pos, state);
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return switch (ChipBlocks.kindOf(this)) {
            case ARC_FURNACE -> createTickerHelper(type, ChipBlocks.ARC_FURNACE_ENTITY.get(),
                    ArcFurnaceBlockEntity::tick);
            case CUTTER -> createTickerHelper(type, ChipBlocks.CUTTER_ENTITY.get(), CutterBlockEntity::tick);
            case ETCHER -> createTickerHelper(type, ChipBlocks.ETCHER_ENTITY.get(), EtcherBlockEntity::tick);
            case ASSEMBLER -> createTickerHelper(type, ChipBlocks.ASSEMBLER_ENTITY.get(),
                    AssemblerBlockEntity::tick);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof ArcFurnaceBlockEntity furnace) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inventory, opener) -> new ArcFurnaceMenu(id, inventory, furnace), getName()));
            } else if (be instanceof CutterBlockEntity cutter) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inventory, opener) -> new CutterMenu(id, inventory, cutter), getName()));
            } else if (be instanceof EtcherBlockEntity etcher) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inventory, opener) -> new EtcherMenu(id, inventory, etcher), getName()));
            } else if (be instanceof AssemblerBlockEntity assembler) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inventory, opener) -> new AssemblerMenu(id, inventory, assembler), getName()));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AbstractChipMachineBlockEntity machine) {
            machine.dropContents(level, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.getRotation(state.getValue(FACING)).rotate(state.getValue(FACING)));
    }
}
