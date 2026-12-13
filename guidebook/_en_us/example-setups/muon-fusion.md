---
navigation:
  parent: example-setups/example-setups-index.md
  title: Muon fusion
  icon: muon_fusion
  position: 5
---
# Muon fusion

Minimum skeleton:

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:muon_fusion" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="2" y="0" z="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:reaction_chamber" x="3" y="0" z="1" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="4" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="1" p:stream="0" p:east="true" p:west="true" />
  <BoxAnnotation color="#82CD5C" min="2 0 1" max="4 1 2">Reaction Chamber</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="4 1 1">Pressure Pipe</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Steps

1. Build the <ItemLink id="muon_fusion" />, use <ItemLink id="machine_pipe" /> to connect the <ItemLink id="reaction_chamber" /> to the instrument, and insert a fusion core.
2. Connect the thermal pressure network with copper blocks or bottom-row copper pipes; make sure it can ignite first (raise the pressure step by step).
3. Connect cooling water: a logistics input tank or a copper grate.
4. Connect <ItemLink id="pressure_pipe" /> on the bottom row and run it to the Steam Turbine Unit.
5. Connect the muon stream input with beam pipes; the neutron stream byproduct of the instrument can be routed on to an Irradiation Chamber / other consumers.

## Notes

- No water → no steam, and stability drops fast.
- Stability below 20 → stops and locks; take out the core and put it back to re-ignite.
- Core durability at zero → destroyed.
- Normal self-heating cap 6000°C, below the 7000°C meltdown line.
