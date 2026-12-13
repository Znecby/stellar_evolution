---
navigation:
  parent: reference/reference-index.md
  title: Fuel table
  icon: ethanol_bucket
  position: 6
---
# Fuel table

Values come from `EngineFuels`; the complete JEI categories: Burning Engine (solid / liquid), Industrial Combustion Engine, Combined-Cycle Gas Turbine, Aerospace Rocket Engine.

## Grades and machines

| Grade | Who burns it | Notes |
|---|---|---|
| LOW | Burning Engine (liquid mode) | Early liquid fuels (acetone, creosote); the Industrial Combustion Engine does not take LOW |
| MEDIUM | Burning Engine (liquid) / Industrial Combustion Engine | Ethanol, gasoline, turpentine |
| HIGH | Burning Engine (liquid) / Industrial Combustion Engine | Diesel, high-cetane diesel, high-octane gasoline, leaded gasoline, dimethyl ether, nitrobenzene |
| GAS | Combined-Cycle Gas Turbine | Biogas, syngas, coke oven gas, producer gas, SNG, petroleum gas |
| AERO | Combined-Cycle Gas Turbine | Kerosene, aviation kerosene, synthetic jet fuel |
| ROCKET | Aerospace Rocket Engine | The fuel carries its own oxidizer and works in vacuum |

**Note**: Methanol and naphthalene have left the fuel table and are chemical feedstocks only; do not pour them into engines.

## Liquid / gas fuel values

| Fuel | Grade | t/mB | DP | HP/t | Quality |
|---|---|---:|---:|---:|---:|
| Acetone | LOW | 160 | 5 120 | 1 280 | 0.70 |
| Creosote | LOW | 120 | 4 608 | 1 152 | 0.55 |
| Biogas | GAS | 200 | 5 120 | 1 280 | 0.60 |
| Ethanol | MEDIUM | 200 | 6 144 | 1 536 | 0.90 |
| Biodiesel | HIGH | 400 | 10 240 | 2 560 | 1.10 |
| Kerosene | AERO | 240 | 7 168 | 1 792 | 1.00 |
| Diesel | HIGH | 320 | 9 216 | 2 048 | 1.20 |
| High-cetane diesel | HIGH | 420 | 12 288 | 3 072 | 1.30 |
| High-octane gasoline | HIGH | 380 | 11 520 | 2 880 | 1.25 |
| Leaded gasoline | HIGH | 400 | 12 800 | 3 200 | 1.32 |
| Aviation kerosene | AERO | 340 | 10 240 | 2 560 | 1.15 |
| Petroleum gas | GAS | 140 | 7 168 | 1 792 | 0.85 |
| Rocket fuel | ROCKET | 500 | 16 384 | 4 096 | 1.20 |
| Gasoline | MEDIUM | 260 | 7 168 | 1 792 | 0.95 |
| Methalox | ROCKET | 560 | 18 432 | 4 608 | 1.25 |
| Hypergolic fuel | ROCKET | 640 | 20 480 | 5 120 | 1.35 |
| Syngas | GAS | 120 | 6 144 | 1 536 | 0.70 |
| Clean syngas | GAS | 160 | 7 168 | 1 792 | 0.90 |
| Producer gas | GAS | 110 | 4 608 | 1 152 | 0.55 |
| Coke oven gas | GAS | 180 | 7 680 | 1 920 | 0.95 |
| Synthetic natural gas (SNG) | GAS | 240 | 8 704 | 2 176 | 1.10 |
| Synthetic jet fuel | AERO | 360 | 11 264 | 2 816 | 1.20 |
| Turpentine | MEDIUM | 280 | 8 704 | 2 176 | 0.92 |
| Dimethyl ether | HIGH | 210 | 9 216 | 2 304 | 1.15 |
| Nitrobenzene | HIGH | 360 | 11 264 | 2 816 | 1.22 |
| Turpentine-nitric acid | ROCKET | 520 | 17 408 | 4 352 | 1.22 |
| Ethanol-LOX | ROCKET | 540 | 18 432 | 4 608 | 1.24 |
| Nitrobenzene monopropellant | ROCKET | 550 | 18 944 | 4 736 | 1.26 |
| Aluminized kerosene | ROCKET | 560 | 18 944 | 4 736 | 1.28 |
| Furfuryl alcohol-nitric acid | ROCKET | 580 | 19 456 | 4 864 | 1.30 |

## Solid fuels

The Burning Engine in solid mode burns vanilla furnace fuels; the Heat Engine uses the same table, but the Heat Engine loses 1 point every 10t and the Burning Engine every 20t. See JEI "Burning Engine (Solid Mode)" for the exact point values.

## Related

- [Heat Engine](../machines/generators/heat-engine.md)
- [Burning Engine](../machines/generators/burning-engine.md)
- [Industrial Combustion Engine](../machines/generators/industrial-combustion-engine.md)
- [Combined-Cycle Gas Turbine](../machines/generators/combined-cycle-gas-turbine.md)
- [Aerospace Rocket Engine](../machines/generators/aerospace-rocket-engine.md)
