---
navigation:
  parent: machines/machines-index.md
  title: Single-block processing machines
  icon: crusher
  position: 5
categories:
  - machines
item_ids:
  - stellar_evolution:crusher
  - stellar_evolution:die_press
  - stellar_evolution:rolling_mill
  - stellar_evolution:steel_furnace
  - stellar_evolution:stone_generator
---
# Single-block processing machines

The crusher / die press / rolling mill / steel furnace / stone generator share one **single-block** framework: right-click to open a 3×3 input bin, products go into the **container directly above**, machine pipes are not used, and only thermal pressure is consumed.

<BlockImage id="crusher" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:crusher" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:west="true" p:east="true" />
  <Block id="minecraft:copper_block" x="2" y="0" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 1 0" max="1 2 1">Output container</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="1 0 0" max="3 1 1">Copper pipe on any face</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Common rules

- **Single block**, not 2×2×2; right-click to open the machine's internal 3×3 bin.
- The internal 3×3 is the **input**; every slot is processed once per cycle, up to **9 in parallel**.
- **The block directly above must be a container**; no container / it does not fit → the whole machine sits at "waiting for space" and consumes no ingredients.
- **Thermal pressure**: thermal resistance 2, base 64 HP/t; a higher heat flow rate is faster. Full-speed cap = 64 × each machine's cycle: crusher 15,360, die press 20,480, rolling mill 17,920, steel furnace 12,800, stone generator 12,800 HP/t.
- **Any face touching copper pipes or a copper block** connects it; **no machine pipes** — ingredients enter the machine from the GUI or an item capability.
- See JEI for recipes; the machine also plays an animation.

## The five machines

| Machine | Cycle | Recipe source |
|---|---|---|
| <ItemLink id="crusher" /> | 240t | Built-in crushing table: ore → raw ore, raw ore → dust, stone chain, etc.; coal / charcoal → Coal Dust / Charcoal Dust (1 in, 1 out) |
| <ItemLink id="die_press" /> | 320t | Built-in die press table: with a mold installed, ingot → plate / rod / gear (see below) |
| <ItemLink id="rolling_mill" /> | 280t | Built-in rolling table: copper / gold / tungsten / lead / 6 alloy ingots → wire ×8 |
| <ItemLink id="steel_furnace" /> | 200t | **Vanilla smelting recipes**, 9 slots in parallel; the JEI furnace page uses the steel furnace as catalyst |
| <ItemLink id="stone_generator" /> | 200t | Built-in stone-growing table: matching stone (non-consumed catalyst) → same stone ×1; needs adjacent water + lava sources |

## Die press and molds

Compared with the other four, the die press GUI has one extra **mold slot** (top-left of the 3×3 first row); it holds exactly 1 mold and **does not consume** it:

| Mold | Recipe |
|---|---|
| <ItemLink id="plate_mold" /> | Ingot ×1 → plate ×1 |
| <ItemLink id="rod_mold" /> | Ingot ×2 → rod ×2 |
| <ItemLink id="gear_mold" /> | Ingot ×2 → gear ×1 (copper / steel / tungsten / lead / 6 alloys) |

- Plate coverage: copper / iron / gold / netherite / tungsten / lead / steel / 6 alloys / rare earth alloy.
- Rod coverage: copper / netherite / tungsten / lead / steel / 6 alloys / rare earth alloy.
- Molds are made in a **stonecutter** as **1 steel plate → 1** (the vanilla stonecutter always consumes exactly 1 input).
- With an empty mold slot the die press does not run; hovering over the empty slot shows a hint about which molds fit.

## Steel furnace

- Put burnables in the 3×3 bin; it smelts all 9 slots at once with vanilla furnace recipes.
- Products go into the container directly above; without a container it does not run.
- Survival recipe: steel plate ×3 + steel plate / blast furnace / steel plate + copper rod / copper frame / copper rod (see JEI).

## Crusher and coal chemistry

- **Coal → Coal Dust ×1**, **charcoal → Charcoal Dust ×1** (1 in, 1 out, no gain and no loss).
- Coal Water Slurry, coal gasification, activated carbon and charcoal air gasification now take dust; the coke oven still takes whole coal / logs.

## Sand, clay and quartz dust

- Crusher: **sand ×2 → Quartz Dust ×3**; **clay block ×1 → clay ball ×4**.
- Slurry mixer: **sand ×1 + water 1,000 mB → mud ×1**; **mud ×1 + water 1,000 mB → clay block ×1**.
- Decomposer (clay electrolysis): **clay ball ×16 → Sodium Dust ×2 + Lithium Dust ×1 + Alumina ×5 + Silicon Dust ×6 + water 2,000 mB** (1,600t, thermophilic band and heat flow rate ≥ 2,048 HP/t; see the [bio-processing line](../../example-setups/bio-line.md)).

## Stone generator

- Put the matching stone in the 3×3 bin as a **non-consumed catalyst**; every slot produces 1 stone of the same type per cycle, up to 9 in parallel.
- Products go into the container directly above; it does not run without a container.
- Thermal pressure: thermal resistance 2, base 64 HP/t, cycle 200t, full-speed cap 12,800 HP/t.
- Among the 6 blocks adjacent to the machine (touching any face), there must be **at least one source block of each required fluid** (flowing water / lava does not count, and fluids are not consumed); the default is water and lava.
- Missing fluids stop the machine; Jade shows "Missing adjacent fluid source".
- Built-in 12 vanilla natural stones: stone / cobblestone / granite / diorite / andesite / deepslate / cobbled_deepslate / tuff / calcite / basalt / blackstone / end_stone.
- Datapack authors can declare 1–2 **distinct** fluid ids with the `fluids` field in the machine recipe JSON (omitted = water + lava; writing `fluids` on other machine types is a parse error).

## Crafting table recipes

<RecipeFor id="crusher" />
<RecipeFor id="die_press" />
<RecipeFor id="rolling_mill" />
<RecipeFor id="steel_furnace" />
<RecipeFor id="stone_generator" />

## Welding machine

Although the welding machine is also a single block, it adds the special rules "fixed order + tank below + container above"; see [welding machine](welding-machine.md).
