---
navigation:
  parent: machines/machines-index.md
  title: 芯片工艺机
  icon: arc_furnace
  position: 7
categories:
  - machines
item_ids:
  - stellar_evolution:arc_furnace
  - stellar_evolution:cutter
  - stellar_evolution:etcher
  - stellar_evolution:assembler
  - stellar_evolution:tungsten_electrode
  - stellar_evolution:rare_earth_alloy_electrode
  - stellar_evolution:standard_mask
  - stellar_evolution:high_resolution_mask
  - stellar_evolution:multilayer_mask
  - stellar_evolution:steel_cutting_tool
  - stellar_evolution:carbide_cutting_tool
  - stellar_evolution:rare_earth_alloy_cutting_tool
---
# 芯片工艺机

四台芯片线**单方块**热压差消耗端：电弧炉 / 切割机 / 蚀刻仪 / 装配机。都是 2px 铜框单方块造型，任意面贴铜管或铜块接入热压差。

> 当前版本已提供方块、界面、机器机制与电极 / 掩膜 / 刀具物品；工艺机配方与相关流体尚未加入，也没有这些物品的合成配方。专属槽位按物品标签接受对应物品（每槽 1 个）：电极 `arc_electrodes`、掩膜 `etch_masks`、刀具 `cutting_tools`。

## 机器一览

| 机器 | 输入格 | 专属槽 | 外部要求 | 核心机制 |
|---|---|---|---|---|
| <ItemLink id="arc_furnace" /> 电弧炉 | 3×3（9 并行） | 左侧 1×3 电极槽（石墨 / 钨 / 稀土合金电极） | 顶部物品容器（烧结）或顶部储罐（熔融） | 温度场：电极上限取最高、升温速率与 HP 需求求和 |
| <ItemLink id="cutter" /> 切割机 | 3×3（9 并行） | 左右各 1 刀具槽（钢 / 硬质合金 / 稀土合金刀具） | 顶部物品容器 + 底部储罐 | 两侧刀具都装才工作；配方按刻连续耗液 |
| <ItemLink id="etcher" /> 蚀刻仪 | 3×3（中心为掩膜，其余 8 格并行） | 中心掩膜槽（标准 / 高分 / 多层掩膜） | 顶部物品容器 + 底部储罐 | 掩膜非空才工作；配方按刻连续耗液 |
| <ItemLink id="assembler" /> 装配机 | 4×4（16 格，无并行） | 无 | 顶部物品容器；配方带流体时才需底部储罐 | 等压分组（0–999），类似热室；流体整批消耗 |

## 专属物品

| 类别 | 物品 | 等级 / 属性 |
|---|---|---|
| 电极 | <ItemLink id="graphite_electrode" /> 石墨电极（现有物品） | 温度上限 1800℃ / 升温 +4℃/t / HP 需求 64 |
| 电极 | <ItemLink id="tungsten_electrode" /> 钨电极 | 温度上限 2400℃ / 升温 +7℃/t / HP 需求 128 |
| 电极 | <ItemLink id="rare_earth_alloy_electrode" /> 稀土合金电极 | 温度上限 3000℃ / 升温 +10℃/t / HP 需求 256 |
| 掩膜 | <ItemLink id="standard_mask" /> 标准掩膜 / <ItemLink id="high_resolution_mask" /> 高分掩膜 / <ItemLink id="multilayer_mask" /> 多层掩膜 | 等级 1 / 2 / 3（后续配方可按等级或物品 id 限定） |
| 刀具 | <ItemLink id="steel_cutting_tool" /> 钢刀具 / <ItemLink id="carbide_cutting_tool" /> 硬质合金刀具 / <ItemLink id="rare_earth_alloy_cutting_tool" /> 稀土合金刀具 | 等级 1 / 2 / 3（后续配方可按等级或物品 id 限定） |

## 电弧炉

- 左侧 1×3 电极槽只能放入 `arc_electrodes` 标签内的物品，至少装 1 个；任意其他物品无法放入。电极属性见上表。
- **温度**：上限取已装电极最高值，升温速率与 HP 需求求和；网络热流率足够时每 tick 升温，停能 / 超载 / HP 不足时自然降温。
- 工作槽按配方 `temperature_draw` 每 tick 减温；温度低于配方要求时该槽不工作并重置进度，所以持续运行要求升温速率大于活跃槽的减温合计。
- **双模式**：顶部是物品容器（箱子 / 木桶 / 其他模组容器）走**烧结模式**，只跑物品输出配方；顶部是本模组储罐走**熔融模式**，只跑流体输出配方。

## 切割机

- 左右两个刀具槽都只能放入 `cutting_tools` 标签内的刀具（每槽 1 个），两侧都装齐才工作。
- 顶部必须有物品容器、底部必须有本模组储罐。
- 配方若需要流体，按活跃槽合计每 tick 从底部储罐连续抽取；流体不足 / 种类不对 / 量不够时，耗液槽进度**归零重新计算**。

## 蚀刻仪

- 3×3 最中心（索引 4）是掩膜专属槽，只接受 `etch_masks` 标签内的掩膜，其余 8 格可并行；掩膜槽为空或不是掩膜时不工作。
- 顶部必须有物品容器、底部必须有本模组储罐；掩膜与流体按刻连续消耗规则同切割机（缺液进度归零）。
- 配方可指定所需掩膜物品；未指定时任意非空掩膜均可工作。

## 装配机

- 4×4 共 16 格无序原料、单工位（无并行），适合 n 出 1 的配方。
- **等压**：默认 0，可用**蹲下 + 剪刀右键**打开输入界面设置（0–999）；只匹配等压相同的配方组，避免配方串配。
- 顶部必须有物品容器；配方带流体需求时才要求底部储罐，流体在配方完成时整批消耗。

## 配方数据层

- 工艺机配方目录为 `data/<namespace>/recipe_data/process/*.json`（`type: "process"`），支持电弧炉 / 切割机 / 蚀刻仪 / 装配机四种机种与 `needed_mod` 条件。
- 当前版本该目录**没有内置配方条目**，机器处于待配方状态；后续只需补数据包 JSON 即可。
