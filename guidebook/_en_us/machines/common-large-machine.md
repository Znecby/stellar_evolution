---
navigation:
  parent: machines/machines-index.md
  title: Common large machine
  icon: reactor
  position: 0
categories:
  - machines
item_ids:
  - stellar_evolution:slurry_mixer
  - stellar_evolution:fermenter
  - stellar_evolution:decomposer
  - stellar_evolution:sterilizer
  - stellar_evolution:crystallizer
  - stellar_evolution:reactor
  - stellar_evolution:multiblock_builder
  - stellar_evolution:ore_leacher
  - stellar_evolution:fission_centrifuge
  - stellar_evolution:canning_machine
  - stellar_evolution:reprocessor
---
# Common large machine

The **large machines** for bio-processing, petrochemical, coal chemistry, fission fuel processing, reprocessing and more all share the same **2×2×2 assembly**: 1 controller + 7 filler blocks. A filler block is equivalent to the controller — any one of them counts as the machine body.

The single-block crusher / die press / rolling mill / steel furnace / stone generator / welding machine / mining drill are covered by [single-block processing machines](single-block/single-block-machines.md).

<BlockImage id="reactor" scale="6" />

## Structure

- Controller + 7 filler blocks, 8 blocks in total.
- The 12 ports are cosmetic and take no part in the check.
- Holding a <ItemLink id="multiblock_builder" /> lets you build the whole machine in one click.
- The machine has no GUI; read its state from Jade.

## Energy

A consumer large machine joins the thermal pressure network if a copper block touches **any face of any of its 8 blocks**, **or** if copper pipes touch its **bottom row**.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:slurry_mixer" x="0" y="0" z="0" />
  <Block id="minecraft:copper_block" x="3" y="0" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:heat_engine" x="5" y="0" z="0" />
  <Block id="minecraft:chest" x="5" y="-1" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <BoxAnnotation color="#5CA7CD" min="3 0 0" max="4 1 1">Copper block supply</BoxAnnotation>
  <BoxAnnotation color="#915dcd" min="0 -1 -1" max="1 0 1">Machine pipe logistics</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

- Neither a copper block nor bottom-row copper pipes → the machine is not a network member and Jade shows no thermal pressure.
- The copper block must be connected to copper pipes / a generator, otherwise the network is isolated; bottom-row copper pipes must also reach a generator.
- Thermal resistance / base heat flow rate differ per machine type.

### Overclock and parallel processing

- **Overclock**: the higher the heat flow rate, the faster the recipe. Overclock multiplier = network heat flow rate ÷ this machine's base; time per item = max(1t, recipe ticks ÷ overclock multiplier).
- **Parallel processing**: up to **8 items advance at once**; parallel processing does not shorten the recipe duration, it only decides how many items are settled per tick.
- Output per tick = parallel count ÷ time per item; **full overclock (1t) + full parallel processing = 8 items/tick**.
- Pushing a recipe down to 1t needs `base × recipe ticks` HP/t (for example: base 128 × 200t = 25,600 HP/t).
- **Jade line 2** shows the actual effective heat flow rate: with no recipe it is 1× base; with a recipe it is `min(network heat flow rate, base × recipe ticks)`. Once it maxes out, the machine is fully overclocked — the network has not stopped.
- **DP occupancy** is computed from the same effective value: no recipe = thermal resistance × base; with a recipe = thermal resistance × `min(network heat flow rate, base × recipe ticks)`.
- Switching recipes clears progress and restarts the timer with the new recipe.

## Logistics

<ItemLink id="machine_pipe" /> can only attach on the machine's **bottom row**:

- the lowest layer on the sides
- directly below
- never the top face

Containers:

| Container | Attachment faces |
|---|---|
| Copper chest | Any face |
| Tank (copper / steel / hardened) | Any face |
| <ItemLink id="reaction_chamber" /> | Any face |
| Copper grate | Any face |
| AE2 pattern provider | Any face, attached straight to the pipe; **only 1 per pipe network**; one provider can be shared by several pipe networks (whole-batch round-robin, for parallel machines sharing a recipe) |
| AE2 ME interface | Any face, attached straight to the pipe; **always bidirectional** (the machine can pull ingredients and products can return to the network) |

Containers are inputs by default; right-click a container with shears to switch it to output. The AE2 ME interface is always bidirectional and needs no shears; the pattern provider is driven by AE2 crafting orders, and products return to the network through the interface or the return slot.

## Recipes

- Each cycle takes the first recipe whose "conditions met + enough ingredients + fits" hold.
- Ingredients are pulled from input containers and products go into output containers in one transaction; on failure the whole transaction rolls back.
- Thermal pressure sets the **overclock multiplier**; parallel processing is fixed at up to 8 items advancing at once (see "Overclock and parallel processing" above).
- See the matching JEI category for recipes.

## Common faults

| Symptom | Cause | Fix |
|---|---|---|
| Does not run | No copper block attached / no copper pipes on the bottom row / no generator in the network | Check the energy connection |
| Does not pull ingredients | The machine pipe is not on the bottom row | Move it to the bottom row / directly below |
| No output | Output container full / IO reversed | Empty the output / switch it to output with shears |
| Very slow | Network heat flow rate is low (not enough overclock) | Use a generator with a higher HP/t / raise the parallel count |
| Everything stops | Network overloaded | Add capacity or remove consumers |

## Common machines

| Line | Machines |
|---|---|
| Bio-processing | <ItemLink id="slurry_mixer" />, <ItemLink id="fermenter" />, <ItemLink id="decomposer" />, <ItemLink id="sterilizer" />, <ItemLink id="crystallizer" />, <ItemLink id="reactor" /> |
| Petrochemical / coal chemistry | 4 petrochemical machines + 2 coal chemistry machines (Gasifier / Synthesis Tower), see the JEI categories; the Coke Oven is a 3×3×4 multiblock, see [coke oven](industry/coke-oven.md) |
| Fission fuel | <ItemLink id="ore_leacher" />, <ItemLink id="fission_centrifuge" />, <ItemLink id="canning_machine" />, <ItemLink id="reprocessor" /> |

## Special machines

These do not follow the common rules; see their own pages:

- [Fission reactor](fission/fission-reactor.md)
- [Steam turbine unit](generators/steam-turbine.md)
- [Industrial combustion engine](generators/industrial-combustion-engine.md)
- [Combined-cycle gas turbine](generators/combined-cycle-gas-turbine.md)
- [Aerospace rocket engine](generators/aerospace-rocket-engine.md)
- [Coke oven](industry/coke-oven.md)
- [Muon fusion instrument](fusion/muon-fusion.md)
- [Particle source](hep/particle-source.md)
- [Collider](hep/collider.md)
- [Irradiation chamber](hep/irradiation-chamber.md)
