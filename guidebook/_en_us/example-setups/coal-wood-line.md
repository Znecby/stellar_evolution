---
navigation:
  parent: example-setups/example-setups-index.md
  title: Coal / wood chemistry line
  icon: coke
  position: 7
---
# Coal / wood chemistry line

Minimum loop: **Coke Oven dry distillation → Coke / Coke Oven Gas → Gasifier → Syngas → Combined-Cycle Gas Turbine**.

<GameScene zoom="3" background="transparent" interactive={true}>
  <Block id="stellar_evolution:gasifier" x="0" y="0" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="1" y="0" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="0" y="1" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="1" y="1" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="0" y="0" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="1" y="0" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="0" y="1" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="1" y="1" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine" x="4" y="0" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="5" y="0" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="4" y="1" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="5" y="1" z="0" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="4" y="0" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="5" y="0" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="4" y="1" z="1" />
  <Block id="stellar_evolution:combined_cycle_gas_turbine_shell" x="5" y="1" z="1" />
  <Block id="stellar_evolution:copper_tank" x="7" y="0" z="0" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:west="true" p:east="true" />
  <Block id="minecraft:copper_grate" x="4" y="0" z="3" />
  <BoxAnnotation color="#82CD5C" min="0 0 0" max="2 2 2">Gasifier</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="4 0 0" max="6 2 2">Combined-Cycle Gas Turbine</BoxAnnotation>
  <BoxAnnotation color="#ee3333" min="3 0 0" max="4 1 1">Syngas / fuel</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Steps

1. **Coke Oven**: coal ×4 → coke ×2 + coal tar + coke oven gas; logs ×4 → charcoal ×3 + wood tar + wood vinegar + turpentine. The Coke Oven takes whole coal directly; no need to grind it first.
2. **Grinding**: coal / charcoal → Crusher → Coal Dust / Charcoal Dust (1 in, 1 out).
3. **Gasification**: coke / coal dust / coal tar + water → syngas; coke / charcoal dust → producer gas (air gasification).
4. Pour syngas / coke oven gas / producer gas into a tank, then connect the **Combined-Cycle Gas Turbine**.
5. Coal tar → Distillation Tower → benzene / phenol / naphthalene / bitumen; wood vinegar → distillation → acetic acid / methanol / acetone.
6. Coke + calcite → Cracking Furnace calcium carbide → acetylene → PVC.
7. **Late game**: coal dust + water → coal water slurry → hydrogenation → coal liquefied oil → Distillation Tower, replacing crude oil.

## Common mistakes

- Wrong fuel grade: the gas turbine takes only GAS / AERO, not HIGH diesel, and not MEDIUM ethanol.
- Coke Oven missing bricks / slabs / logistics hatch → does not form.
- Gasifier without water → only air gasification producing producer gas; no syngas.
- Feeding coal / charcoal straight into the Gasifier → gasification only accepts dust; run it through the Crusher first.
- Combined-Cycle Gas Turbine without copper grate water → it generates power but no steam.

## Related

- [Coke Oven](../machines/industry/coke-oven.md)
- [Chemistry overview](../reference/chemistry.md)
- [Fuel table](../reference/fuels.md)
- [Combined-Cycle Gas Turbine](../machines/generators/combined-cycle-gas-turbine.md)
