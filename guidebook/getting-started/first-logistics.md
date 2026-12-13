---
navigation:
  parent: getting-started/getting-started-index.md
  title: 第一套机械物流
  icon: machine_pipe
  position: 3
---
# 第一套机械物流

大机器不带内部槽 / 罐，物品和流体都要靠 <ItemLink id="machine_pipe" /> 接到外部容器。

## 连接

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fermenter" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:machine_pipe" x="1" y="-1" z="0" p:west="true" p:east="true" />
  <Block id="stellar_evolution:copper_tank" x="2" y="-1" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 -1 -1" max="1 0 0">物品容器</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 -1 0" max="3 0 1">流体储罐</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

- 机械管**只接大机器和物流容器**：铜箱子、储罐（铜 / 钢 / 硬质）、<ItemLink id="reaction_chamber" />、铜格栅。
- 不接铜管、铜块、引擎、创造差压。
- 热室（铜箱子底部垫铜块）**不接**机械管。
- 一台机器一张管网；两台机器的管子如果连通，会被拆成各自最近机器的分区。

## 输入 / 输出

容器默认是**输入**。手持剪刀右键容器，切换成**输出**。

- 输入容器：原料从这里被抽走。
- 输出容器：产物往这里放。
- 机器自己执行抽料 / 放料；对外能力也按输入只进、输出只出。

## AE2 联动（可选）

装有 AE2 时，AE2 的方块可以**直接贴机械管**，不需要额外端口方块：

| AE2 方块 | 接法 | 行为 |
|---|---|---|
| **ME 样板供应器** | 直接贴机械管任意一面 | 把它当成管网唯一的样板入口：下单后原料推进管网虚拟缓冲（物品 / 流体都行），机器产物与剩余料回推供应器的返回槽。**一张管网只允许 1 个供应器**，多了 Jade 机械管会红字报错 |
| **ME 接口** | 直接贴机械管任意一面 | **固定双向**：机器按配方从接口取料（支持配置库存 / 整张网络），产物写回接口再由 AE2 送进网络 |

- 瞄准机械管看 Jade：「ME 样板：已连接 / 未连接 / 多个样板供应器」；ME 接口显示「物流方向：双向」。
- 样板里的**物品和流体**都会推进管网；接口没配置时直接对整张 ME 网络存取，配置了库存则按 AE2 的库存规则（留一个空存储格给产物暂存）。
- 没装 AE2 时这些功能全部不启用，机械管照常只当物流管。

## 常见错误

- 机械管贴到机器侧面中层 → 不接，必须底排 / 正下方。
- 储罐接在机械管任意一面都行；接不上时先检查机械管是否属于这台机器、是否被剪刀剪断。
- 忘了切输出 → 产物继续往输入容器里塞，塞满后机器停机。
- 用铜管做物流 → 铜管只传热压差，不传物品 / 流体。
