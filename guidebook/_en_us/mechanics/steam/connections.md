---
navigation:
  parent: mechanics/steam/steam-index.md
  title: Connection rules
  icon: pressure_pipe
  position: 2
---
# Connection rules

## What connects to what

<ItemLink id="pressure_pipe" /> connects only to:

- Pressure pipes of the same kind
- Steam endpoints: fission reactor, Steam Turbine Unit, Muon Fusion Instrument

It does **not** connect to copper pipes, mechanical pipes or beam pipes.

## Where pipes attach to machines

Same as mechanical pipes: **only the bottom row of the machine accepts pipes**.

- The lowest layer on the side works.
- Directly below works.
- The **top face does not**.

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fission_reactor" x="0" y="0" z="0" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="5" y="0" z="0" />
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="5 1 1">Pressure pipe: attached at the bottom row</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Shears

Right-click a pipe arm with shears to cut / restore the connection on that end. Same as mechanical pipes and copper pipes.

## Venting at the end

If pressure pipes are attached to a reactor but the network has **no consumer**, the pressure pipe at the open end sprays white steam particles and all the steam is discarded. This is a hint that the steam has nowhere to go, not a bug.

## Common mistakes

- Pressure pipe attached to the middle layer of a machine's side → not connected; it must be the bottom row / directly below.
- Copper pipes used on the reactor → copper pipes do not carry steam.
- No pressure pipe next to the reactor → Jade shows "Cannot output steam: no pressure pipe".
- Pressure pipes present but no Steam Turbine Unit → the end vents and energy is wasted.
