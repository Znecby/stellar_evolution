---
navigation:
  parent: mechanics/beam/beam-index.md
  title: Basic concepts
  icon: beam_pipe
  position: 1
item_ids:
  - stellar_evolution:beam_pipe
---
# Basic concepts

The beam network carries a **particle stream rate** (units/t) — not items, and not fluids.

| Role | Interface | Examples |
|---|---|---|
| Source | `StreamEndpoint` | Particle Source, Collider, Muon Fusion Instrument |
| Consumer | `StreamConsumer` | Irradiation Chamber, Collider, Muon Fusion Instrument |
| Carrier | <ItemLink id="beam_pipe" /> | One pipe, one stream type |

## Three hard rules

1. **One pipe carries only one stream type.** Beam pipes of different types do not connect even when adjacent.
2. **The network stores no particles.** Whatever a source produces this tick is split between consumers by demand this tick; nothing is buffered.
3. **A machine can be both source and consumer.** The Collider takes two streams in and emits one.

## Allocation

When several consumers compete for the same stream, it is split by **max-min fairness**:

- Supply 10, demand [2, 10] → [2, 8]
- Supply 3, demand [10, 10, 10] → [1, 1, 1]

There is no central scheduler; each consumer's share is computed once per tick from the same network snapshot.

## Next steps

- [Connection rules](connections.md)
- [The nine particle streams](types.md)
- [Allocation rules](allocation.md)
