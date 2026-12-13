package dev.znecby.stellar_evolution.large;

/**
 * 标记：<strong>外部物流端口</strong>方块 —— 可以像铜箱子一样接到机械管上，成为大机器物流网络的成员。
 *
 * <p>与普通容器的区别：端口的库存是<strong>虚拟缓冲</strong>（不在世界里摆箱子），
 * 且内部会拆成输入 / 输出两条通道交给 {@link VirtualLogisticsPort}。
 * 目前实现者：ME 样板端口（{@code ae2compat.MePatternPortBlock}）。
 */
public interface LogisticsPortBlock {}
