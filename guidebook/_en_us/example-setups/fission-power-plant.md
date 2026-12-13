---
navigation:
  parent: example-setups/example-setups-index.md
  title: Fission power plant
  icon: steam_turbine_unit
  position: 1
---
# Fission power plant

Minimum loop:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fission_reactor" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="2" y="0" z="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:reaction_chamber" x="3" y="0" z="1" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="5" y="0" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="8" y="0" z="0" p:east="true" p:west="true" />
  <Block id="minecraft:copper_block" x="9" y="0" z="0" />
  <Block id="minecraft:furnace" x="10" y="0" z="0" p:lit="true" />
  <BoxAnnotation color="#82CD5C" min="2 0 1" max="4 1 2">Reaction Chamber</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="5 1 1">Pressure Pipe</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="8 0 0" max="11 1 1">Thermal pressure output</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Steps

1. Build a 2×2×2 <ItemLink id="fission_reactor" /> and attach <ItemLink id="pressure_pipe" /> to its bottom row.
2. Use <ItemLink id="machine_pipe" /> to connect the <ItemLink id="reaction_chamber" /> to the reactor, and load fuel rods / graphite rods / reflector rods; one reactor accepts only 1 chamber.
3. Supply water to the reactor (logistics input tank / copper grate).
4. Connect pressure pipes to the bottom row of the <ItemLink id="steam_turbine_unit" />.
5. Attach copper pipes to the bottom row of the Steam Turbine Unit (or a copper block to any one block), and connect the thermal pressure network and consumers.
6. Take out the spent fuel, put it in the [Spent Fuel Pool](../machines/fission/spent-fuel-pool.md) to cool, then reprocess it.

## Common mistakes

- Connecting the reactor with copper pipes → copper pipes do not carry steam.
- Reactor without water → temperature runs away.
- Pressure pipes without a Steam Turbine Unit → vented at the pipe ends, energy wasted.
- Two reaction chambers placed → the reactor shuts down.
- Steam Turbine Unit not connected to thermal pressure → it has speed but outputs nothing.

## Related

- [Fission Reactor](../machines/fission/fission-reactor.md)
- [Steam network](../mechanics/steam/steam-index.md)
- [Steam Turbine Unit](../machines/generators/steam-turbine.md)
