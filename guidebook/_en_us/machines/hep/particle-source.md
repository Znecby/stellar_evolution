---
navigation:
  parent: machines/machines-index.md
  title: Particle Source
  icon: particle_source
  position: 31
categories:
  - machines
item_ids:
  - stellar_evolution:particle_source
  - stellar_evolution:pressure_tank
---
# Particle Source

Turns a pressure tank carrying a particle type into a beam; connects straight to <ItemLink id="beam_pipe" />; there is no target station.

<BlockImage id="particle_source" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:particle_source" x="0" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:irradiation_chamber" x="3" y="0" z="0" />
  <BoxAnnotation color="#ee3333" min="2 1 0" max="3 2 1">Beam pipe</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Input / Output

- Input container: a <ItemLink id="pressure_tank" /> carrying `particle_type`.
- Output container: empty pressure tanks.
- Beam pipe: connect on the side / directly below to output the matching particle stream.

## Operation

- One cycle every 20t; the pressure tank loses durability equal to the wear value; at zero durability the component is removed and an empty tank goes to the output.
- Insufficient power (DP or HP below the recipe requirement) → **full stop**, no tank consumed.
- Buffer cap 10 000; when full it stops producing, but the stock can still be shipped.
- **Not tied to HP**: either full speed or not at all.
- Booster module: beam intensity ×1.5, energy threshold ×1.5.

## Notes

- No output container → nowhere to put the empty tank, so it stops outright.
- The particle type is set by the pressure tank; a different tank means a different stream.
- Beam pipes are disconnected while empty by default; remember to connect them with shears.
