---
navigation:
  parent: machines/machines-index.md
  title: Chip-line Process Machines
  icon: arc_furnace
  position: 7
categories:
  - machines
item_ids:
  - stellar_evolution:arc_furnace
  - stellar_evolution:cutter
  - stellar_evolution:etcher
  - stellar_evolution:assembler
  - stellar_evolution:graphite_electrode
  - stellar_evolution:tungsten_electrode
  - stellar_evolution:rare_earth_alloy_electrode
  - stellar_evolution:steel_cutting_tool
  - stellar_evolution:carbide_cutting_tool
  - stellar_evolution:rare_earth_alloy_cutting_tool
  - stellar_evolution:single_crystal_silicon
  - stellar_evolution:electronic_silicon
  - stellar_evolution:silicon_wafer
  - stellar_evolution:ilc_wafer
  - stellar_evolution:soc_wafer
---
# Chip-line Process Machines

Four single-block thermal-pressure consumers: Arc Furnace, Cutting Machine, Etching Machine and Assembly Machine. All use the 2px copper-frame look, connect through any face touching a copper pipe or copper block, and are crafted on a crafting table (see JEI).

## Heat load

- All four share a 1× base flow of **2,048 HP/t** with **no overclock cap**: time per craft = max(1 t, recipe ticks ÷ multiplier), at most one craft per slot per tick.
- DP occupancy = **resistance × network HP** (uncapped): Arc Furnace resistance **16**; Cutter / Etcher / Assembler **8**. Higher overclock costs more DP linearly.
- `min_flow_rate` is only a **start gate**, not a speed cap (defaults: Arc Furnace 2,048, others 1,024). Explicit gates: Single-Crystal Silicon 2,048; Electronic Silicon 4,096; CPU Wafer 2,048; SoC Wafer 4,096; tungsten / rare-earth electrode assembly 2,048.

## Machines and dedicated slots

| Machine | Input | Dedicated slots | External requirements |
|---|---|---|---|
| <ItemLink id="arc_furnace" /> Arc Furnace | 3×3, 9 parallel (melting mode: no parallel) | Left 1×3 electrode column (**all 3 must be filled**) | Item container above (sintering) or tank above (melting); melting mode supports multi-slot item inputs + up to 1 fluid input from a tank below |
| <ItemLink id="cutter" /> Cutting Machine | 3×3, 9 parallel | One tool slot on each side (both required) | Item container above + tank below |
| <ItemLink id="etcher" /> Etching Machine | 3×3, center is mask slot, other 8 parallel | Center mask slot (stained glass pane) | Item container above + tank below |
| <ItemLink id="assembler" /> Assembly Machine | 4×4, 16 unordered slots, no parallel | None | Item container above; tank below only when fluid needed; pressure 0–999 |

## Working animations

Played only while actually processing, frozen when idle; each machine moves differently:
- **Arc Furnace**: the three electrodes bob up and down out of phase, an arc on the furnace top flickers, and the melt behind the window slowly surges.
- **Cutting Machine**: the vertical saw blade spins fast around Z, the workpiece feeds along Z into the blade, and a coolant droplet drips down along Y.
- **Etching Machine**: the mask / wafer stage scans back and forth along X, the etchant in the window surges vertically, and the side plasma columns flow up and down.
- **Assembly Machine**: the placement head travels along X over the 4×4 tray, the twin front lifters rise and fall along Y, and a component feeds along Z.

## Electrodes, tools and masks

| Item | Temperature / heating | Heat flow demand | Durability |
|---|---|---|---|
| <ItemLink id="graphite_electrode" /> Graphite Electrode | 1800°C / +4°C/t | 512 HP/t | 256 |
| <ItemLink id="tungsten_electrode" /> Tungsten Electrode | 2400°C / +7°C/t | 2,048 HP/t | 1,024 |
| <ItemLink id="rare_earth_alloy_electrode" /> Rare Earth Alloy Electrode | 3000°C / +10°C/t | 4,096 HP/t | Unbreakable |

- Arc furnace electrodes: **all 3 slots must hold valid electrodes** or the furnace stops. Temperature cap = highest, heating rate = summed, **HP demand = highest (not summed)**. Item tooltips show all stats and durability.
- Each completed arc furnace recipe costs 1 durability on every installed damageable electrode; at 0 they break and clear the slot. Electrodes stack to 1.
- Tools have no tiers and stack to 1: <ItemLink id="steel_cutting_tool" /> Steel 128, <ItemLink id="carbide_cutting_tool" /> Carbide 512, <ItemLink id="rare_earth_alloy_cutting_tool" /> Rare-earth alloy unbreakable. Each completed cut costs 1 durability on both tools.
- Masks are any **stained glass pane** (`minecraft:*_stained_glass_pane`) placed in the etcher's center slot and **not consumed**; the color decides the wafer. The old standard / high-resolution / multilayer mask items were removed.

## Flow

```text
Quartz Dust ×3 + Carbon Dust ×2 —reactor→ Silicon Dust ×2
Silicon Dust ×32 —arc furnace (2200°C / 6000t / tungsten)→ Single-Crystal Silicon ×1
Silicon Dust ×30 + Gallium Dust ×1 + Arsenic Dust ×1 —hot chamber→ GaAs-Doped Silicon Dust ×32
GaAs-Doped Silicon Dust ×32 —arc furnace (2800°C / 7200t / rare-earth)→ Electronic Silicon ×1
Silicon ingot —cutter (four water tiers)→ Silicon Wafer —reactor doping→ P-Type / N-Type Silicon Wafer
P/N-Type Wafer + stained glass pane + photochemical —etcher (one step)→ wafer —cutter→ die → assembler→ chip
```

- **Carbon reduction**: `Quartz Dust ×3 + Carbon Dust ×2 → Silicon Dust ×2`; carbon dust uses the `stellar_evolution:carbon_dusts` tag (coal dust / charcoal dust / coke / graphite dust / petroleum coke). Reactor thermophilic band, flow ≥ 64 HP/t, 160t.
- **Arsenic Dust**: redstone metallurgy by-product — 35% from Decomposer ("Redstone ×3 + Hydrogen Peroxide"), 50% from Reactor ("redstone leach residue").
- **Arc furnace (sintering)**: Single-Crystal Silicon = Silicon Dust ×32 (2200°C / draw 6 / 6,000t / min 2,048 HP/t); Electronic Silicon = GaAs-Doped Silicon Dust ×32 (2800°C / draw 10 / 7,200t / min 4,096 HP/t).
- **Graphite electrode**: Assembly Machine at pressure 0: `Carbon Dust (carbon_dusts) ×4 + Copper Wire ×4 → Graphite Electrode ×1` (240t). The old hot-chamber needle-coke recipe was removed.

### Cutting yield (four coolant tiers)

| Coolant | Single-Crystal → Wafers | Electronic → Wafers | Wafer dicing |
|---|---|---|---|
| Ultrapure Water | Guaranteed 16 (max) | Guaranteed 32 (max) | Guaranteed `max_count` |
| Deionized Water | Guaranteed 12 (standard) | Guaranteed 24 (standard) | Guaranteed standard count |
| Distilled Water | 50% chance, 12 | 50% chance, 24 | 50% chance, standard count |
| Raw Water | 10% chance, 12 | 10% chance, 24 | 10% chance, standard count |

- Failed rolls still consume input, coolant and tool durability. Recipe field `coolant: {amount, max_count}`; `output.count` is the standard yield.
- In JEI, each coolant recipe is **expanded into 4 separate entries** (one per water tier), each showing its fluid, yield and chance.

### Water and photochemicals

| Fluid | Recipe (Reactor unless noted) |
|---|---|
| Distilled Water | **Sterilizer**: Water 1000 → 800 (200t, flow ≥ 224) |
| Deionized Water | Distilled Water 1000 + Ion Exchange Resin (catalyst) → 900 (mesophilic, ≥ 512, 300t) |
| Ultrapure Water | Deionized Water 1000 + PTFE (catalyst) → 800 (thermophilic, ≥ 1024, 400t) |
| Ion Exchange Resin | Styrene 500 + Sulfuric Acid 250 → ×1 |
| Phenol Resin | Phenol 500 + Formaldehyde 400 + Sulfuric Acid 50 → 500 mB (thermophilic, ≥ 256) |
| Isopropanol | Propylene 500 + Water 500 → 500 mB (thermophilic, ≥ 512) |
| PGMEA | Propylene 400 + Methanol 300 + Acetic Acid 300 → 500 mB (≥ 512) |
| DNQ Sensitizer | Naphthalene 250 + Nitric Acid 250 + Sulfuric Acid 250 → 250 mB (thermophilic, ≥ 1024) |
| Photoresist | Phenol Resin 500 + DNQ 150 + PGMEA 350 → 1000 mB (≥ 128) |
| TMAH Developer | Methanol 300 + Ammonia Solution 250 + Formaldehyde 150 → 500 mB (thermophilic, ≥ 512) |

### Doping (Reactor)

| Output | Input | Conditions |
|---|---|---|
| P-Type Silicon Wafer | Silicon Wafer ×1 + Boric Acid 250 + Ultrapure Water 250 | Thermophilic, ≥ 256, 360t |
| N-Type Silicon Wafer | Silicon Wafer ×1 + Phosphate ×1 + Ultrapure Water 250 + IPA 100 | Thermophilic, ≥ 512, 420t |

### Etcher: one step to a wafer

| Wafer | Mask (glass pane) | Input wafer | Fluid mB/t | Time | Min HP/t |
|---|---|---|---|---|---|
| <ItemLink id="ilc_wafer" /> ILC Wafer | Red | P-Type | Photoresist 2 | 200t | 1,024 |
| RAM Wafer | Green | P-Type | Photoresist 2 | 240t | 1,024 |
| CPU Wafer | Light Blue | P-Type | Photoresist 3 | 320t | 2,048 |
| NAND Wafer | Gray | N-Type | TMAH 2 | 220t | 1,024 |
| NOR Wafer | Pink | N-Type | TMAH 2 | 240t | 1,024 |
| <ItemLink id="soc_wafer" /> SoC Wafer | Yellow | N-Type | Hydrofluoric Acid 3 | 400t | 4,096 |

- The center slot only accepts the 16 stained glass panes in `etch_masks` and does not consume them. Recipes match input + installed mask, so changing the glass color changes the wafer; missing fluid resets consuming slots.

### Direct silicon-wafer etching (75%)

- A plain **Silicon Wafer** (undoped) + the same colored stained glass pane mask + the same photochemical from the table above etches the matching wafer (ILC / RAM / CPU / NAND / NOR / SoC) directly, skipping P/N doping; mask / fluid / time / min flow rate match the original recipe.
- Output 1 per run at **75% chance**: on failure nothing is produced, but the silicon wafer and already-consumed fluid are still spent (`output.chance: 0.75`; JEI marks the output chance).

### Dicing and assembly

| Wafer | Die | Standard / Ultrapure max |
|---|---|---|
| ILC | ILC Die | 8 / 12 |
| RAM | RAM Die | 16 / 24 |
| CPU | CPU Die | 8 / 12 |
| NAND | NAND Die | 16 / 24 |
| NOR | NOR Die | 8 / 12 |
| SoC | SoC Die | 4 / 6 |

- Assembly Machine (pressure 0, 200t, min 1,024 HP/t): `ILC Die ×2 + PCB ×1 + Gold Wire ×4 + Flux 100 mB → Chip ×1`.
- **SMD five-piece set (§143)**:

| Item | Base recipe (pressure 20 / ≥2,048 HP/t) | High-yield recipe (pressure 30 / ≥4,096 HP/t, PBI encapsulant) |
|---|---|---|
| SMD Resistor | Ceramic Plate + Carbon Dust + Gold Wire ×4 + Tin Dust ×2 + Phenol Resin 1,000 → ×16 | Ceramic Plate ×1 + Carbon Dust ×2 + Platinum Wire ×4 + Tin Dust ×2 + PBI 500 → ×32 |
| SMD Capacitor | Ceramic Plate + Gold Plate + Nickel Dust ×2 + Tin Dust ×2 + Phenol Resin 500 → ×8 | Ceramic Plate ×1 + Tantalum Plate ×2 + Nickel Dust ×4 + Tin Dust ×2 + PBI 500 → ×16 |
| SMD Transistor | N-Type Wafer + Gold Wire ×4 + Tin Dust ×2 + Phenol Resin 500 → ×16 | P-Type Wafer + GaAs-Doped Silicon Dust ×2 + Palladium Wire ×4 + PBI 500 → ×32 |
| SMD Inductor | Ceramic Plate + Copper Wire ×8 + Nickel Dust ×2 + Phenol Resin 500 → ×16 | Ceramic Plate + Palladium Wire ×4 + Rare Earth Magnet ×1 + PBI 500 → ×32 |
| SMD Diode | GaAs-Doped Silicon Dust ×2 + Gold Wire ×4 + Tin Dust ×2 + Phenol Resin 500 → ×16 | GaAs-Doped Silicon Dust ×4 + Nb-Ti Wire ×16 + PBI 1,000 → ×64 |

- Platinum / Palladium / Tantalum forms: the matching dust (×1) is melted into an ingot in the arc furnace (Pt / Pd 1,800°C, 400t; Ta 2,200°C, 500t; all ≥2,048 HP/t); Platinum / Palladium Ingots are rolled into Wire ×8 in the rolling mill, and Tantalum Ingots are pressed into Tantalum Plate ×1 in the die press (plate mold); ingots and nuggets convert 1 ingot ↔ 9 nuggets on a crafting table.
- **High-tier chips (§143, Assembly Machine, PBI encapsulant)**:
  - Processor: CPU Die ×2 + SMD Resistor ×8 + SMD Capacitor ×4 + SMD Transistor ×4 + Gold Wire ×4 + PBI 500 → ×1 (400t / pressure 30 / ≥4,096).
  - Memory Chip: RAM Die ×2 + SMD Capacitor ×8 + Palladium Wire ×4 + PBI 500 → ×1 (300t / pressure 25 / ≥2,048).
  - System Chip: SoC Die ×1 + SMD Resistor ×8 + SMD Capacitor ×4 + SMD Transistor ×4 + SMD Inductor ×2 + Gold Wire ×8 + PBI 1,000 → ×1 (500t / pressure 35 / ≥4,096).
  - Storage Chip: NAND or NOR Die ×2 + SMD Capacitor ×4 + Gold Wire ×4 + PBI 500 → ×1 (300t / pressure 25 / ≥2,048, two recipes).
- The assembler also crafts: tools (steel / hard alloy / rare-earth alloy plate ×4 + steel gear ×1 at pressure 0 / 10 / 20); electrodes (tungsten rod / rare-earth rod ×2 + copper or gold wire ×4 at pressure 10 / 20, min 2,048 HP/t); graphite electrode (above); Cryostat (Vacuum Chamber ×1 + BSCCO Rod ×8 + Platinum Wire ×16 + Thermostat ×8 + Ultrapure Water 1,000, 400t / pressure 25 / ≥2,048).

## Recipe data layer

- `data/<namespace>/recipe_data/process/*.json` (`type: "process"`): 54 entries — Arc Furnace 8, Cutter 8, Etcher 12, Assembler 26.
- Common optional fields `min_flow_rate` / `base_flow_rate`; cutter `coolant`; etcher `output.chance` ((0, 1], default 1, etcher only); assembler inputs support `tag` (e.g. `carbon_dusts`, `item` is the JEI display representative) while outputs reject `tag`; arc furnace accepts legacy single `input` (sintering) or new `inputs` array + optional `fluid` (melting mode, at most 1 fluid).
- JEI has four categories (Arc Furnace / Cutter / Etcher / Assembler) sharing the client snapshot; recipe text is kept minimal: "duration X t" plus "flow ≥ Y HP/t" (Arc Furnace adds temperature and "Sintering" / "Melting" mode; Assembler keeps "Pressure N"); small corner badges at the bottom-left of each slot show output chance, not-consumed (mold / mask / catalyst), fluid amount and "/t" for per-tick fluids (tooltips still explain them).
