---
navigation:
  parent: machines/machines-index.md
  title: Irradiation Chamber
  icon: irradiation_chamber
  position: 32
categories:
  - machines
item_ids:
  - stellar_evolution:irradiation_chamber
---
# Irradiation Chamber

Eats particle streams + items and produces per recipe; also serves as a breeder blanket.

<BlockImage id="irradiation_chamber" scale="6" />

## Operation

- The machine has no preset stream type: whichever beam pipes are connected next to it are all treated as sources.
- It picks one recipe from the recipe table with "enough input + all required streams connected" and sticks with it.
- Each required stream accumulates progress on its own; materials are consumed and the product comes out only when every stream is full.
- When the same stream feeds two disconnected pipe networks, only the segment supplying the most counts; they do not add up.

## Uses

- Neutron stream: irradiation / breeding / transmutation.
- Proton stream, uranium ions, lead ions and so on: the matching recipes.
- Breeder blanket: lithium dust → tritium.

## Notes

- No beam pipe of the matching type connected → the recipe does not start.
- Insufficient beam supply → slow progress, never output out of thin air.
- See the "Irradiation Chamber" category in JEI for recipes.
