package dev.znecby.stellar_evolution.large;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * 机械管网里的<strong>虚拟物流容器</strong>：对外只有一个端口方块，内部拆成输入 / 输出两条缓冲。
 *
 * <p>与普通容器（铜箱子只按 {@link LargeMachineIo} 单向使用）不同，端口同时提供：
 * <ul>
 *   <li>{@link #portInputHandler()}：机器从这里<strong>取料</strong>；样板供应器往这里<strong>推料</strong>；</li>
 *   <li>{@link #portOutputHandler()}：机器把<strong>产物</strong>放进来；端口再回推给样板供应器。</li>
 * </ul>
 * 端口方块本身<strong>不出现在对外能力</strong>里（{@code LargeMachineHandler} 会隐藏它），
 * 避免其它管道把供应器刚推进来的料抽走。
 */
public interface VirtualLogisticsPort {
    /** 输入缓冲：机器可抽、样板供应器可插。 */
    ResourceHandler<ItemResource> portInputHandler();

    /** 输出缓冲：机器可插、端口自己负责回推。 */
    ResourceHandler<ItemResource> portOutputHandler();
}
