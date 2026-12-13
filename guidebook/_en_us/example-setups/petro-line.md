---
navigation:
  parent: example-setups/example-setups-index.md
  title: Petrochemical line
  icon: minecraft:bucket
  position: 3
---
# Petrochemical line

Minimum skeleton:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:distillation_tower" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="0" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="stellar_evolution:copper_tank" x="0" y="-1" z="-1" />
  <Block id="stellar_evolution:cracking_furnace" x="3" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="3" y="-1" z="0" p:up="true" p:east="true" />
  <Block id="stellar_evolution:copper_tank" x="4" y="-1" z="0" />
  <Block id="stellar_evolution:polymerizer" x="6" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="6" y="-1" z="0" p:up="true" p:north="true" />
  <Block id="minecraft:copper_chest" x="6" y="-1" z="-1" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Connections

- Crude oil source: see JEI / the bedrock resource line.
- Large machines are uniform: copper blocks supply power, machine pipes connect to copper chests / tanks.
- Buffer fluid intermediates in tanks; put solid products in copper chests.

## Liquid air separation

The Distillation Tower does not only refine crude oil; it also does air separation:

1. Stainless Steel Plate ×4 + Stainless Steel Rod ×4 → **Stainless Steel Grate ×4**.
2. Attach the grate to machine pipes; it supplies liquid air only in the Overworld, with any face touching an air block.
3. Distillation Tower: `liquid air 5 000 → nitrogen 3 840 + oxygen 1 050 + argon 100 + helium 10`.
4. Destinations: nitrogen → ammonia synthesis; argon → stainless steel / high-speed steel argon welding; helium → helium-3 for the fission line.

Grate supply multiplies with the **exposed air faces**: 16 B/s per face, 512 B/s for 6 faces.

## New fuel chains

- Gasoline: naphtha → cracking → gasoline; reformate + benzene + gasoline → high-octane gasoline → leaded gasoline.
- Diesel: diesel → low-sulfur oil → high-cetane diesel (tetranitromethane additive).
- Rocket: aviation kerosene + oxygen → rocket fuel; liquid methane + oxygen → methalox rocket fuel; UDMH + dinitrogen tetroxide → hypergolic rocket fuel.

## Tips

- Petrochemical machines mostly use fluids; lay out tanks and machine pipes first.
- Plastics / rubber are the material basis for later circuits, seals and pipe fittings.
- Recipes: JEI "Petrochemical / Coal Chemistry" category.
