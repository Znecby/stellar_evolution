---
navigation:
  parent: machines/machines-index.md
  title: Mining Drill
  icon: mining_drill
  position: 40
categories:
  - machines
item_ids:
  - stellar_evolution:mining_drill
  - stellar_evolution:drill_bit
---
# Mining Drill

A thermal pressure consumer that mines layer by layer downward starting directly below the machine; the products go into the **container directly above**.

<BlockImage id="mining_drill" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:mining_drill" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="1" z="0" />
  <Block id="minecraft:copper_block" x="1" y="0" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 1 0" max="1 2 1">Output container</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="1 0 0" max="2 1 1">Copper block power</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Numbers

| Mode | Baseline | 5×5 / 3×3 occupancy | Cycle | Full-speed cap |
|---|---|---|---|---|
| Area Mining | 256 HP/t, thermal resistance 4 (linear) | 5×5 = 1 024 DP | 200t × (N/5)² | 1 024 HP/t (4×) |
| Silk Mining | 2 048 HP/t, thermal resistance 8 (3×3; halved for 1×1) | 3×3 = 16 384 DP | 260t × N/3 | 4× the baseline of that range |

- It stops at the bottom of the world; each layer's products go into the container directly above.

## Two modes

| Mode | Range | Behavior |
|---|---|---|
| Area Mining | N×N blocks (5–63, odd) | Mines everything breakable, non-fluid, without a block entity, dropping as if mined with an unenchanted netherite pickaxe |
| Silk Mining | N×N chunks (1–15, odd) | Mines only the `c:ores` tag + ancient debris / glowstone and the like, dropping the block itself, and backfills the hole with cobblestone |

## Recipe

- The machine itself is made at a **crafting table**: sensor / copper frame / sensor + **rugged tungsten welding plate** / electric motor / **rugged tungsten welding plate** + **rugged tungsten welding plate** / drill bit / **rugged tungsten welding plate**.
- The **drill bit** is made in the hot chamber: tungsten-copper hard alloy plate ×4 + rod ×6 + steel gear ×4, 350t.
- The hot chamber recipe for the whole mining drill has been removed; only the crafting table recipe remains.

<RecipeFor id="mining_drill" />

## Notes

- No container directly above → it stops and waits.
- Mode / range / current layer Y are saved; progress is not saved, so re-entering the world rescans the current layer.
- Copper pipes or copper blocks both connect it to the thermal pressure network; it is not a large machine, so no machine pipes.
