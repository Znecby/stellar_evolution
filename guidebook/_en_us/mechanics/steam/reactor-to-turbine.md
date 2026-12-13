---
navigation:
  parent: mechanics/steam/steam-index.md
  title: Reactor → Steam Turbine Unit
  icon: steam_turbine_unit
  position: 4
---
# Reactor → Steam Turbine Unit

## Reactor output

The fission reactor writes the heat of its fuel rods out as steam data:

- **Temperature** is taken from the core temperature.
- **Pressure** rises with power and is limited by the cap of the fuel family (about 300 bar for uranium, about 500 bar for MOX).
- No adjacent pressure pipe → "Cannot output steam: no pressure pipe"; pipes but no Steam Turbine Unit → venting at the end.

## Steam Turbine Unit speed grades

| Steam grade | Max RPM |
|---|---|
| Saturated | 1 000 |
| Superheated | 3 000 |
| Supercritical 221 bar | 8 000 |
| Supercritical 300 bar | 12 000 |
| Supercritical 400 bar | 16 000 |
| Supercritical 500 bar | 20 000 |
| Ultra-supercritical (>600℃ and >500 bar) | 25 000 |

Output starts only above **100 RPM**.

## Output

```
DP   = RPM × 64 × pressure multiplier
HP/t = RPM × 2
```

At full speed of 20 000 RPM and 500 bar:

- DP = 20 000 × 64 × 2.0 = **2 560 000 DP**
- HP/t = 20 000 × 2 = **40 000 HP/t**

At ultra-supercritical 25 000 RPM and 900 bar:

- DP = 25 000 × 64 × 2.8 = **4 480 000 DP**
- HP/t = 25 000 × 2 = **50 000 HP/t**

## Steam consumption

```
Demand = 38.4 × (1 + RPM) mB/t
```

25 000 RPM is about **960 000 mB/t**. Steam is consumed directly and **produces no condensate**.

## Typical layout

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fission_reactor" x="0" y="0" z="0" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="4" y="0" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="7" y="0" z="0" p:east="true" p:west="true" />
  <Block id="minecraft:copper_block" x="8" y="0" z="0" />
  <Block id="minecraft:furnace" x="9" y="0" z="0" p:lit="true" />
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="4 1 1">Pressure pipe</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="7 0 0" max="10 1 1">Thermal pressure output</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Steam Turbine Unit is a thermal pressure **generator**: attach copper pipes to its bottom row, or a copper block to any cell; the reactor only outputs steam and does not connect to thermal pressure.

## Related

- [Fission reactor](../../machines/fission/fission-reactor.md)
- [Steam Turbine Unit](../../machines/generators/steam-turbine.md)
- [Steam grades](grades.md)
