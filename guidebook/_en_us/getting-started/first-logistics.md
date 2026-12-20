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
| **ME Pattern Provider** | Attach directly to any face of a machine pipe | The pipe network's only pattern input: after an order, ingredients are pushed into the network's virtual buffer (items or fluids), and machine products and leftover ingredients are pushed back into the provider's return slots. **Only 1 provider is allowed per pipe network**; with more, Jade shows a red error on the machine pipe. **One provider can be shared by several machines' pipe networks** (see below) |
| **ME Interface** | Attach directly to any face of a machine pipe | **Fixed bidirectional**: the machine only pulls ingredients from / writes products to the interface's own 9 local storage slots (configured stock follows AE2's stock rules), and products are sent into the network by AE2 |

- Aim at a machine pipe and read Jade: "ME patterns: pattern provider linked / no pattern provider / multiple pattern providers"; an ME interface shows "Logistics direction: Bidirectional".
- **Both items and fluids** in a pattern are pushed into the pipe network; the ME interface only uses its own 9 local storage slots: configured stock follows AE2's stock rules (leave one empty slot for buffering products), and after clearing the configuration the machine still only sees those 9 buffer slots — it no longer pulls from or writes to the whole ME network directly.
- **Shared pattern provider**: one pattern provider can touch several machines' separate machine pipe networks at once. Each machine still keeps its own virtual buffer, and AE2 round-robins **whole** ingredient batches to one machine at a time, so this suits parallel machines of the same type / recipe. Sharing across different recipes is not recommended: a batch can linger in a machine that cannot process it (returned to the return slots only after 600 idle ticks, not rerouted automatically).
- **Hot chamber pattern provider**: place a block-form ME Pattern Provider (including ExtendedAE's 36-slot version) directly against any face of the hot chamber's copper chest (exactly one provider for the whole chamber). Finished products are pushed into the provider's return slots first; when the return slots are full, no provider is attached, or more than one provider is adjacent, products fall back into the copper chest.
- **AE2 material recipes (AE2 required)**: Crystallizer — Flawed Budding Certus Quartz ×1 + Charged Certus Quartz Crystal ×1 + Mineral Salt ×1 → Flawless Budding Certus Quartz ×1; Flawless Budding Certus Quartz (kept in an input container as a non-consumed catalyst) + Water 1000 mB + Quartz Dust ×1 → Certus Quartz Crystal ×4 + Certus Quartz Dust ×4; Crusher — Certus / Fluix Crystal → matching dust; Hot Chamber — Certus Quartz Crystal → Charged Certus Quartz Crystal; Fermenter — Charged Certus Quartz Crystal ×4 + Redstone ×4 + Nether Quartz ×4 → Fluix Crystal ×8.
- Without AE2 all of these features are disabled, and machine pipes work as plain logistics pipes.

## Common mistakes

- A machine pipe on the middle layer of a machine's side → not connected, it must be on the bottom row / directly below.
- A tank can connect to any face of a machine pipe; if it does not connect, first check that the machine pipe belongs to this machine and has not been cut with shears.
- Forgetting to switch a container to output → products keep filling the input container, and the machine stops once it is full.
- Using copper pipes for logistics → copper pipes only carry thermal pressure, never items / fluids.
