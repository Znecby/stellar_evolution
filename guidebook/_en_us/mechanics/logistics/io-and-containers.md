---
navigation:
  parent: mechanics/logistics/logistics-index.md
  title: Containers and I/O
  icon: copper_tank
  position: 3
---
# Containers and I/O

## Default input

Once a container is attached to a machine it is an **input** by default. Right-click the container with shears to switch it to **output**.

- Input container: the machine pulls raw materials from here.
- Output container: the machine puts products here.
- External capability: input containers accept insertion only, output containers allow extraction only.

## Container specs

| Container | Spec |
|---|---|
| Copper chest | 27 slots per chest; a double chest has 54 slots but still counts as one container |
| <ItemLink id="reaction_chamber" /> | 54 slots; a dedicated fuel container for reactors |
| <ItemLink id="copper_tank" /> / <ItemLink id="steel_tank" /> / <ItemLink id="hardened_tank" /> | 8 / 32 / 128 buckets per block; merges within the same tier |
| Copper grate | Virtual water source; waterlogged / pump mode |

## Tank merging

| Tier | Per block | 3×3 | 3×3×32 max |
|---|---|---|---|
| Copper | 8 buckets | 72 buckets | 2 304 buckets |
| Steel | 32 buckets | 288 buckets | 9 216 buckets |
| Hardened | 128 buckets | 1 152 buckets | 36 864 buckets |

- Only the same tier merges; adjacent copper / steel / hardened tanks do not join.
- Horizontally only 1×1 and 3×3 are built, **2×2 does not merge**; vertically 1–32 layers.
- In a 3×3 the four corners and the center are metal plates, with windows in the middle of the edges.
- Breaking any single block recalculates automatically.

## Tips

- **Large machines** have no internal slots / tanks; raw materials and products all need external containers.
- **Single-block processing machines** have an internal 3×3 input buffer (right-click to open), but products still need a container directly above.
- One machine can have several input containers and several output containers at the same time.
- The input / output direction is stored in the machine; breaking and replacing it resets it to input.
