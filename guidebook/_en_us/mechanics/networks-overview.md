---
navigation:
  parent: mechanics/mechanics-index.md
  title: Four networks cheat sheet
  icon: copper_pipe
  position: 0
---
# Four networks cheat sheet

Remember one sentence: **copper pipes carry heat, pressure pipes carry steam, beam pipes carry particles, mechanical pipes carry items/fluids.** Each network runs on its own — never cross-connect them.

| Network | Carrier | Carries | Machine connection rules | Shears |
|---|---|---|---|---|
| Thermal pressure | Copper pipe + copper block | DP / HP | Large machines: copper block or bottom-row copper pipes; single-block machines: copper pipe/copper block on any face; small consumers: against a copper block; tanks do not connect to copper pipes | Cuts pipe arms; does not affect network membership |
| Steam | Pressure pipe | Steam data (mB/t · ℃ · bar) | Bottom row / directly below; top face does not connect | Cut |
| Beam | Beam pipe | Particle stream (9 kinds) | Any side layer / directly below; top face does not connect | Connect / disconnect / Shift to change type |
| Mechanical logistics | Mechanical pipe | Items / fluids | Large machines: bottom row / directly below; containers (including tanks): any face | Toggle container input / output |

## The four easiest mistakes

1. **Small consumers on the thermal pressure network must touch a copper block** (furnace / barrel / mechanical soil / hot chamber); **large machines can touch a copper block or bottom-row copper pipes**; **single-block machines just need a copper pipe/copper block on any face**.
2. **Mechanical pipes never join the thermal pressure network**; copper pipes do not carry items / fluids either, **and never connect to tanks**.
3. **Steam and beam only accept their own pipes**; pressure pipes / beam pipes never connect to copper pipes.
4. **Beam pipes are empty and disconnected by default** — connect them segment by segment with shears; the other three pipe types connect automatically and are cut with shears.

## Entering each chapter

- [Thermal pressure network](thermal/thermal-index.md)
- [Steam network](steam/steam-index.md)
- [Beam network](beam/beam-index.md)
- [Mechanical pipe logistics network](logistics/logistics-index.md)
