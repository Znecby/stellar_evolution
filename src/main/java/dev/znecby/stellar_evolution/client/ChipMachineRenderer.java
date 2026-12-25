package dev.znecby.stellar_evolution.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.znecby.stellar_evolution.chip.AbstractChipMachineBlockEntity;
import dev.znecby.stellar_evolution.chip.ChipBlocks;
import dev.znecby.stellar_evolution.chip.ChipMachineBlock;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import dev.znecby.stellar_evolution.machine.MachinePart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * 芯片线四台工艺机的工作动画渲染器：按 {@link ChipMachineKind#parts()} 把隐藏载体方块逐个画出来
 * （照 {@code MachineRenderer} 口径）。
 *
 * <p>四台机器的动效各不相同，且贴合各自功能：
 * <ul>
 *   <li><strong>电弧炉</strong>：三根电极独立上下抽动（错相升降）、炉口电弧快速闪烁、观察窗熔液缓慢涌动；</li>
 *   <li><strong>切割机</strong>：竖直锯盘绕 Z 高速自转、待切晶圆沿 Z 往复进给、冷却水滴沿 Y 下滴；</li>
 *   <li><strong>蚀刻仪</strong>：掩膜/晶圆台沿 X 往复扫描、窗口蚀刻液上下涌动、两侧等离子柱上下流动；</li>
 *   <li><strong>装配机</strong>：贴装头沿 X 在 4×4 托盘上往返、前部双升降缸沿 Y 升降、元件沿 Z 送进。</li>
 * </ul>
 */
public class ChipMachineRenderer<T extends AbstractChipMachineBlockEntity>
        implements BlockEntityRenderer<T, ChipMachineRenderState> {
    private static final float PX = 1.0F / 16.0F;
    private static final double CENTER = 0.5D;

    public ChipMachineRenderer() {}

    @Override
    public ChipMachineRenderState createRenderState() {
        return new ChipMachineRenderState();
    }

    @Override
    public void extractRenderState(T blockEntity, ChipMachineRenderState state, float partialTicks,
                                   Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        ChipMachineKind kind = ChipBlocks.kindOf(blockEntity.getBlockState().getBlock());
        state.kind = kind;
        state.facingY = yawOf(blockEntity.getBlockState().getValue(ChipMachineBlock.FACING));
        state.age = blockEntity.animAge(partialTicks);
        state.rotors.clear();
        ClientLevel level = blockEntity.getLevel() instanceof ClientLevel clientLevel ? clientLevel : null;
        for (MachinePart part : kind.parts()) {
            Block carrier = ChipBlocks.carrier(part.carrier());
            state.rotors.add(level != null && carrier != null ? moving(level, blockEntity.getBlockPos(), carrier) : null);
        }
        // 机器整格、自身光照可能为 0：采样「自身 + 六邻居」最亮处
        if (level != null) {
            BlockPos pos = blockEntity.getBlockPos();
            int light = state.lightCoords;
            for (Direction direction : Direction.values()) {
                light = net.minecraft.util.LightCoordsUtil.max(light, LevelRenderer.getLightCoords(level, pos.relative(direction)));
            }
            state.lightCoords = light;
        }
    }

    @Override
    public void submit(ChipMachineRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState camera) {
        ChipMachineKind kind = state.kind;
        if (kind == null) {
            return;
        }
        var parts = kind.parts();
        for (int i = 0; i < parts.size(); i++) {
            MovingBlockRenderState rotor = i < state.rotors.size() ? state.rotors.get(i) : null;
            if (rotor == null) {
                continue;
            }
            MachinePart part = parts.get(i);
            poseStack.pushPose();
            // 朝向：绕方块中心转 -facingY（与 blockstate 的 y 同约定、取负角）
            poseStack.translate(CENTER, CENTER, CENTER);
            poseStack.mulPose(Axis.YP.rotationDegrees(-state.facingY));
            poseStack.translate(-CENTER, -CENTER, -CENTER);
            // 安装偏移（同一份载体模型画在别处时用，例如三根电极共用单电极模型）
            poseStack.translate(part.offsetX() * PX, part.offsetY() * PX, part.offsetZ() * PX);
            float amount = part.amount(state.age);
            if (part.motion() == MachinePart.Motion.SLIDE) {
                float slide = amount * PX;
                switch (part.axis()) {
                    case X -> poseStack.translate(slide, 0.0D, 0.0D);
                    case Y -> poseStack.translate(0.0D, slide, 0.0D);
                    default -> poseStack.translate(0.0D, 0.0D, slide);
                }
            } else {
                // 自转 / 摆动：绕枢轴旋转
                float px = part.pivotX() * PX;
                float py = part.pivotY() * PX;
                float pz = part.pivotZ() * PX;
                poseStack.translate(px, py, pz);
                poseStack.mulPose(rotation(part.axis(), amount));
                poseStack.translate(-px, -py, -pz);
            }
            submitNodeCollector.submitMovingBlock(poseStack, rotor);
            poseStack.popPose();
        }
    }

    private static Quaternionf rotation(Direction.Axis axis, float degrees) {
        return switch (axis) {
            case X -> Axis.XP.rotationDegrees(degrees);
            case Z -> Axis.ZP.rotationDegrees(degrees);
            default -> Axis.YP.rotationDegrees(degrees);
        };
    }

    private static MovingBlockRenderState moving(ClientLevel level, BlockPos pos, Block block) {
        MovingBlockRenderState moving = new MovingBlockRenderState();
        moving.blockPos = brightestAround(level, pos);
        moving.randomSeedPos = pos;
        moving.blockState = block.defaultBlockState();
        moving.biome = level.getBiome(pos);
        moving.cardinalLighting = level.cardinalLighting();
        moving.lightEngine = level.getLightEngine();
        return moving;
    }

    private static BlockPos brightestAround(ClientLevel level, BlockPos pos) {
        BlockPos best = pos;
        int bestLight = LevelRenderer.getLightCoords(level, pos);
        for (Direction direction : Direction.values()) {
            BlockPos candidate = pos.relative(direction);
            int light = LevelRenderer.getLightCoords(level, candidate);
            if (light > bestLight) {
                bestLight = light;
                best = candidate;
            }
        }
        return best;
    }

    private static float yawOf(Direction facing) {
        return switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
    }
}
