---
navigation:
  parent: mechanics/steam/steam-index.md
  title: Troubleshooting
  icon: minecraft:redstone_torch
  position: 5
---
# Troubleshooting

| Symptom | Common cause | Fix |
|---|---|---|
| Reactor says "Cannot output steam" | No pressure pipe on the machine's bottom row | Attach a pressure pipe at the bottom row / directly below |
| Pressure pipe at the end sprays white steam | No Steam Turbine Unit in the network | Attach a Steam Turbine Unit, or cut the pipe first |
| Steam Turbine Unit does not spin | Not enough steam / temperature / pressure | Check the Jade steam bar and grade |
| Steam Turbine Unit speed will not rise | Pressure grade too low | Raise reactor power / switch to MOX / use ultra-supercritical steam |
| Steam Turbine Unit at 0 RPM but the network has steam | Demand not allocated / pipe not connected | Check bottom-row attachment and shears cuts |
| Fission reactor temperature out of control | No water / no fuel / no cooling | See [Fission reactor](../../machines/fission/fission-reactor.md) |

## Jade

Pressure pipes and the Steam Turbine Unit show the steam bar, grade, RPM, steam consumption and status. Check Jade first, then use `/se thermal` to see the Steam Turbine Unit's DP / HP as a generator.
