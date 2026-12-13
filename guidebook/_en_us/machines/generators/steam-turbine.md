---
navigation:
  parent: machines/machines-index.md
  title: Steam Turbine Unit
  icon: steam_turbine_unit
  position: 3
categories:
  - machines
item_ids:
  - stellar_evolution:steam_turbine_unit
---
# Steam Turbine Unit

The actual "power generation" stage of the fission / fusion line: **steam network consumer + thermal pressure generator**.

<BlockImage id="steam_turbine_unit" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:steam_turbine_unit" x="0" y="0" z="0" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:copper_pipe" x="3" y="0" z="1" p:east="true" p:west="true" />
  <Block id="minecraft:copper_block" x="4" y="0" z="1" />
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="3 1 1">Pressure pipe</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="3 0 1" max="5 1 2">Copper pipe output</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Connections

- Connect <ItemLink id="pressure_pipe" /> at the bottom row to take in steam.
- Touch a copper block on any cell, or copper pipes on the bottom row, to output DP / HP to the thermal pressure network.
- It produces no condensate.

## Output

```
DP   = RPM × 64 × pressure multiplier
HP/t = RPM × 2
```

At full speed 20 000 RPM and 500 bar: **2 560 000 DP / 40 000 HP/t**; ultra-supercritical (>600°C and >500 bar) can reach **25 000 RPM**, and at 900 bar about **4 480 000 DP / 50 000 HP/t**.

## Speed

- Saturated 1 000 / superheated 3 000 / supercritical 8 000–20 000 / ultra-supercritical 25 000 RPM.
- It outputs only above 100 RPM.
- Ordinary steam spins up at +1 RPM/t, supercritical at +10 RPM/t.

## Related

- [Steam network](../../mechanics/steam/steam-index.md)
- [Reactor → steam turbine unit](../../mechanics/steam/reactor-to-turbine.md)
- [Fission reactor](../fission/fission-reactor.md)
