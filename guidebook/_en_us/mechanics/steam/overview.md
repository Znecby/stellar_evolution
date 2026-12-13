---
navigation:
  parent: mechanics/steam/steam-index.md
  title: Basic concepts
  icon: pressure_pipe
  position: 1
item_ids:
  - stellar_evolution:pressure_pipe
---
# Basic concepts

The steam network carries a set of **data**, not fluid:

| Field | Unit | Meaning |
|---|---|---|
| Amount | mB/t | How much steam per tick |
| Temperature | ℃ | Determines the steam grade |
| Pressure | bar | Determines the Steam Turbine Unit's max RPM and DP multiplier |

## Endpoints

| Endpoint | Role | Example |
|---|---|---|
| <ItemLink id="fission_reactor" /> | Generator | Writes steam data into pressure pipes |
| <ItemLink id="steam_turbine_unit" /> | Consumer | Takes steam and converts it into thermal pressure |
| <ItemLink id="muon_fusion" /> | Generator | The fusion instrument also feeds steam into pressure pipes |
| <ItemLink id="combined_cycle_gas_turbine" /> | Generator | Water from copper grates; produces 8 000 mB/t of steam at 300℃ and 30 bar |

## Two hard rules

1. **Only pressure pipes can carry steam.** Copper pipes, mechanical pipes and beam pipes never carry steam.
2. **Reactors do not pump steam into tanks.** Steam fluid exists only for JEI display; the actual energy travels through pressure pipes.

## Next

- [Connection rules](connections.md)
- [Steam grades](grades.md)
- [Reactor → Steam Turbine Unit](reactor-to-turbine.md)
