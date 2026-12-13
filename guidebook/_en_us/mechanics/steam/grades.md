---
navigation:
  parent: mechanics/steam/steam-index.md
  title: Steam grades
  icon: steam_turbine_unit
  position: 3
---
# Steam grades

Temperature and pressure must both cross the line for a grade upgrade:

| Grade | Condition |
|---|---|
| No steam | Temperature < 100℃ or amount is 0 |
| Saturated steam | ≥ 100℃ |
| Superheated steam | ≥ 227℃ |
| Supercritical steam | ≥ 374℃ and ≥ 221 bar |
| Ultra-supercritical steam | > 600℃ and > 500 bar |

## Pressure bonus to DP

The Steam Turbine Unit's DP output is multiplied by a pressure multiplier:

```
Pressure multiplier = 1 + pressure / 500
```

- 500 bar → ×2.0
- 900 bar → ×2.8 (capped at +180%)
- HP/t is not affected by pressure; it is determined only by RPM.

## Who can reach ultra-supercritical

- The fission reactor's MOX pressure hard cap is 500 bar, and ultra-supercritical requires **strictly greater than 500**, so the fission reactor always falls just short.
- The Muon Fusion Instrument can reach 900 bar with a working-fluid temperature cap of 700℃; only it can enter this grade.

## Related

- [Reactor → Steam Turbine Unit](reactor-to-turbine.md)
- [Steam Turbine Unit](../../machines/generators/steam-turbine.md)
