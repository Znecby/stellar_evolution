---
navigation:
  parent: machines/machines-index.md
  title: Cyclotron
  icon: cyclotron
  position: 30
categories:
  - machines
item_ids:
  - stellar_evolution:cyclotron
---
# Cyclotron

A large machine that takes up no DP: it charges from the network heat flow rate, and once full it runs one recipe.

<BlockImage id="cyclotron" scale="6" />

## Operation

```
Charge per tick = network HP/t ÷ 64
Charge cap      = current recipe demand
```

- Charge reaches the recipe demand → runs once, charge resets to zero.
- Parallel amount = `floor(network DP / recipe demand)`, minimum 1, maximum 64.
- Limited by the powder supplied and the output space.

## Uses

Turns dusts into isotopes / tritium and so on. See the "Cyclotron" category in JEI for recipes.

## Notes

- The cyclotron takes no DP, but its parallel amount depends on network DP.
- Network HP/t sets the charging speed; with no thermal pressure it cannot charge.
