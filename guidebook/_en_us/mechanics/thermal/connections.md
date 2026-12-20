---
navigation:
  parent: mechanics/thermal/thermal-index.md
  title: Connection rules
  icon: minecraft:copper_block
  position: 2
item_ids:
  - stellar_evolution:copper_pipe
  - stellar_evolution:flow_limiter
---
# Connection rules

The thermal pressure network connects through **block adjacency** on all 6 faces, regardless of how the pipe arms look.

## Counts as a network member

| Block | Role |
|---|---|
| <ItemLink id="copper_pipe" /> | Transmitter, conducts only |
| Copper block | Intermediate conductor, conducts only |
| <ItemLink id="flow_limiter" /> | Gate, conducts only |
| Consumer touching a copper block | Accounted |
| Large machine implementing a thermal pressure role | Accounted; filler blocks also count as part of the machine |
| Machine logistics hatch (coke oven / mass driver) | Accounted through the multiblock it proxies; the controller itself does not count |
| Single-block thermal pressure machine | A copper pipe or copper block on any face is enough (crusher / die press / rolling mill / steel furnace / stone generator / welding machine / mining drill) |

## Does not count as a network member

- <ItemLink id="machine_pipe" />
- <ItemLink id="pressure_pipe" />
- <ItemLink id="beam_pipe" />

## Generators and consumers connect differently

- **Large consumer machines**: attach a **copper block** to any block, any face, **or** connect **copper pipes** directly on the bottom row.
- **Fixed multiblocks** (coke oven / mass driver): attach the copper block or bottom-row copper pipes to the **machine logistics hatch**; the controller itself is not a connection point.
- **Generators (steam turbine unit)**: **bottom-row copper pipes** or a copper block both work.
- **Small consumers** (furnace / barrel / mechanical soil / hot chamber): must touch a **copper block**; they cannot touch copper pipes directly.
- **Single-block thermal pressure machines**: a copper pipe or copper block on any face is enough; they have an internal 3×3 input bin and do not use mechanical pipes.
- **Tanks do not connect to copper pipes**: tanks only use mechanical pipes / fluid pipes and never join the thermal pressure network.

<GameScene zoom="5" background="transparent" interactive={true}>
  <Block id="stellar_evolution:heat_engine" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="-1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:copper_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="minecraft:copper_block" x="3" y="0" z="0" />
  <Block id="minecraft:furnace" x="4" y="0" z="0" p:lit="true" />
  <Block id="minecraft:barrel" x="3" y="1" z="0" />
  <BoxAnnotation color="#5CA7CD" min="3 0 0" max="4 1 1">Copper block</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="4 0 0" max="5 1 1">Consumer</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="3 1 0" max="4 2 1">The barrel also touches the copper block</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Common mistakes

- Furnace directly on a copper pipe → not connected (small consumers must touch a copper block).
- Large machine with a copper pipe only on a middle side face / top face → not connected (large machines only accept bottom-row copper pipes or a copper block).
- A copper block next to a large machine, but the copper block is not connected to any copper pipe → the network is isolated.
- Using mechanical pipes to "power" a machine → mechanical pipes only carry logistics.
- Thinking that cutting a pipe arm with shears disconnects the network → the network only looks at block adjacency; pipe arm appearance does not matter.

Related: [Load and overload](load-and-overload.md) · [Consumers](consumers.md)
