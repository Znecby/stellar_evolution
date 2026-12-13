---
navigation:
  parent: machines/machines-index.md
  title: Mechanical Soil
  icon: mechanical_farmland
  position: 44
categories:
  - machines
item_ids:
  - stellar_evolution:mechanical_farmland
  - stellar_evolution:mechanical_sand
  - stellar_evolution:mechanical_soul_sand
  - stellar_evolution:mechanical_grass
---
# Mechanical Soil

Four siblings: Mechanical Farmland / Mechanical Sand / Mechanical Soul Sand / Mechanical Grass. When powered they grow crops automatically and harvest them automatically; the products go into the container directly below.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:mechanical_farmland" x="0" y="0" z="0" />
  <Block id="minecraft:copper_block" x="1" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="-1" z="0" />
  <BoxAnnotation color="#5CA7CD" min="1 0 0" max="2 1 1">Copper block power</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="0 -1 0" max="1 0 1">Products drop into the container below</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Connections

- Connect to the thermal pressure network by touching a **copper block**; copper pipes cannot be attached directly.
- Occupancy: the first three use 16 DP @ 8 HP/t; Mechanical Grass uses 32 DP @ 8 HP/t.

## Operation

- Once powered, crops / plants mature and are harvested automatically.
- Products go into the container directly below; without a container it stops.
- When Mechanical Grass has no container below, Jade shows "Missing container below".

## Uses

- Biomass source for the bio-processing line.
- Use logistics (machine pipes / third-party pipes) to feed the products into the slurry mixer.

## Notes

- It is not a large machine, so machine pipes do not connect to it; machine pipes connect to the container underneath.
- All four soils share the same `MechanicalSoil` interface; the thermal pressure system and Jade only see the interface.
