---
navigation:
  parent: machines/machines-index.md
  title: Fission Reactor
  icon: fission_reactor
  position: 10
categories:
  - machines
item_ids:
  - stellar_evolution:fission_reactor
---
# Fission Reactor

Fuel rod + cooling water → steam data. The reactor **does not connect to thermal pressure directly**; thermal pressure is produced by the downstream steam turbine unit.

<BlockImage id="fission_reactor" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:fission_reactor" x="0" y="0" z="0" />
  <Block id="stellar_evolution:machine_pipe" x="2" y="0" z="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:reaction_chamber" x="3" y="0" z="1" />
  <Block id="stellar_evolution:pressure_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:pressure_pipe" x="3" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:steam_turbine_unit" x="4" y="0" z="0" />
  <BoxAnnotation color="#82CD5C" min="2 0 1" max="4 1 2">Reaction chamber</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="2 0 0" max="4 1 1">Pressure pipe</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Structure

- 2×2×2; the bottom row connects to <ItemLink id="pressure_pipe" />.
- Use <ItemLink id="machine_pipe" /> to connect the <ItemLink id="reaction_chamber" /> to the reactor; fuel rods / graphite rods / reflector rods go into the chamber.
- Each reactor recognizes at most **1 reaction chamber**; more than 1 prevents operation.
- Fuel rods in a copper chest do not take part in the reactor logic.
- No GUI; read every state from Jade.

## Operation

- Fuel rods provide power; graphite and reflector rods adjust flux / efficiency / steam pressure.
- Three temperature layers: reactor shell (steam temperature), cladding, fuel core.
- Reactor shell > 1500℃ accumulates damage, ≥ 1800℃ melts down instantly.
- Cladding > 2000℃ ruptures and that rod is scrapped.
- Fuel core > 2800℃ melts down the whole reactor; 100% damage also melts it down.

## Water and steam

- Base cooling water to steam is about 1:1; the higher the temperature, the more extra cooling water is needed (extra water does not become steam).
- No pressure pipe → "cannot output steam".
- Pressure pipe but no steam turbine unit → vented at the end, the steam is discarded.
- Steam temperature follows the reactor shell temperature; pressure rises with power and is capped by the fuel family (uranium about 300 bar, MOX about 500 bar).

## Safety

- Running dry heats up fast; secure the water supply and pressure pipes before igniting.
- A meltdown shuts the reactor down and has consequences; do not run your first test reactor in the core of your base.
- Put spent fuel into the [spent fuel pool](spent-fuel-pool.md) to cool first, then reprocess it.

## Related

- [Reaction chamber](reaction-chamber.md)
- [Steam network](../../mechanics/steam/steam-index.md)
- [Steam turbine unit](../generators/steam-turbine.md)
