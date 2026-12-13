---
navigation:
  parent: machines/machines-index.md
  title: Industrial Combustion Engine
  icon: industrial_combustion_engine
  position: 6
categories:
  - machines
item_ids:
  - stellar_evolution:industrial_combustion_engine
---
# Industrial Combustion Engine

A 2×2×2 large thermal pressure generator: **medium HP / high DP**, it burns only MEDIUM / HIGH liquid fuels (LOW is left to the early burning engine) and can be boosted with oxygen.

<BlockImage id="industrial_combustion_engine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:industrial_combustion_engine" x="0" y="0" z="0" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="1" y="0" z="0" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="0" y="1" z="0" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="1" y="1" z="0" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="0" y="0" z="1" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="1" y="0" z="1" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="0" y="1" z="1" />
  <Block id="stellar_evolution:industrial_combustion_engine_shell" x="1" y="1" z="1" />
  <Block id="stellar_evolution:copper_tank" x="3" y="0" z="0" />
  <Block id="stellar_evolution:copper_tank" x="0" y="0" z="3" />
  <Block id="stellar_evolution:copper_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" />
  <Block id="minecraft:copper_block" x="1" y="-1" z="0" />
  <BoxAnnotation color="#82CD5C" min="3 0 0" max="4 1 1">Fuel tank</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="0 0 3" max="1 1 4">Oxygen tank</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="0 -1 0" max="2 0 1">Copper pipe output</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Numbers

| Item | Value |
|---|---|
| Max DP | 32 000 |
| Max HP/t | 4 000 |
| Output | `DP = 32 000 × (0.6 + 0.4 × speed)`; `HP = 4 000 × speed` |
| Fuel | MEDIUM / HIGH, 1 mB/t (no LOW) |
| Oxygen | 2 mB/t; speed cap 1.25, HP ×1.25, DP ×1.15 |
| Spool-up | 0 → 1.0 in about 10 s; speed drops by 0.02/t when fuel runs out |
| Atmosphere | Cannot burn in a vacuum dimension |

## Where the fuel comes from

- An **input tank** adjacent on any of the six faces, or an input tank on the machine pipe network.
- Fuel and oxygen can be in different tanks; the machine picks the usable fuel by grade.
- Recipes / fuel numbers: [fuel table](../../reference/fuels.md) and the JEI "Industrial Combustion Engine" category.

## Notes

- There is no internal tank; the tank must touch the machine or be connected to the same input pipe network.
- Oxygen is not required, but adding it raises the output noticeably.
- In vacuum dimensions such as the Moon it stops completely.
