package dev.znecby.stellar_evolution.large;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 大机器「物流容器输入 / 输出方向」的记账与存盘：<strong>只记输出</strong>（输入是缺省值），
 * 位置按 {@code x,y,z} 三个 int 平铺进 {@code large_io_output}。
 *
 * <p>2×2×2 机器由 {@link AbstractLargeMachineBlockEntity} 直接持有；固定多方块（焦化炉 / 质量炮）
 * 不能改继承，于是<strong>组合</strong>一个本类复用同一份实现与同一套 NBT 键。
 */
public final class LargeMachineIoState {
    private final Map<BlockPos, LargeMachineIo> ioModes = new HashMap<>();

    /** 某容器当前的物流方向（缺省 {@link LargeMachineIo#INPUT}）。 */
    public LargeMachineIo mode(BlockPos container) {
        return ioModes.getOrDefault(container, LargeMachineIo.INPUT);
    }

    /** 设置某容器的物流方向（剪刀右键切换时调用；调用方负责 {@code setChanged()}）。 */
    public void set(BlockPos container, LargeMachineIo mode) {
        ioModes.put(container.immutable(), mode);
    }

    /** 存盘：只写「输出」容器。 */
    public void save(ValueOutput output) {
        int count = 0;
        for (LargeMachineIo mode : ioModes.values()) {
            if (mode == LargeMachineIo.OUTPUT) {
                count++;
            }
        }
        int[] outs = new int[count * 3];
        int index = 0;
        for (Map.Entry<BlockPos, LargeMachineIo> entry : ioModes.entrySet()) {
            if (entry.getValue() != LargeMachineIo.OUTPUT) {
                continue;
            }
            BlockPos pos = entry.getKey();
            outs[index++] = pos.getX();
            outs[index++] = pos.getY();
            outs[index++] = pos.getZ();
        }
        output.putIntArray("large_io_output", outs);
    }

    /** 读盘：清空后按平铺坐标恢复「输出」容器。 */
    public void load(ValueInput input) {
        ioModes.clear();
        int[] outs = input.getIntArray("large_io_output").orElse(new int[0]);
        for (int i = 0; i + 2 < outs.length; i += 3) {
            ioModes.put(new BlockPos(outs[i], outs[i + 1], outs[i + 2]), LargeMachineIo.OUTPUT);
        }
    }
}
