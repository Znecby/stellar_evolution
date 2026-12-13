---
navigation:
  parent: machines/machines-index.md
  title: Tank
  icon: copper_tank
  position: 43
categories:
  - machines
item_ids:
  - stellar_evolution:copper_tank
  - stellar_evolution:steel_tank
  - stellar_evolution:hardened_tank
---
# Tank

The three tank tiers share the same merging / storage logic and differ only in per-cell capacity and appearance: **Copper Tank / Steel Tank / Hardened Tank**.

<BlockImage id="copper_tank" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:copper_tank" x="0" y="0" z="0" />
  <Block id="stellar_evolution:steel_tank" x="2" y="0" z="0" />
  <Block id="stellar_evolution:hardened_tank" x="4" y="0" z="0" />
  <BoxAnnotation color="#5CA7CD" min="0 0 0" max="1 1 1">Copper: 8 buckets/cell</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="2 0 0" max="3 1 1">Steel: 32 buckets/cell</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="4 0 0" max="5 1 1">Hardened: 128 buckets/cell</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Three tiers

| Tier | id | Per-cell capacity | 3×3×32 max capacity | Crafting table recipe |
|---|---|---|---|---|
| Copper Tank | `copper_tank` | 8 buckets (8 000 mB) | 2 304 buckets | Copper Plate ×4 + Glass ×4 |
| Steel Tank | `steel_tank` | 32 buckets (32 000 mB) | 9 216 buckets | Steel Plate ×4 + Glass ×4 |
| Hardened Tank | `hardened_tank` | 128 buckets (128 000 mB) | 36 864 buckets | Tungsten-Copper Hard Alloy Plate ×4 + Glass ×4 |

- Tiers **never merge with each other**: a copper tank next to a steel tank is still two separate tanks.
- A cell stops accepting fluid once full; while it holds fluid you can see the level through the glass.
- No GUI: right-click with a fluid bucket to pour it in, right-click with an empty bucket to take out one bucket.

## Merging

- Only **1×1** and **3×3** square footprints merge; **2×2 does not merge**.
- Vertically they can stack **1–32 layers**.
- Capacity = number of cells × per-cell capacity of that tier; the controller is the cell at the minimum corner, and the parts feed their fluid into the controller.
- In a 3×3, the four corners and the center are metal plates, and only the middle cell of each of the four edges has a window; the top / bottom caps exist only on the topmost / bottommost layer.
- Breaking any cell recalculates automatically; after shrinking, the part above the new capacity is discarded.

## Logistics

- <ItemLink id="machine_pipe" /> can connect to **any face**.
- **Copper pipes do not connect to tanks**: tanks do not join the thermal pressure network, and fluid logistics go through machine pipes or third-party fluid pipes.
- Third-party fluid pipes (NeoForge fluid capability) are supported.

## Crafting table recipes

<RecipeFor id="copper_tank" />
<RecipeFor id="steel_tank" />
<RecipeFor id="hardened_tank" />

## Notes

- The old `stellar_evolution:tank` has been renamed to `copper_tank`; old tanks in existing saves turn into air and must be placed again.
