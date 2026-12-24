---
navigation:
  parent: machines/machines-index.md
  title: Chip-line process machines
  icon: arc_furnace
  position: 7
categories:
  - machines
item_ids:
  - stellar_evolution:arc_furnace
  - stellar_evolution:cutter
  - stellar_evolution:etcher
  - stellar_evolution:assembler
  - stellar_evolution:tungsten_electrode
  - stellar_evolution:rare_earth_alloy_electrode
  - stellar_evolution:standard_mask
  - stellar_evolution:high_resolution_mask
  - stellar_evolution:multilayer_mask
  - stellar_evolution:steel_cutting_tool
  - stellar_evolution:carbide_cutting_tool
  - stellar_evolution:rare_earth_alloy_cutting_tool
---
# Chip-line process machines

Four **single-block** thermal pressure consumers for the chip line: arc furnace / cutting machine / etching machine / assembly machine. All use the 2px copper-frame single-block style and connect to thermal pressure through a copper pipe or copper block on any face.

> This version includes the blocks, GUIs, machine mechanics and the electrode / mask / cutting-tool items; process recipes, related fluids and crafting recipes for these items are not included yet. Dedicated slots accept items by tag (1 per slot): electrodes `arc_electrodes`, masks `etch_masks`, tools `cutting_tools`.

## Machine overview

| Machine | Input slots | Dedicated slots | External requirements | Core mechanic |
|---|---|---|---|---|
| <ItemLink id="arc_furnace" /> Arc furnace | 3×3 (9 parallel) | Left 1×3 electrode column (graphite / tungsten / rare earth alloy) | Item container above (sintering) or tank above (melting) | Temperature field: max electrode temperature cap, summed heating rate and HP demand |
| <ItemLink id="cutter" /> Cutting machine | 3×3 (9 parallel) | 1 tool slot on each side (steel / carbide / rare earth alloy) | Item container above + tank below | Both tools required; fluid consumed continuously per tick |
| <ItemLink id="etcher" /> Etching machine | 3×3 (center mask slot, other 8 parallel) | Center mask slot (standard / high-resolution / multilayer) | Item container above + tank below | Mask required; fluid consumed continuously per tick |
| <ItemLink id="assembler" /> Assembly machine | 4×4 (16 slots, no parallel) | None | Item container above; tank below only when recipe needs fluid | Pressure group (0–999) like the hot chamber; fluid consumed per craft |

## Dedicated items

| Category | Item | Tier / stats |
|---|---|---|
| Electrode | <ItemLink id="graphite_electrode" /> Graphite Electrode (existing item) | Max temp 1800°C / +4°C/t / HP demand 64 |
| Electrode | <ItemLink id="tungsten_electrode" /> Tungsten Electrode | Max temp 2400°C / +7°C/t / HP demand 128 |
| Electrode | <ItemLink id="rare_earth_alloy_electrode" /> Rare Earth Alloy Electrode | Max temp 3000°C / +10°C/t / HP demand 256 |
| Mask | <ItemLink id="standard_mask" /> Standard Mask / <ItemLink id="high_resolution_mask" /> High-Resolution Mask / <ItemLink id="multilayer_mask" /> Multilayer Mask | Tier 1 / 2 / 3 (future recipes may require tier or item id) |
| Tool | <ItemLink id="steel_cutting_tool" /> Steel Cutting Tool / <ItemLink id="carbide_cutting_tool" /> Carbide Cutting Tool / <ItemLink id="rare_earth_alloy_cutting_tool" /> Rare Earth Alloy Cutting Tool | Tier 1 / 2 / 3 (future recipes may require tier or item id) |

## Arc furnace

- The left 1×3 electrode column only accepts items in the `arc_electrodes` tag and needs at least one; other items cannot be inserted. See the table above for electrode stats.
- **Temperature**: cap = highest installed electrode, heating rate and HP demand are summed. It heats every tick when network heat flow is sufficient, and cools naturally when unpowered / overloaded / below HP demand.
- Active slots subtract their recipe `temperature_draw` every tick; if temperature drops below a recipe's requirement, that slot stops and resets progress, so sustainable operation needs the heating rate to exceed the summed draw of active slots.
- **Dual output mode**: an item container above (chest / barrel / other mod containers) selects **sintering mode** for item-output recipes; a tank from this mod above selects **melting mode** for fluid-output recipes.

## Cutting machine

- Both left and right tool slots only accept tools in the `cutting_tools` tag (1 item each) and both must be filled.
- Requires an item container above and a tank from this mod below.
- If a recipe needs fluid, it drains continuously from the tank below every tick, summed across active slots; if the fluid is missing, wrong, or insufficient, progress of fluid-consuming slots **resets to zero**.

## Etching machine

- The center slot (index 4) of the 3×3 grid is the mask slot and only accepts masks in the `etch_masks` tag; the other 8 slots run in parallel. It does not run when the mask slot is empty or invalid.
- Requires an item container above and a tank from this mod below; continuous fluid consumption and progress reset follow the cutting machine rules.
- Recipes may require a specific mask item; otherwise any non-empty mask works.

## Assembly machine

- 4×4 (16) unordered input slots, single station (no parallel), intended for n-to-1 recipes.
- **Pressure**: defaults to 0; set with **sneak + shears right-click** (0–999), matching only recipes with the same pressure group to avoid recipe conflicts.
- Requires an item container above; a tank below is only required when the recipe needs fluid, which is consumed in one batch when the recipe completes.

## Recipe data layer

- Process recipes live in `data/<namespace>/recipe_data/process/*.json` (`type: "process"`) and support all four machine kinds plus `needed_mod` conditions.
- No built-in recipe entries are included in this version; machines stay idle until datapack recipes are added.
