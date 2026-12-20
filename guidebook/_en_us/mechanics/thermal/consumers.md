---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Consumers
  icon: reactor
  position: 5
---
# Consumers

## Large machines

- Attach a **copper block** to any block, any face, or connect **copper pipes** on the **bottom row**.
- A normal large machine runs at most **8 items in parallel** (parallel processing); occupancy = thermal resistance × `min(network heat flow rate, base × current recipe ticks)`; with no recipe it is calculated as `thermal resistance × base`. See "Overclock and parallel processing" in the [common large machine](../../machines/common-large-machine.md).
- **Fixed multiblocks** (coke oven / mass driver): the controller itself is not a consumer, so the copper block or bottom-row copper pipes must touch the **machine logistics hatch**; see the [coke oven](../../machines/industry/coke-oven.md) / [mass driver](../../machines/industry/mass-driver.md).
- Thermal resistance / base heat flow rate differ per machine type; see the [common large machine](../../machines/common-large-machine.md).

## Single-block processing machines

- Crusher / die press / rolling mill / steel furnace / stone generator / welding machine / mining drill: **a copper pipe or copper block on any face** is enough.
- Thermal resistance 2, base 64 HP/t; the machine has its own internal 3×3 input bin (welding machine 1×3) and does not use mechanical pipes.
- 9 in parallel (the welding machine does not run in parallel), output goes into the container directly above; see the [single-block processing machines](../../machines/single-block/single-block-machines.md).

## Small consumers

| Consumer | Occupancy | Notes |
|---|---|---|
| Furnace / smoker / blast furnace | 16 DP @ 8 HP/t | Network energy replaces fuel |
| Barrel | 16 DP @ 8 HP/t | Fishing output |
| Mechanical Farmland / Sand / Soul Sand | 16 DP @ 8 HP/t | Growth boost / auto harvest |
| Mechanical Grass | 32 DP @ 8 HP/t | Same as above, double the energy |
| Hot Chamber | Thermal resistance 4 | Copper block beneath the copper chest |

All of them must **touch a copper block**; they cannot touch copper pipes directly.

## Jade

On a consumer, line 2 of the Jade display shows the **effective heat flow rate**: `min(network heat flow rate, base × current recipe ticks)`; with no recipe it is `min(network heat flow rate, base)`. When it reaches the cap, this machine is at full overclock (1t per item) — the network has not stopped.

## Related

- [Load and overload](load-and-overload.md)
- [Common large machine](../../machines/common-large-machine.md)
