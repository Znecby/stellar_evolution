---
navigation:
  parent: machines/machines-index.md
  title: Aerospace Rocket Engine
  icon: aerospace_rocket_engine
  position: 8
categories:
  - machines
item_ids:
  - stellar_evolution:aerospace_rocket_engine
---
# Aerospace Rocket Engine

A 2×2×2 large thermal pressure generator: **medium-high DP / medium-high HP**, the fuel carries its own oxidizer, and it **works in a vacuum**.

<BlockImage id="aerospace_rocket_engine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:aerospace_rocket_engine" x="0" y="0" z="0" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="1" y="0" z="0" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="0" y="1" z="0" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="1" y="1" z="0" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="0" y="0" z="1" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="1" y="0" z="1" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="0" y="1" z="1" />
  <Block id="stellar_evolution:aerospace_rocket_engine_shell" x="1" y="1" z="1" />
  <Block id="stellar_evolution:copper_tank" x="3" y="0" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" />
  <BoxAnnotation color="#82CD5C" min="3 0 0" max="4 1 1">ROCKET fuel tank</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="0 -1 0" max="2 0 1">Copper pipe output</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Numbers

| Item | Value |
|---|---|
| Max DP | 26 000 |
| Max HP/t | 7 000 |
| Fuel | ROCKET grade, 4 mB/t; the oxidizer is premixed |
| Chamber pressure | 0 → 1 in about 1 s; output is proportional to chamber pressure |
| Atmosphere | **Works in a vacuum** |

## Exhaust plume

- The 8-block conical exhaust plume blows things away, sets them on fire and pierces armor for an instant kill; never test-fire toward your base, players or anything flammable.
- The engine body can face any direction; the plume direction follows the facing.

## Fuels

ROCKET grade: rocket fuel, turpentine-nitric acid, ethanol-LOX, methalox, nitrobenzene monopropellant, aluminized kerosene, furfuryl alcohol-nitric acid, hypergolic propellant. Full numbers in the [fuel table](../../reference/fuels.md) and the JEI "Aerospace Rocket Engine" category.

## Notes

- No extra oxygen is needed; the oxidizer is already part of the fuel recipe.
- Keep the fuel tank next to the machine or connect it to the input side of the machine pipe network.
- Suited to Moon / space bases, since it does not depend on an atmosphere.
