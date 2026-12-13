---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Load and overload
  icon: creative_pressure
  position: 3
---
# Load and overload

## Three formulas

```
occupancy DP = base thermal resistance × min(network heat flow rate, machine effective heat flow rate, position heat flow rate cap)
machine effective heat flow rate = recipe present ? base × current recipe ticks : base
overclock multiplier = network heat flow rate ÷ base (time per item = max(1t, recipe ticks ÷ overclock multiplier))
overload            = total occupancy > total capacity
```

- **Exactly equal is not overload.**
- On overload, **every** consumer on the whole network stops, not just the last one connected.
- With no generator (heat flow rate 0), the speed multiplier is also 0.

## Worked example

One large machine: thermal resistance 2, base heat flow rate 128 HP/t, current recipe 200t (reaching 1t needs 25,600 HP/t).

| Network heat flow rate | Occupancy | Overclock multiplier / time per item |
|---|---|---|
| 128 HP/t | 2 × 128 = 256 DP | 1× / 200t |
| 1024 HP/t | 2 × 1024 = 2048 DP | 8× / 25t |
| 25,600 HP/t | 2 × 25,600 = 51,200 DP | 200× / 1t (full overclock) |

If the network heat flow rate keeps rising, occupancy no longer increases (it is already at full overclock) and the time per item never drops below 1t; at this point at most 8 items progress at once = 8 items/t.

## Design advice

- When several machines share one network, calculate the total occupancy first, then size the generator capacity.
- Not enough capacity stops everything; not enough heat flow rate only makes things slower.
- Want more speed: raise the network heat flow rate (switch to a generator with higher HP/t) — once overclock reaches 1t, the only way to go faster is parallel processing or more machines.
