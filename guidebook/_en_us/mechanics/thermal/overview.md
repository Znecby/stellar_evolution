---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Basic concepts
  icon: copper_pipe
  position: 1
---
# Basic concepts

The thermal pressure network has only two quantities:

| Quantity | Unit | Meaning | Aggregation |
|---|---|---|---|
| Differential pressure capacity | DP | How many consumers the network can support | **Summed** across generators |
| Heat flow rate | HP/t | How fast the network runs | **Maximum** across generators, not stacked |

## Three roles

| Role | Does what | Examples |
|---|---|---|
| Generator | Supplies DP / HP | Heat engine, burning engine, steam turbine unit, Creative Pressure |
| Transmitter | Only conducts, occupies nothing | Copper pipe |
| Consumer | Occupies DP; HP sets the speed multiplier | Large machines, furnace, barrel, mechanical soil, hot chamber |

One more special role: the **copper block**. It is an intermediate conductor that links consumers and copper pipes; adjacent copper blocks count as the same node.

## Two hard rules

1. **Capacity is the sum; heat flow rate is the maximum.** Adding another low heat flow rate engine does not make the network faster, it only adds capacity.
2. **Small consumers must touch a copper block** (large machines can touch a copper block or bottom-row copper pipes). Putting a furnace directly on a copper pipe does not count as connected to the network.

## Next

- [Connection rules](connections.md)
- [Load and overload](load-and-overload.md)
- [Generators](generators.md)
- [Consumers](consumers.md)
