---
navigation:
  parent: machines/machines-index.md
  title: Mass Driver
  icon: mass_driver_controller
  position: 41
categories:
  - machines
item_ids:
  - stellar_evolution:mass_driver_controller
---
# Mass Driver

Once formed it is a large machine and a thermal pressure consumer: network capacity is the **potential cap**, and the network heat flow rate is the **charge rate per tick**.

<BlockImage id="mass_driver_controller" scale="6" />

## Connections

- No face of the controller **counts** as a connection point; attach a **machine logistics hatch**.
- A copper block or bottom-row copper pipes touching the hatch connects it to the thermal pressure network.
- Machine pipes connect only to the **front face** of the hatch (the face with the copper block overlay).
- Machine pipe logistics also go through the hatch.
- Once formed, the hatch base turns into a **high-load machine casing** and reverts to stainless steel when invalid — use this to tell whether the structure is complete.

## Numbers

- Thermal resistance 64, baseline heat flow rate 64 HP/t; occupies at most 4 096 DP.
- No charging while overloaded / without a generator.
- Selecting a dimension deducts a fixed amount of potential for the target dimension; the launch itself costs nothing extra.

## Launch

- Carry a **collapsed ender eye with binding info** in your inventory.
- Stand within 3 blocks horizontally of the controller, inside the vertical range centered on the controller, for 10 seconds.
- The player first rises 500 blocks, then teleports to the surface at the same X/Z in the target dimension recorded by the eye.

## Notes

- The pressure group value is currently stored only and takes no part in any calculation.
- The machine logistics hatches in the structure serve only as ports.
