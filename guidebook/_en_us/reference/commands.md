---
navigation:
  parent: reference/reference-index.md
  title: Commands
  icon: minecraft:command_block
  position: 2
---
# Commands

## Thermal pressure

- `/se thermal`: scans the thermal pressure network starting from the block you are looking at, and lists generators, capacity, heat flow rate, consumers, occupancy and status.

## Large machines

- `/se large`: aim at a machine or a logistics container to see the machine name, thermal pressure connection, container list and IO direction.
- `/se large recipes`: lists the recipes available to the current machine.

## Petrochemical / coal chemistry

- `/se petro recipes`: lists petrochemical / coal chemistry recipes per machine type (including the Coke Oven).
- `/se petro machine`: aim at a petrochemical machine to see its type, status and progress.

## High-energy physics

- `/se hep recipes`: lists cyclotron recipes.
- `/se hep machine`: aim at a cyclotron to see its status and particle count.

## Guidebook

- `/guideme give @s stellar_evolution:guide`: gives yourself a guidebook (requires OP).
- `/guidemec open stellar_evolution:guide`: opens the guidebook directly on the client.
- `/guidemec open stellar_evolution:guide machines/common-large-machine.md`: opens a specific page.
- `/guidemec export`: exports a static site to `guideme_exports/` (client).

## Tips

- Hold **G** over an item tooltip to jump to its page; no command needed.
- All `/se` commands report in both Chinese and English.
