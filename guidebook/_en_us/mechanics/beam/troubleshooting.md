---
navigation:
  parent: mechanics/beam/beam-index.md
  title: Troubleshooting
  icon: minecraft:redstone_torch
  position: 5
---
# Troubleshooting

| Symptom | Common cause | Fix |
|---|---|---|
| The pipe core is still andesite | Still an empty pipe | Connect it with shears, or let a machine with an output stream fix its type |
| Attached to a machine but the network shows nothing | That end is not connected | Right-click with shears on the end you are aiming at |
| Two streams will not join | Different types | Expected; use Shift + right-click to unify the type of the whole run |
| The consumer receives nothing | No demand / type mismatch / not connected | Check the machine's Jade and the recipe |
| The Collider does not work | The two streams are not both satisfied | Check both pipe runs, their types and the supply |
| Sources produce but the network rate is 0 | The source is not connected to the pipes / the pipes are not connected | Check the bottom row, the side layer and the shears |

## Remember

- Beam pipes are **disconnected by default** — the biggest difference from the other pipes.
- The network only sums sources of the same type; consumers do not validate the type, whether they take it is decided by their own recipe.
