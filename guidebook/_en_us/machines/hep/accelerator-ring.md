---
navigation:
  parent: machines/machines-index.md
  title: Accelerator Ring
  icon: accelerator_ring
  position: 34
categories:
  - machines
item_ids:
  - stellar_evolution:accelerator_ring
---
# Accelerator Ring

A single-block "scale component" with no block entity that does not tick.

<BlockImage id="accelerator_ring" scale="6" />

## Usage

- Place it against the <ItemLink id="collider" />; the collider scans and counts them, up to 16.
- Once the count reaches the recipe threshold, the collider unlocks the "batch exotic matter / batch antimatter" recipes.
- All the logic lives on the collider side; the ring itself uses no energy and produces no heat.

## Notes

- No pipes or power need to be connected.
- Only rings against the collider are counted; rings placed far away do nothing.
