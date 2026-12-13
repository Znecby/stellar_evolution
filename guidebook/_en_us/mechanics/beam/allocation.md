---
navigation:
  parent: mechanics/beam/beam-index.md
  title: Allocation rules
  icon: beam_pipe
  position: 4
---
# Allocation rules

## Computed every tick

The beam network stores no particles. Every tick:

1. Sum the output of all sources for this tick.
2. Collect the demand of all consumers.
3. Split by **max-min fairness**.
4. Consumers use their share during the same tick.

## Examples

| Supply | Demand | Allocation |
|---|---|---|
| 10 | [2, 10] | [2, 8] |
| 3 | [10, 10, 10] | [1, 1, 1] |
| 100 | [0, 50] | [0, 50] (demand 0 does not take part) |

A consumer with demand 0 takes no quota; small demands are satisfied first and the remainder is shared evenly.

## Collider

The Collider is both a consumer and a source at the same time:

- It only produces output when it receives two streams.
- While running it emits one output stream.

So it appears in both the demand list and the source list; the two decisions are independent.

## Related

- [The nine particle streams](types.md)
- [Collider](../../machines/hep/collider.md)
