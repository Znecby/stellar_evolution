---
navigation:
  parent: machines/machines-index.md
  title: Hot Chamber
  icon: minecraft:copper_chest
  position: 42
categories:
  - machines
---
# Hot Chamber

A special structure made of **a copper chest on top of a copper block**, used to process radioactive items.

<GameScene zoom="5" background="transparent" interactive={true}>
  <Block id="minecraft:copper_chest" x="0" y="1" z="0" />
  <Block id="minecraft:copper_block" x="0" y="0" z="0" />
  <BoxAnnotation color="#5CA7CD" min="0 0 0" max="1 1 1">Copper block</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Structure

- Single copper chest: 1 copper block underneath.
- Double copper chest: both halves need a copper block underneath; with only one, the structure is incomplete and the whole chest stops working.
- When complete it is accounted as **one** consumer, thermal resistance 4.

## Connections

- **No copper pipes**: copper pipes never connect to a hot chamber.
- **No machine pipes**: machine pipes do not grow a pipe arm next to a hot chamber.
- It joins the thermal pressure network only through the copper block underneath.
- **AE2 Pattern Provider (optional)**: place a block-form ME Pattern Provider directly against any face of the copper chest (exactly one provider for the whole chamber). Finished products are pushed into the provider's return slots first; when the return slots are full, no provider is attached, or more than one provider is adjacent, products fall back into the copper chest.

## Processing

- Uses its own hot chamber recipe type; accepts items only, no fluids.
- The network heat flow rate sets the speed multiplier.
- Typical recipes: **Burning Engine** (copper frame + piston assembly + capacitor + bearing, 800t), **Mining Drill bit** (tungsten-copper hard alloy plate + rod + steel gear, 350t).
- See the JEI "Hot Chamber" category for the actual recipes.

## Notes

- A plain copper chest (no copper block underneath) is still a logistics container and can accept machine pipes.
- With only one copper block under a large copper chest, Jade reports the structure as incomplete.
