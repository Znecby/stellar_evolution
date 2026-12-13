---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Troubleshooting
  icon: minecraft:redstone_torch
  position: 6
---
# Troubleshooting

| Symptom | Common cause | Fix |
|---|---|---|
| Jade does not show the three thermal pressure lines | The block is not really connected to the network | Check that copper pipes / copper blocks / generators are connected |
| Large machine shows 0 / 0 | Copper block / bottom-row copper pipes not attached | Attach a copper block to any block, or copper pipes on the bottom row |
| Machine idle but the network has data | Overload / speed multiplier 0 / logistics starving | Check the Jade status line, `/se thermal`, the input container |
| Copper pipes flash red | Network overload | Add capacity, or remove consumers |
| Network has only copper pipes and no capacity | No generator, or generators are stopped | Light the furnace / add fuel / hook up a steam turbine unit |
| Furnace on a copper pipe does not work | Small consumers must touch a copper block | Add one copper block |
| Mechanical pipe on a machine has no effect | Mechanical pipes do not join the thermal pressure network | Switch to bottom-row copper pipes, or a copper block + copper pipe |

## Commands

- `/se thermal`: scans the network at your crosshair and lists generators, capacity, heat flow rate, consumers, occupancy, and state.
- `/se large`: shows a large machine's thermal pressure connections and logistics containers.

## Related

- [Connection rules](connections.md)
- [Load and overload](load-and-overload.md)
