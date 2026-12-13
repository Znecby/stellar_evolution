---
navigation:
  parent: example-setups/example-setups-index.md
  title: Welding line
  icon: welding_machine
  position: 6
---
# Welding line

Minimum loop: **welding flux (borax + water) → tank → Welding Machine → Rugged Tungsten Welding Plate**; add argon later for argon welding.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:welding_machine" x="0" y="0" z="0" />
  <Block id="stellar_evolution:copper_tank" x="0" y="-1" z="0" />
  <Block id="minecraft:chest" x="0" y="1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:west="true" p:east="true" />
  <Block id="minecraft:copper_block" x="2" y="0" z="0" />
  <Block id="stellar_evolution:heat_engine" x="3" y="0" z="0" />
  <Block id="minecraft:chest" x="3" y="-1" z="0" />
  <BoxAnnotation color="#5CA7CD" min="0 -1 0" max="1 0 1">Flux tank</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="0 1 0" max="1 2 1">Output container</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="1 0 0" max="4 1 1">Thermal pressure power</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Steps

1. **Welding flux**: Slurry Mixer `borax ×1 + water 500 → welding flux 500`; fill the tank directly below the Welding Machine.
2. Put a chest directly above the Welding Machine to collect products.
3. Supply power with copper pipes / copper blocks on any face.
4. Open the GUI and place, in a fixed order: **tungsten plate / copper plate / tungsten plate**.
5. After 200t it produces **Rugged Tungsten Welding Plate ×1** and consumes 25 mB of flux from the tank.

## Argon welding

- Rugged stainless steel / high-speed steel welding plates use **argon 25 mB** instead, with a 1200t cycle.
- Argon comes from a Stainless Steel Grate + Distillation Tower air separation: liquid air 5 000 → nitrogen 3 840 + oxygen 1 050 + argon 100 + helium 10.
- Argon and flux can each use their own Welding Machine, or you can swap tanks.

## Material sources

- Tungsten plate: tungsten line processing; copper plate: Die Press.
- Rugged Tungsten Welding Plate: used for a complete [Mining Drill](../machines/industry/mining-drill.md) (4 plates).
- Rugged lead / stainless steel / high-speed steel welding plates: late-game machines and equipment.

## Common mistakes

- Wrong order (copper plate / tungsten plate / tungsten plate) → does not work.
- No tank directly below → does not work.
- No container directly above / full → does not work.
- Water / oxygen in the tank instead of flux → no progress; the UI shows "have / need".

## Related

- [Welding machine](../machines/single-block/welding-machine.md)
- [Single-block processing machines](../machines/single-block/single-block-machines.md)
- [Bio-processing line](bio-line.md)
