---
navigation:
  parent: mechanics/beam/beam-index.md
  title: The nine particle streams
  icon: particle_source
  position: 3
---
# The nine particle streams

| Stream | id | Main use |
|---|---|---|
| Muon stream | `muon` | Muon-related processing / Collider output |
| Proton stream | `proton` | Basic Particle Source stream |
| Deuteron stream | `deuteron` | Fusion-related |
| Alpha particle stream | `alpha` | Irradiation / nuclear reactions |
| Neutron stream | `neutron` | Main stream for irradiation, breeding and transmutation |
| Lead ion stream | `lead_ion` | Heavy-ion collisions |
| Uranium ion stream | `uranium_ion` | Heaviest ion beam |
| Polarized proton stream | `polarized_proton` | High-energy physics only |
| Radioactive ion stream | `radioactive_ion` | Radioactive ion processing |

## Who produces, who consumes

- Sources: <ItemLink id="particle_source" /> (emits the particle type of its pressure tank), <ItemLink id="collider" /> (emits a muon stream after a collision), <ItemLink id="muon_fusion" /> (neutron stream as a fusion by-product).
- Consumers: <ItemLink id="irradiation_chamber" />, <ItemLink id="collider" />, <ItemLink id="muon_fusion" /> (consumes the muon stream).

Which stream a given machine consumes or produces is defined by its page and by JEI; the network only connects pipes of the same type.

## Tips

- A beam pipe carries a single stream; do not mix types within one pipe run.
- To change the type, Shift + right-click to switch the whole run; do not leave empty pipes sitting in a typed network for long.
