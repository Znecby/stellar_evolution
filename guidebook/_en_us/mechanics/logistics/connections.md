---
navigation:
  parent: mechanics/logistics/logistics-index.md
  title: Connection rules
  icon: machine_pipe
  position: 2
---
# Connection rules

## Machines

Mechanical pipes attach only to the **bottom row** of a machine:

- The lowest layer on the side
- Directly below
- The top face does not accept pipes

Any cell of a 2×2×2 counts as part of the machine, but pipes must land on the bottom row.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fermenter" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:copper_tank" x="1" y="-1" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 -1 -1" max="1 0 0">Item container</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="1 -1 0" max="2 0 1">Tank: any face</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Containers

| Container | Connection face |
|---|---|
| Copper chest | Any one face |
| Tank (copper / steel / hardened) | Any face |
| <ItemLink id="reaction_chamber" /> | Any one face |
| Copper grate | Any one face |
| Machine Logistics Hatch | Front (copper block overlay) |

## Hatch casing

- When a Machine Logistics Hatch is not part of a structure, its base is a **block of stainless steel**.
- Once the multiblock forms, the base **follows the controller's casing material**: coke oven → bricks, mass driver → high-load machine casing.
- When the structure becomes invalid (missing bricks / missing hatch / controller removed) it reverts to stainless steel; the casing change tells you quickly whether the structure is formed.

## Not connected

- Copper pipes, copper blocks, engines, creative pressure
- Hot chambers (a copper chest on top of copper blocks)
- Ordinary machines (not large machines)

## Shears

Right-click a **container** with shears to toggle input / output; this does not cut pipes. Input is the default.

## Common mistakes

- Mechanical pipe against the middle layer of a machine's side → not connected.
- Tank will not connect → check that the mechanical pipes belong to this machine and are not cut by shears; any face works.
- Pipes of two machines joined together → they are split; do not bridge them on purpose.
- Wanting logistics on a hot chamber → a hot chamber is not a logistics container.
