---
navigation:
  parent: example-setups/example-setups-index.md
  title: Beam chain
  icon: beam_pipe
  position: 4
---
# Beam chain

Minimum skeleton:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:particle_source" x="0" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:beam_pipe" x="3" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:collider" x="4" y="0" z="0" />
  <Block id="stellar_evolution:accelerator_ring" x="4" y="2" z="0" />
  <Block id="stellar_evolution:irradiation_chamber" x="7" y="0" z="0" />
  <BoxAnnotation color="#ee3333" min="2 1 0" max="4 2 1">Beam pipe connected with shears</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="4 2 0" max="5 3 1">Accelerator ring</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Steps

1. Feed the <ItemLink id="particle_source" /> with a pressure tank carrying a particle type, and put an empty tank in the output container.
2. Use shears to connect <ItemLink id="beam_pipe" /> to the side / directly below the Particle Source.
3. Run the pipes to the <ItemLink id="irradiation_chamber" /> or the <ItemLink id="collider" />.
4. The Collider requires two beam paths; attaching an <ItemLink id="accelerator_ring" /> unlocks batch recipes.
5. The muon stream output by the Collider can be carried on with beam pipes.

## Common mistakes

- The beam pipe is still an empty pipe → connect it with shears.
- Two pipes of different types connected → each network counts separately.
- Particle Source has no empty-tank output slot → it stops.
- Collider connected to only one path → does not start.
