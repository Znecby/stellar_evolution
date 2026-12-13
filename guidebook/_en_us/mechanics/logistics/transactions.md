---
navigation:
  parent: mechanics/logistics/logistics-index.md
  title: Recipe processing
  icon: machine_logistics_hatch
  position: 4
---
# Recipe processing

## One cycle

Each cycle, a machine picks the first recipe of its recipe type that is "conditions met + enough input + output fits":

1. Pull raw materials from **input containers**.
2. Put products into **output containers**.
3. Pulling and placing happen in a single transaction; if either step fails, the whole transaction rolls back.

So "raw materials were pulled but products were not placed" cannot happen.

## Parallel processing

Most large machines advance at most **8 items at a time**:

- The thermal pressure network determines the **overclock multiplier** (recipe duration); parallel processing only decides how many items advance at once, it does not shorten the recipe duration.
- Output per tick = parallel count ÷ per-item duration; full overclock (1t per item) + full parallelism = 8 items/tick.
- Not enough input / output full → that recipe is skipped and other recipes are not blocked.

## Conditions

Recipes may carry conditions:

- Temperature / pressure / steam grade
- Particle stream type
- Catalyst / die
- Machine type

When a condition is not met, that recipe is not selected; check JEI and Jade for details.

## Common mistakes

- Output container full → products do not fit, the whole transaction rolls back and the machine seems "stuck".
- Mixed raw materials in the input container → matching follows the recipe table; unrelated items are not consumed.
- IO direction reversed → raw materials cannot get in / products cannot get out.
