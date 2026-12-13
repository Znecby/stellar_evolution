---
navigation:
  parent: getting-started/getting-started-index.md
  title: Your first large machine
  icon: slurry_mixer
  position: 2
---
# Your first large machine

Most **large machines** use the same **2×2×2 assembly**: 1 controller + 7 filler blocks. With a <ItemLink id="multiblock_builder" /> in hand you can build the whole assembly in one click; without one, place the blocks by hand following the machine recipe in JEI.

<BlockImage id="slurry_mixer" scale="6" />

## Power: a copper block or bottom-row copper pipes

A consumer large machine is connected to the thermal pressure network when a copper block touches **any one of its blocks, on any face**, **or** when a copper pipe touches its **bottom row**. Filler blocks count as part of the machine, so a copper block on any of the 2×2×2 blocks works.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:slurry_mixer" x="0" y="0" z="0" />
  <Block id="minecraft:copper_block" x="3" y="0" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:heat_engine" x="5" y="0" z="0" />
  <Block id="minecraft:chest" x="5" y="-1" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <BoxAnnotation color="#5CA7CD" min="3 0 0" max="4 1 1">Copper block power</BoxAnnotation>
  <BoxAnnotation color="#915dcd" min="0 -1 -1" max="1 0 1">Machine pipe logistics</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Logistics: machine pipes on the bottom row

<ItemLink id="machine_pipe" /> only connects on the machine's **bottom row** (the lowest layer of the sides plus the block directly below); the top face does not connect. Connect the other end of the pipe to:

- Copper chest: any face
- Tank (copper / steel / hardened): any face
- <ItemLink id="reaction_chamber" />: any face
- Copper grate: any face

Right-click a container with **shears** in hand to toggle input / output. The default is input.

## Recipes: input → output

A machine works through its own recipe table, pulling ingredients from input containers and placing products into output containers; the pulling and the placing of one settlement are a single transaction, so you never end up with "ingredients gone but no products".

- Look up recipes in the matching machine category in JEI.
- Large machines have no GUI; check Jade for status. Single-block processing machines have a GUI.
- A normal large machine runs at most **8 items at once**; the thermal pressure network sets the **overclock multiplier** (recipe duration), while parallel processing only decides how many items advance at the same time.

## Common mistakes

- The copper block touches the air or a pipe beside the machine instead of the machine itself.
- The machine pipe touches the middle layer of the machine's side or its top face → not connected.
- Containers default to input, and you forgot to switch one to output with shears → products pile up in the input container.
- The thermal pressure network is overloaded → the machine speed multiplier becomes 0 and it looks like it is "not working".

## Special machines

The Fission Reactor, Steam Turbine Unit, Particle Source, Collider, Muon Fusion Instrument and others do not follow these general rules; see the [Machines](../machines/machines-index.md) chapter.
