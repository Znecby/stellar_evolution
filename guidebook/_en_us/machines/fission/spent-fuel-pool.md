---
navigation:
  parent: machines/machines-index.md
  title: Spent Fuel Pool
  icon: spent_fuel_pool
  position: 12
categories:
  - machines
item_ids:
  - stellar_evolution:spent_fuel_pool
---
# Spent Fuel Pool

A 9-slot (3×3) container used to cool spent fuel that still carries residual heat.

<BlockImage id="spent_fuel_pool" scale="6" />

## Operation

- Settles once every 20t.
- The more water sources within the surrounding 8 blocks, the faster the cooling; 8 water sources reach full speed (about 2 temperature/s).
- No water source, no cooling.
- Skipped when there is no spent fuel carrying residual heat.

## Usage

1. The reactor burns out fuel rods → spent fuel.
2. Take it out and put it into the spent fuel pool.
3. Once cooling is done, send it to the reprocessor.

## Notes

- It is an ordinary container, not a large machine; it connects neither to copper blocks nor to machine pipes.
- The water source count is cached on placement / neighbour change; after changing the pool, replace it or trigger a neighbour update.
