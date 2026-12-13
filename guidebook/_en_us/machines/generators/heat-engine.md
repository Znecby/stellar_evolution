---
navigation:
  parent: machines/machines-index.md
  title: Heat Engine
  icon: heat_engine
  position: 1
categories:
  - machines
item_ids:
  - stellar_evolution:heat_engine
---
# Heat Engine

The earliest thermal pressure generator you get: **1024 DP / 128 HP/t**.

<BlockImage id="heat_engine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:heat_engine" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="-1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:west="true" p:east="true" />
  <Block id="minecraft:copper_block" x="2" y="0" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 -1 0" max="1 0 1">Fuel goes into the container below</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="3 1 1">Copper block / copper pipe connects the network</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Usage

- Put an **item container** (chest / barrel, etc.) directly below and fill it with any furnace fuel (coal, charcoal, wooden planks, etc.).
- **A lit furnace below is no longer required**; the old wording is obsolete.
- With fuel → the rotor spins and it outputs **1024 DP / 128 HP/t**; when the fuel runs out → it stops.
- The fuel pool holds 800 points; **1 point is consumed every 10t**, so the same fuel lasts only half as long as in the burning engine.

## Fuel intake

- Fuel is taken only when **the whole portion fits**, so it never swallows a whole lump of coal just because 1 point is missing.
- 1 point = 20t of burn time; one coal is usually 80 points.

## Crafting table recipe

<RecipeFor id="heat_engine" />

## Notes

- It supplies only 128 HP/t; running several in parallel only adds capacity, not speed (the heat flow rate takes the maximum).
- To go faster, switch to the [Burning Engine](burning-engine.md) or the [Steam Turbine Unit](steam-turbine.md).
