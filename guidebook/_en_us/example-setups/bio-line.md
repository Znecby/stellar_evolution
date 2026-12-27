---
navigation:
  parent: example-setups/example-setups-index.md
  title: Bio-processing line
  icon: slurry_mixer
  position: 2
---
# Bio-processing line

Minimum skeleton:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:slurry_mixer" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:fermenter" x="3" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="3" y="-1" z="0" p:up="true" p:east="true" />
  <Block id="stellar_evolution:copper_tank" x="4" y="-1" z="0" />
  <Block id="stellar_evolution:reactor" x="6" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="6" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="6" y="-1" z="-1" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Connections

- Mechanical Farmland: attach it to a copper block to join the thermal pressure network; products go into the container directly below.
- Large machines: copper blocks or bottom-row copper pipes supply power; machine pipes connect to copper chests / tanks.
- Slurry Mixer: items + water → slurry; it can also run **sand ×1 + water 1,000 mB → mud ×1**, then **mud ×1 + water 1,000 mB → clay block ×1**.
- Decomposer: **clay ball ×16 → Sodium Dust ×2 + Lithium Dust ×1 + Alumina ×5 + Silicon Dust ×6 + water 2,000 mB** (1,600t, thermophilic band and heat flow rate ≥ 2,048 HP/t); it also runs **water electrolysis** `water 1 000 → hydrogen 1 000 + oxygen 500` (420t, thermophilic band and heat flow rate ≥ 64 HP/t, **Gold Rod catalyst**), feeding combustion / gas boosting, nitric acid and rocket fuel.
- Crystallizer: **amethyst block ×1 + Quartz Dust ×2 + calcite ×1 + water 1,000 mB → budding amethyst ×1**; then **budding amethyst (non-consumed catalyst) + water 1,000 mB + Quartz Dust ×1 → amethyst shard ×4** (both 360t).
- Fermenter: slurry → fermentation broth / ethanol / biogas.
- Reactor: enzymes / nutrient medium / antibiotics; the welding line now uses flux / argon.

## Tips

- Get one line working first, then copy it.
- Remember to use shears to set the output container to output.
- Recipes: JEI "Bio-processing" category.
