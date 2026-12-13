---
navigation:
  parent: mechanics/beam/beam-index.md
  title: Connection rules
  icon: beam_pipe
  position: 2
---
# Connection rules

Beam pipes feel **the opposite way** from the other three pipe types: the others connect automatically and are cut with shears, while beam pipes **start empty and disconnected — use shears to connect them**.

## A freshly placed beam pipe

- Type: empty pipe (the core shows vanilla andesite).
- Connections: all six sides disconnected.
- An empty pipe connects neither to machines nor to typed pipes.

## Shears

| Action | Effect |
|---|---|
| Right-click one end | Connect / disconnect that end |
| Shift + right-click | Cycle the stream type of the whole connected run of the same type |

Type inheritance when connecting:

- Empty ↔ empty: they connect directly, which makes it easy to lay the line first.
- Empty ↔ typed pipe: the whole empty run turns into that type.
- Empty ↔ machine: only a machine that has an **output stream** can fix the type of an empty pipe; pure consumers (such as the Irradiation Chamber) do nothing.
- Pipes of different types: they do not connect.

## Where it attaches to machines

Unlike pressure pipes and machine pipes, beam pipes can attach to **any layer on the side** of a machine (both layers of a 2×2×2), and can also come up from **directly below**; **the top face does not connect**.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:particle_source" x="0" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:beam_pipe" x="3" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:irradiation_chamber" x="4" y="0" z="0" />
  <BoxAnnotation color="#ee3333" min="2 1 0" max="4 2 1">Beam pipe connected with shears</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Common mistakes

- Placing a new beam pipe straight against a machine → it stays an empty pipe and does not connect.
- Right-clicking the middle of a pipe with shears → only the end under the crosshair is toggled.
- Wanting to change the type of the whole run but right-clicking only once → use Shift + right-click.
- Forcing pipes of different types together → they do not connect; each network is counted on its own.
