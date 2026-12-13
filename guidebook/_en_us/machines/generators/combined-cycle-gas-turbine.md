---
navigation:
  parent: machines/machines-index.md
  title: Combined-Cycle Gas Turbine
  icon: combined_cycle_gas_turbine
  position: 7
categories:
  - machines
item_ids:
  - stellar_evolution:combined_cycle_gas_turbine
---
# Combined-Cycle Gas Turbine

A 2×2×2 large unit: **high HP / medium DP**, it burns only GAS / AERO fuels and can turn water from a copper grate into steam.

<BlockImage id="combined_cycle_gas_turbine" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:combined_cycle_gas_turbine" x="0" y="0" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="1" y="0" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="0" y="1" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="1" y="1" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="0" y="0" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="1" y="0" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="0" y="1" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="1" y="1" z="1" />
  <Block id="stellar_evolution:copper_tank" x="3" y="0" z="0" />
  <Block id="minecraft:copper_grate" x="0" y="0" z="3" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="2" p:west="true" p:east="true" />
  <Block id="stellar_evolution:copper_pipe" x="0" y="-1" z="0" p:up="true" p:east="true" />
  <BoxAnnotation color="#82CD5C" min="3 0 0" max="4 1 1">Fuel tank</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="0 0 3" max="1 1 4">Water from a copper grate</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="3 0 2" max="4 1 3">Steam out through a pressure pipe</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Numbers

| Item | Value |
|---|---|
| DP | 20 000 (fixed) |
| Max HP/t | 8 000 |
| Fuel | GAS / AERO, 2 mB/t |
| Oxygen | 4 mB/t; temperature +0.2, HP +10% |
| Water | 8 000 mB/t (copper grate) → 8 000 mB/t of steam at 300°C, 30 bar |
| Spool-up | about 33 s to 1.0; speed falls slowly when fuel runs out |
| Atmosphere | Cannot burn in a vacuum dimension |

## Dual output

- Thermal pressure: bottom-row copper pipes or a copper block output DP / HP.
- Steam: a pressure pipe connects to `SteamEndpoint`; the steam can serve as an extra steam source for the fission / fusion lines.
- Water must be drawn from a **vanilla copper grate**; without water it still generates power but produces no steam.

## Fuels

GAS: producer gas, biogas, syngas, clean syngas, coke oven gas, petroleum gas, synthetic natural gas.
AERO: kerosene, aviation kerosene, synthetic jet fuel.
MEDIUM liquids such as ethanol / gasoline / turpentine **cannot be fed in**; they are left to the industrial combustion engine or the burning engine.
Full numbers in the [fuel table](../../reference/fuels.md) and the JEI "Combined-Cycle Gas Turbine" category.

## Notes

- Keep the fuel tank next to the machine, or connect it to the input side of the machine pipe network.
- Oxygen raises HP and temperature, not DP.
- It stops completely in a vacuum dimension.
