---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Generators
  icon: heat_engine
  position: 4
---
# Generators

| Generator | Capacity DP | Heat flow rate HP/t | Condition |
|---|---|---|---|
| <ItemLink id="heat_engine" /> | 1024 | 128 | furnace fuel in the container directly below |
| <ItemLink id="burning_engine" /> solid | 4096 | 512 | item container directly below |
| <ItemLink id="burning_engine" /> liquid | 5120–12800 | 1280–3200 | tank directly below |
| <ItemLink id="industrial_combustion_engine" /> | up to 32,000 (full speed) | up to 4,000 | MEDIUM / HIGH; oxygen boosting |
| <ItemLink id="combined_cycle_gas_turbine" /> | 20,000 | up to 8,000 | GAS / AERO; oxygen + water for steam |
| <ItemLink id="aerospace_rocket_engine" /> | up to 26,000 | up to 7,000 | ROCKET; the fuel carries its own oxidizer, usable in vacuum |
| <ItemLink id="steam_turbine_unit" /> | RPM × 64 × pressure multiplier | RPM × 2 | speed > 100 RPM |
| <ItemLink id="creative_pressure" /> | Very large | Adjustable | For debugging |

## Heat Engine

Put an item container directly below and insert any furnace fuel; **a lit furnace is no longer required**. Fuel pool 800 points, 1 point every 10t, and the same fuel burns for half as long as in the burning engine.

## Burning Engine

Two modes:

- Item container directly below → solid 4096 DP / 512 HP/t.
- Tank directly below → liquid fuel, 5120–12800 DP / 1280–3200 HP/t according to the `EngineFuels` table; only LOW / MEDIUM / HIGH are accepted, GAS / AERO / ROCKET are not burned.

For specific fuels and values see the [fuel table](../../reference/fuels.md) and JEI / Jade.

## The three large generator units

- **Industrial Combustion Engine**: MEDIUM / HIGH piston fuels, 1 mB/t (LOW only feeds the burning engine); oxygen at 2 mB/t for boosting (HP ×1.25, DP ×1.15); 10 s spin-up, stops in vacuum.
- **Combined Cycle Gas Turbine**: GAS / AERO, 2 mB/t; oxygen 4 mB/t (HP +10%); copper grate water supply 8,000 mB/t → 8,000 mB/t, 300℃, 30 bar steam; about 33 s spin-up, stops in vacuum.
- **Aerospace Rocket Engine**: ROCKET grade, 4 mB/t; the fuel carries its own oxidizer, so no oxygen intake; about 1 s to build chamber pressure, usable in vacuum; the 8-block exhaust plume is dangerous.

Full fuel values are in the [fuel table](../../reference/fuels.md); each unit's details are on its own page.

## Steam Turbine Unit

Burns no fuel: it eats steam from the steam network and converts rotor speed into DP / HP. See the [steam network](../steam/steam-index.md) and the [steam turbine unit](../../machines/generators/steam-turbine.md).

## Aggregation rules

- Capacity: **summed** across all generators.
- Heat flow rate: the **maximum** value, not stacked.

So "place a few more heat engines" only adds capacity and never makes the network faster; to speed it up you need a generator with a higher HP/t.
