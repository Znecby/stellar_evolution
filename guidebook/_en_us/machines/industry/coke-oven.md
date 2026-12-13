---
navigation:
  parent: machines/machines-index.md
  title: Coke Oven
  icon: coke_oven_controller
  position: 45
categories:
  - machines
item_ids:
  - stellar_evolution:coke_oven_controller
---
# Coke Oven

A 3×3×4 brick multiblock: **oxygen-free dry distillation** of coal / logs, producing coke / charcoal, tar and gas at the same time.

<BlockImage id="coke_oven_controller" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="minecraft:bricks" x="0" y="0" z="0" />
  <Block id="minecraft:bricks" x="1" y="0" z="0" />
  <Block id="minecraft:bricks" x="2" y="0" z="0" />
  <Block id="minecraft:bricks" x="0" y="0" z="1" />
  <Block id="minecraft:bricks" x="1" y="0" z="1" />
  <Block id="minecraft:bricks" x="2" y="0" z="1" />
  <Block id="minecraft:bricks" x="0" y="0" z="2" />
  <Block id="minecraft:bricks" x="1" y="0" z="2" />
  <Block id="minecraft:bricks" x="2" y="0" z="2" />
  <Block id="minecraft:bricks" x="0" y="1" z="0" />
  <Block id="stellar_evolution:coke_oven_controller" x="1" y="1" z="0" />
  <Block id="minecraft:bricks" x="2" y="1" z="0" />
  <Block id="stellar_evolution:machine_logistics_hatch" x="0" y="1" z="1" />
  <Block id="stellar_evolution:machine_logistics_hatch" x="2" y="1" z="1" />
  <Block id="stellar_evolution:machine_logistics_hatch" x="1" y="1" z="2" />
  <Block id="minecraft:bricks" x="0" y="1" z="2" />
  <Block id="minecraft:bricks" x="2" y="1" z="2" />
  <Block id="minecraft:bricks" x="0" y="2" z="0" />
  <Block id="minecraft:bricks" x="1" y="2" z="0" />
  <Block id="minecraft:bricks" x="2" y="2" z="0" />
  <Block id="minecraft:bricks" x="0" y="2" z="1" />
  <Block id="minecraft:bricks" x="2" y="2" z="1" />
  <Block id="minecraft:bricks" x="0" y="2" z="2" />
  <Block id="minecraft:bricks" x="1" y="2" z="2" />
  <Block id="minecraft:bricks" x="2" y="2" z="2" />
  <Block id="minecraft:brick_slab" x="0" y="3" z="0" />
  <Block id="minecraft:brick_slab" x="1" y="3" z="0" />
  <Block id="minecraft:brick_slab" x="2" y="3" z="0" />
  <Block id="minecraft:brick_slab" x="0" y="3" z="1" />
  <Block id="minecraft:brick_slab" x="2" y="3" z="1" />
  <Block id="minecraft:brick_slab" x="0" y="3" z="2" />
  <Block id="minecraft:brick_slab" x="1" y="3" z="2" />
  <Block id="minecraft:brick_slab" x="2" y="3" z="2" />
  <BoxAnnotation color="#ee3333" min="1 1 0" max="2 2 1">Controller</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="0 1 1" max="1 2 2">Logistics hatch</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="1 3 1" max="2 4 2">Chimney opening</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Structure

- **3×3×4**: 3 layers of vanilla red bricks + a top rim of brick slabs.
- The 3×3 center is hollow; the center of the top face and the center of the slab layer are also left open, forming a straight chimney opening.
- Put the controller in the **exact center** of one side; the exact centers of the other three sides are **machine logistics hatches**.
- Bricks / slabs are supplied by the player; the controller is made in the hot chamber, see the JEI "Hot Chamber" category for the recipe.
- <ItemLink id="multiblock_builder" /> supports this structure: sneak + right-click the controller to fill it in automatically.
- **Formed appearance**: once formed, the logistics hatch base changes from a **block of stainless steel** to **bricks** (following the controller casing); when the structure becomes invalid it reverts to stainless steel automatically.

## Heat and logistics

- The controller is **not** a thermal pressure member; heat is relayed to the network by the three **logistics hatches**.
- A copper block or **bottom-row copper pipes** touching a logistics hatch connects it to the thermal pressure network.
- Machine pipes connect only to the **front face** of a logistics hatch (the copper block overlay); the whole machine uses the large machine logistics framework, not the 2×2×2 machine pipe setup.
- Up to 8 items advance at the same time; thermal resistance 4, baseline 320 HP/t, cycle 400t.

## Recipes

| Input | Output |
|---|---|
| Coal ×4 | Coke ×2 + Coal Tar 500 mB + Coke Oven Gas 800 mB |
| Logs ×4 (`logs_that_burn`) | Charcoal ×3 + Wood Tar 300 + Wood Vinegar 500 + Turpentine 200 |

- Either coal or logs works; logs do not include fungus stems.
- Recipes and the downstream branches: [Chemistry overview](../../reference/chemistry.md).

## Notes

- Missing bricks / slabs / logistics hatches → not formed, the controller does not work.
- All three logistics hatches can supply heat, but only the ledger with the largest capacity is used.
- Coke oven gas can be burned directly in the [combined-cycle gas turbine](../generators/combined-cycle-gas-turbine.md).
