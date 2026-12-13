---
navigation:
  parent: mechanics/logistics/logistics-index.md
  title: Basic concepts
  icon: machine_pipe
  position: 1
item_ids:
  - stellar_evolution:machine_pipe
---
# Basic concepts

The mechanical pipe logistics network serves **large machines** only:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fermenter" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:copper_tank" x="1" y="-1" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 -1 -1" max="1 0 0">Item container</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="1 -1 0" max="2 0 1">Fluid tank</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Mechanical pipes only

- Copper pipes, copper blocks, engines and creative pressure are not part of this network.
- A copper pipe next to a mechanical pipe will not mix copper blocks into the logistics network.
- Pressure pipes and beam pipes do not participate either.

## One pipe network per machine

- When a connected mechanical pipe region contains several machines, it is split by **nearest machine**.
- A newly placed pipe that would bridge two machines is placed as an isolated short stub.
- This way the containers of two machines never share IO.

## Containers

| Container | Connection face | Use |
|---|---|---|
| Copper chest | Any face | Items |
| Tank (copper / steel / hardened) | Any face | Fluids |
| <ItemLink id="reaction_chamber" /> | Any face | Items, reactor fuel |
| Copper grate | Any face | Virtual water source |

A **hot chamber** (a copper chest on top of copper blocks) does not accept mechanical pipes.

## Next

- [Connection rules](connections.md)
- [Containers and I/O](io-and-containers.md)
- [Recipe processing](transactions.md)
