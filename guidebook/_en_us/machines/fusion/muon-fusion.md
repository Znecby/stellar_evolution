---
navigation:
  parent: machines/machines-index.md
  title: Muon Fusion Instrument
  icon: muon_fusion
  position: 20
categories:
  - machines
item_ids:
  - stellar_evolution:muon_fusion
  - stellar_evolution:dt_fusion_core
---
# Muon Fusion Instrument

Use <ItemLink id="machine_pipe" /> to connect the <ItemLink id="reaction_chamber" /> to the instrument and insert a fusion core; after ignition it self-heats, sends steam into pressure pipes, and **consumes a muon stream while producing a neutron stream as a by-product**.

<BlockImage id="muon_fusion" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:muon_fusion" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="2" y="0" z="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:reaction_chamber" x="3" y="0" z="1" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="4" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="1" p:stream="0" p:east="true" p:west="true" />
  <BoxAnnotation color="#82CD5C" min="2 0 1" max="4 1 2">Reaction chamber</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="4 1 1">Pressure pipe</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Ignition

- Before ignition it ramps up in 10 stages; heat flow rate and thermal resistance rise with each stage.
- Insufficient power → progress rolls back, no ignition.
- Successful ignition: temperature jumps to 2600℃, stability 90, and demand drops to the maintenance stage (about 2048 HP/t / thermal resistance 8).

## Operation

- The temperature self-heats toward `2600 + 3400 × stability%`, 6000℃ maximum.
- Stability 0–100: running +, beam output −, adequate coolant + again; running dry drops it fast.
- Stability below 20 → stops and locks; remove the core and put it back to re-ignite.
- Core durability 24 000, 0.2/t while running; at zero durability it is destroyed outright.

## Cooling water

- Steam equals cooling water 1:1; water is taken from the logistics input tanks / copper grates and destroyed on intake.
- Cannot draw water → no steam, and stability falls fast.
- 2600℃ needs about 5 325 B/s; 7000℃ about 14 336 B/s.

## Output

- **Steam**: pressure pipe, `204 800 × temperature/2000` mB/t; working fluid temperature capped at 700℃, pressure at most 900 bar.
- **Beam**: takes in a **muon stream** and outputs a **neutron stream**; beam pipes of either type can connect.
- Neutrons form only when ignited and muons are sufficient; without μ the reaction cannot be sustained and the by-product is 0.
- Only the fusion instrument can reach ultra-supercritical steam.

## Risks

- Temperature > 7000℃ accumulates damage (0.005/t, meltdown at 100%): core destroyed + shutdown.
- The normal self-heating ceiling is 6000℃ < 7000℃, so normal operation never overheats into a meltdown.

## Related

- [Steam network](../../mechanics/steam/steam-index.md)
- [Beam network](../../mechanics/beam/beam-index.md)
- [Reaction chamber](../fission/reaction-chamber.md)
