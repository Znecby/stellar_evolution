package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

/**
 * 芯片线四台工艺机的工作动画渲染状态（26.x 新体系：先抽状态，再在 {@code submit} 里画）。
 */
public class ChipMachineRenderState extends BlockEntityRenderState {
    public @Nullable ChipMachineKind kind;
    public float facingY;
    public float age;
    public final List<@Nullable MovingBlockRenderState> rotors = new ArrayList<>();
}
