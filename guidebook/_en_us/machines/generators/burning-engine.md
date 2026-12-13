---
navigation:
  parent: machines/machines-index.md
  title: Burning Engine
  icon: burning_engine
  position: 2
categories:
  - machines
item_ids:
  - stellar_evolution:burning_engine
---
# Burning Engine

The mid-game workhorse generator, dual-mode:

| Mode | Output | Fuel source |
|---|---|---|
| Solid | **4096 DP / 512 HP/t** | Any furnace fuel in the item container below |
| Liquid | **5120–12800 DP / 1280–3200 HP/t** | Fluid fuel in the tank below |

<BlockImage id="burning_engine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:burning_engine" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="-1" z="0" />
  <Block id="stellar_evolution:burning_engine" x="3" y="0" z="0" />
  <Block id="stellar_evolution:copper_tank" x="3" y="-1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:west="true" p:east="true" />
  <BoxAnnotation color="#82CD5C" min="0 -1 0" max="1 0 1">Solid: container below</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="3 -1 0" max="4 0 1">Liquid: tank below</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Switching modes

- An **item container** directly below → solid mode, fuel taken according to the vanilla furnace fuel table.
- A **tank** directly below → liquid mode, piston fuel taken from the `EngineFuels` table: acetone, creosote, ethanol, gasoline, biodiesel, diesel, high-cetane diesel, high-octane gasoline, leaded gasoline, turpentine, dimethyl ether, nitrobenzene. Full numbers in the [fuel table](../../reference/fuels.md).
- Biogas / petroleum gas / syngas / coke oven gas / kerosene / aviation kerosene / synthetic jet fuel / rocket fuel are gas- or rocket-grade, and the **burning engine does not burn them**.
- Butanol / methanol / naphthalene have been removed from the fuel table and serve only as chemical intermediates.
- Anything else / nothing → it stops.

## Fuel pool

- Solid pool 1600 points; **1 point is consumed every 20t** (1 point = 20t).
- In liquid mode the fuel table determines the per-cycle duration and output, and each cycle always consumes 1 mB.
- Fuel is likewise taken only when the whole portion fits, so no half portion is wasted.

## Obtaining in survival

The crafting table recipe has been removed; it is now made in the **hot chamber**: copper frame ×1 + piston assembly ×6 + capacitor ×8 + bearing ×1, 800t.

## Notes

- The solid 512 HP/t is the mid-game watershed: one engine alone already pushes many large machines to 4× overclock; but it is still far from full overclock on the bio-processor (128 baseline × 200t recipe = 25,600 HP/t, 1t per item).
- Liquid mode is clearly stronger than solid, so prioritize liquid in the late game.
- The next tier up is the [Steam Turbine Unit](steam-turbine.md).
