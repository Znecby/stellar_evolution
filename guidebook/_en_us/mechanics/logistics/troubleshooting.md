---
navigation:
  parent: mechanics/logistics/logistics-index.md
  title: Troubleshooting
  icon: minecraft:redstone_torch
  position: 5
---
# Troubleshooting

| Symptom | Common cause | Fix |
|---|---|---|
| Machine does not pull materials | Mechanical pipe not attached at the bottom row | Move the pipe to the bottom row / directly below |
| Machine produces nothing | Output container full / IO reversed | Empty the output, or use shears to switch it to output |
| Tank will not connect | Mechanical pipe does not belong to this machine / is cut | Check which pipe network it belongs to and whether shears cut it |
| Two machines fight over a container | A pipe bridges both machines | Break the bridge and route them separately |
| Hot chamber does not take logistics | A hot chamber is not a logistics container | Use an ordinary copper chest |
| `/se large` does not list a container | The container is not on this machine's pipe network | Check the pipe and the container face |

## Command

`/se large`: aim at a machine or container to see the machine name, thermal pressure hookup, container list and input / output direction.

## Remember

- Mechanical pipes carry logistics only.
- Pipes attach at the bottom row; containers (including tanks) accept any face.
- Input is the default; shears switch to output.
