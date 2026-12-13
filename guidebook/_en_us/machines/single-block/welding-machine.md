---
navigation:
  parent: machines/machines-index.md
  title: Welding machine
  icon: welding_machine
  position: 6
categories:
  - machines
item_ids:
  - stellar_evolution:welding_machine
  - stellar_evolution:rugged_tungsten_welding_plate
  - stellar_evolution:rugged_lead_welding_plate
  - stellar_evolution:rugged_stainless_steel_welding_plate
  - stellar_evolution:rugged_high_speed_steel_welding_plate
  - stellar_evolution:flux_bucket
  - stellar_evolution:argon_bucket
---
# Welding machine

A single-block thermal pressure consumer with a GUI: **3 internal slots loaded in a fixed order, a tank directly below supplies the fluid, and a container directly above collects the products**.

<BlockImage id="welding_machine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:welding_machine" x="0" y="0" z="0" />
  <Block id="stellar_evolution:copper_tank" x="0" y="-1" z="0" />
  <Block id="minecraft:chest" x="0" y="1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:west="true" p:east="true" />
  <BoxAnnotation color="#5CA7CD" min="0 -1 0" max="1 0 1">Directly below: welding flux / argon</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="0 1 0" max="1 2 1">Directly above: container</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="1 0 0" max="2 1 1">Copper pipe on any face</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Numbers and structure

| Item | Details |
|---|---|
| Input | 3 internal slots (1×3), matched in a **fixed order**; extra slots must be empty |
| Fluid | Drawn from the **tank directly below**, at most 1 type |
| Output | **Item container directly above**; if there is none / it does not fit, the machine stops |
| Cycle | 200t (welding flux recipe) / 1200t (argon arc welding recipe) |
| Thermal pressure | Thermal resistance 2, base 64 HP/t, full-speed cap 12,800 HP/t; **no parallel processing**, one at a time |
| Connection | Copper pipes or a copper block on any face; no machine pipes |

## Recipes

| Slot 0 | Slot 1 | Slot 2 | Fluid | Product | Cycle |
|---|---|---|---|---|---|
| Tungsten plate | Copper plate | Tungsten plate | **Welding flux 25 mB** | Rugged Tungsten Welding Plate | 200t |
| Lead plate | Copper plate | Lead plate | **Welding flux 25 mB** | Rugged Lead Welding Plate | 200t |
| High-speed steel plate | Copper plate | High-speed steel plate | **Argon 25 mB** | Rugged High-Speed Steel Welding Plate | 1200t |
| Stainless steel plate | Copper plate | Stainless steel plate | **Argon 25 mB** | Rugged Stainless Steel Welding Plate | 1200t |
| Resistor ×2 | Copper plate | Capacitor ×2 | **Welding flux 25 mB** | Control Module | 200t |
| Capacitor ×4 | Resistor ×4 | Circuit substrate | **Welding flux 25 mB** | Circuit Board | 200t |

- Order matters; extra slots must be empty.
- The fluid is drawn before ingredients are consumed — if it cannot be drawn, no ingredients are touched, so nothing is wasted.
- Oxygen is **no longer** used for welding.

## Welding flux / argon

- **Welding flux**: Slurry Mixer `borax ×1 + water 500 → welding flux 500`.
- **Argon**: Stainless Steel Grate air supply + Distillation Tower air separation `liquid air 5 000 → nitrogen 3 840 + oxygen 1 050 + argon 100 + helium 10`.
- Both fluids travel through tanks / machine pipes; the welding machine only accepts the tank directly below.

## Obtaining in survival

<RecipeFor id="welding_machine" />

- Welding plates / rugged welding plates are produced by this machine; welding plates are a material template item and currently have no standalone survival recipe.
- Rugged Tungsten Welding Plates are used for the [mining drill](../industry/mining-drill.md) whole machine (4 of them).
- Rugged Stainless Steel / High-Speed Steel Welding Plates are used in late-game machines and equipment.

## Notes

- Directly below must be a tank and directly above must be a container; if either is missing the machine does not move at all.
- The contents of the 3-slot bin drop out when the block is broken.
- The internal bin can be filled / drained through an item capability, but products only go into the container above.
