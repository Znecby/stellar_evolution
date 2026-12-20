---
navigation:
  title: Tips and troubleshooting
  icon: minecraft:redstone_torch
  position: 60
---
# Tips and troubleshooting

- **Do not mix up the four networks**: copper pipes carry heat, pressure pipes carry steam, beam pipes carry particles, machine pipes carry items/fluids.
- **Small consumers on the thermal pressure network must touch a copper block** (furnace / barrel / mechanical soil / hot chamber); **large machines accept a copper block or bottom-row copper pipes**; **single-block machines accept copper pipes / copper blocks on any face**.
- **Machine pipes connect on the bottom row of a large machine and on any face of a container**; pressure pipes also connect on the bottom row; beam pipes can connect to any layer of the side.
- **Beam pipes are empty and disconnected by default**; connect them with shears; Shift + right-click swaps the type of a whole segment.
- **Containers default to input**; right-click a container with shears to switch it to output; if you forget, products will fill the input container.
- **Three tank tiers**: copper 8 buckets/block, steel 32, hardened 128; only the same tier merges, horizontal merging is only 1×1 / 3×3, vertical stacking goes up to 32 layers, and 2×2 does not merge.
- **Copper pipes do not connect to tanks**; tanks only work with machine pipes / fluid pipes, and machine pipes can connect on any face.
- **Put a container directly below the heat engine and fill it with fuel**; a lit furnace is no longer required; the Burning Engine gives 4096 DP / 512 HP/t on solids and more on liquids.
- **Welding machine**: fixed order tungsten plate / copper plate / tungsten plate, a tank below with **25 mB of welding flux**, and a container above to collect products; welding flux = borax + water (slurry mixer). Rugged Stainless Steel / High-Speed Steel welding plates use **25 mB of argon** instead (TIG welding; argon comes from liquid air separation).
- **Steel furnace**: vanilla smelting recipes, 9 parallel slots, products go into the container directly above.
- **Stone generator**: put matching stones in the 9 slots as non-consumed catalysts; the 6 blocks adjacent to the machine must include water and lava sources; put a container above to collect the stone.
- **Coke oven**: 3×3×4 of red brick + brick slabs, the controller sits at the center of one side and the other three sides are logistics hatches; attach the thermal pressure connection to the hatch, and machine pipes only connect to the front of the hatch.
- **Do not feed the wrong fuel grade**: the Burning Engine takes LOW / MEDIUM / HIGH; the industrial combustion engine only takes MEDIUM / HIGH; the combined-cycle gas turbine only takes GAS / AERO; the rocket takes ROCKET; methanol and naphthalene are not fuels.
- **Three newer engine units**: the industrial combustion engine burns with oxygen assist, the gas turbine takes water from copper grates to raise steam, and the rocket engine works in vacuum but its exhaust flame kills instantly within 8 blocks.
- **Coal and wood chemistry share the coke oven**; coal tar is distilled into BTX / naphthalene / phenol, wood vinegar is distilled into acetic acid / methanol / acetone.
- **An overload stops everything**: when a copper pipe flashes red in Jade, add capacity or remove consumers first.
- **Thermal pressure capacity is the sum, heat flow is the maximum**; adding more low-HP/t engines only adds capacity.
- **Connect water to the reactor before the pressure pipe**; without a pressure pipe it reports "cannot output steam", and without a Steam Turbine Unit it vents at the end.
- **A fission reactor only accepts Reaction Chambers**; fuel rods in a copper chest do not count; one reactor holds only 1 chamber.
- **The Muon Fusion Instrument locks up when it runs out of water**; if stability drops below 20, take out the Fusion Core and put it back in.
- **A collider needs two beam paths**; accelerator rings only count when they touch the collider.
- **Mining drill output goes into the container directly above**; without a container it stops.
- **Jade's 2nd line reaching the top does not mean the machine has stopped**; it means the machine is fully overclocked (1 t per item). Stacking more heat flow will not make it faster; only more parallel processing or more machines will.
- **`/se thermal` and `/se large` are the fastest troubleshooting entry points**; faster than guessing how the pipes connect.
- Check JEI for recipes first; this book only covers mechanics and connections.
