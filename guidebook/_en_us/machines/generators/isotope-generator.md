---
navigation:
  parent: machines/machines-index.md
  title: Radioisotope Generator
  icon: isotope_generator
  position: 4
categories:
  - machines
item_ids:
  - stellar_evolution:isotope_generator
  - stellar_evolution:high_power_isotope_generator
---
# Radioisotope Generator

The long-term low-power outlet for fission waste: it burns no fuel and needs no tick.

| Model | Capacity DP | Heat flow rate HP/t | Source |
|---|---|---|---|
| Standard | 512 | 64 | Strontium-90 / Plutonium-238 |
| High-Power | 2 048 | 256 | Curium-244 |

## Usage

- Made from isotopes in the [hot chamber](../industry/hot-chamber.md).
- It outputs continuously once placed; no fuel or cooling is needed.
- Its role is "small / backup power far from the main base"; it is still weaker than the burning engine.

## Notes

- Several radioisotope generators likewise follow "capacities add up, heat flow rate takes the maximum".
- The high-power model matches the burning engine in capacity, but its heat flow rate is only 256 HP/t.
