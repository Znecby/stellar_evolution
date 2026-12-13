---
navigation:
  parent: getting-started/getting-started-index.md
  title: Your first mechanical logistics setup
  icon: machine_pipe
  position: 3
---
# Your first mechanical logistics setup

Large machines have no internal slots or tanks, so items and fluids must be routed to external containers with <ItemLink id="machine_pipe" />.

## Connecting

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fermenter" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:machine_pipe" x="1" y="-1" z="0" p:west="true" p:east="true" />
  <Block id="stellar_evolution:copper_tank" x="2" y="-1" z="0" />
  <BoxAnnotation color="#82CD5C" min="0 -1 -1" max="1 0 0">Item container</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 -1 0" max="3 0 1">Fluid tank</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

- Machine pipes **only connect large machines and logistics containers**: copper chests, tanks (copper / steel / hardened), <ItemLink id="reaction_chamber" />, copper grates.
- They do not connect copper pipes, copper blocks, engines, or creative pressure.
- The hot chamber (a copper chest on top of copper blocks) **does not accept** machine pipes.
- One machine, one pipe network; if the pipes of two machines are connected, they are split into sections for the nearest machine.

## Input / Output

Containers default to **input**. Right-click a container with shears to switch it to **output**.

- Input container: ingredients are pulled from here.
- Output container: products are placed here.
- The machine does the pulling / placing itself; its external capability also only lets inputs in and outputs out.

## AE2 integration (optional)

With AE2 installed, AE2 blocks can **attach directly to machine pipes** without an extra port block:

| AE2 block | Connection | Behavior |
|---|---|---|
| **ME Pattern Provider** | Attach directly to any face of a machine pipe | Treats it as the only pattern input of the pipe network: after an order, ingredients are pushed into the network's virtual buffer (items or fluids), and machine products and leftover ingredients are pushed back into the provider's return slots. **Only 1 provider is allowed per pipe network**; with more, Jade shows a red error on the machine pipe |
| **ME Interface** | Attach directly to any face of a machine pipe | **Fixed bidirectional**: the machine pulls ingredients from the interface per recipe (supports configured stock / the whole network), and products are written back to the interface and then sent into the network by AE2 |

- Aim at a machine pipe and read Jade: "ME patterns: pattern provider linked / no pattern provider / multiple pattern providers"; an ME interface shows "Logistics direction: Bidirectional".
- **Both items and fluids** in a pattern are pushed into the pipe network; an unconfigured interface accesses the whole ME network directly, while configured stock follows AE2's stock rules (one empty storage slot is left for buffering products).
- Without AE2 all of these features are disabled, and machine pipes work as plain logistics pipes.

## Common mistakes

- A machine pipe on the middle layer of a machine's side → not connected, it must be on the bottom row / directly below.
- A tank can connect to any face of a machine pipe; if it does not connect, first check that the machine pipe belongs to this machine and has not been cut with shears.
- Forgetting to switch a container to output → products keep filling the input container, and the machine stops once it is full.
- Using copper pipes for logistics → copper pipes only carry thermal pressure, never items / fluids.
