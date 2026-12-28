---
navigation:
  parent: reference/reference-index.md
  title: Chemistry overview
  icon: coke
  position: 7
item_ids:
  - stellar_evolution:coke
  - stellar_evolution:coal_dust
  - stellar_evolution:charcoal_dust
  - stellar_evolution:urea
  - stellar_evolution:calcium_carbide
  - stellar_evolution:calcium_hydroxide
  - stellar_evolution:activated_carbon
  - stellar_evolution:needle_coke
  - stellar_evolution:graphite_electrode
  - stellar_evolution:pvc
  - stellar_evolution:rosin
  - stellar_evolution:cellulose_acetate
  - stellar_evolution:nitrocellulose
---
# Chemistry overview

Coal chemistry and wood chemistry share the existing Coke Oven, Gasifier, Distillation Tower, Reformer, Synthesis Tower, Polymerizer, Reactor and Hot Chamber. JEI has a "Chemistry Overview" info page; the condensed version is below.

<GameScene zoom="3" background="transparent" interactive={true}>
  <Block id="stellar_evolution:coke_oven_controller" x="0" y="0" z="0" />
  <Block id="stellar_evolution:gasifier" x="3" y="0" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="4" y="0" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="3" y="1" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="4" y="1" z="0" />
  <Block id="stellar_evolution:gasifier_shell" x="3" y="0" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="4" y="0" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="3" y="1" z="1" />
  <Block id="stellar_evolution:gasifier_shell" x="4" y="1" z="1" />
  <Block id="stellar_evolution:distillation_tower" x="6" y="0" z="0" />
  <Block id="stellar_evolution:distillation_tower_shell" x="7" y="0" z="0" />
  <Block id="stellar_evolution:distillation_tower_shell" x="6" y="1" z="0" />
  <Block id="stellar_evolution:distillation_tower_shell" x="7" y="1" z="0" />
  <Block id="stellar_evolution:distillation_tower_shell" x="6" y="0" z="1" />
  <Block id="stellar_evolution:distillation_tower_shell" x="7" y="0" z="1" />
  <Block id="stellar_evolution:distillation_tower_shell" x="6" y="1" z="1" />
  <Block id="stellar_evolution:distillation_tower_shell" x="7" y="1" z="1" />
  <Block id="stellar_evolution:synthesis_tower" x="9" y="0" z="0" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="10" y="0" z="0" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="9" y="1" z="0" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="10" y="1" z="0" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="9" y="0" z="1" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="10" y="0" z="1" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="9" y="1" z="1" />
  <Block id="stellar_evolution:synthesis_tower_shell" x="10" y="1" z="1" />
  <BoxAnnotation color="#ee3333" min="0 0 0" max="1 1 1">Coke Oven</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="3 0 0" max="5 2 2">Gasifier</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="6 0 0" max="8 2 2">Distillation Tower</BoxAnnotation>
  <BoxAnnotation color="#915dcd" min="9 0 0" max="11 2 2">Synthesis Tower</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Coal chemistry

| Stage | Input → Output | Machine |
|---|---|---|
| Dry distillation | Coal ×4 → Coke ×2 + Coal Tar + Coke Oven Gas | [Coke Oven](../machines/industry/coke-oven.md) |
| Gasification | Coke / Coal Dust / Coal Tar + water → Syngas; coke / Charcoal Dust → Producer Gas | Gasifier |
| Coal liquefaction | Coal Dust + water → Coal Water Slurry → Coal Liquefied Oil → distillation (late-game crude replacement) | Slurry Mixer / Synthesis Tower / Distillation Tower |
| Tar refining | Coal Tar → benzene + phenol + naphthalene + bitumen | Distillation Tower |
| Coking | Bitumen → needle coke + light oil | Cracking Furnace |
| Graphitization | Any carbon dust (coal / charcoal / coke / graphite dust / petroleum coke) + copper wire → <ItemLink id="graphite_electrode" /> | Assembly Machine |
| Calcium carbide | Coke + calcite → <ItemLink id="calcium_carbide" /> | Cracking Furnace |
| Acetylene | Calcium carbide + water → acetylene + <ItemLink id="calcium_hydroxide" /> | Synthesis Tower |
| PVC | Acetylene + hydrochloric acid → vinyl chloride → <ItemLink id="pvc" /> | Synthesis Tower → Polymerizer |
| Syngas derivatives | Syngas → Clean Syngas / methanol / SNG / synthetic jet fuel / urea | Reformer / Synthesis Tower |

- All 9 Polymerizer plastic / rubber recipes (PVC, bakelite, nylon, PMMA, PTFE, silicone rubber, CR / NBR / SBR) consume **oxygen** (about 250 mB per output item).
- Activated carbon is made by activating coke / coal dust / charcoal dust, and is used to purify syngas and for Fischer-Tropsch catalysis.
- Grind coal / charcoal in the Crusher first (1 in, 1 out); gasification, slurry and activated carbon all take dust, not whole blocks.
- Urea is synthesized from ammonia solution + carbon dioxide and can be returned to farmland as fertilizer.
- Coke oven gas is a GAS fuel: burn it directly in the [Combined-Cycle Gas Turbine](../machines/generators/combined-cycle-gas-turbine.md).

## Wood chemistry

| Stage | Input → Output | Machine |
|---|---|---|
| Dry distillation | Logs ×4 → Charcoal ×3 + Wood Tar + Wood Vinegar + Turpentine | [Coke Oven](../machines/industry/coke-oven.md) |
| Wood tar distillation | Wood Tar → creosote + bitumen + <ItemLink id="rosin" /> | Distillation Tower |
| Wood vinegar distillation | Wood Vinegar → acetic acid + methanol + acetone | Distillation Tower |
| Cellulose | Wood Sawdust + acetic acid → <ItemLink id="cellulose_acetate" />; + nitric acid → <ItemLink id="nitrocellulose" /> | Reactor |
| Furfural | Wood Sawdust + sulfuric acid → furfural → furfuryl alcohol | Reactor |
| Welding flux | Rosin + ethanol → welding flux | Reactor |
| Fuel | Turpentine → industrial engine MEDIUM; turpentine + nitric acid → turpentine-nitric acid (rocket) | Synthesis Tower |

- Wood gas is merged into producer gas and is not registered separately.
- Besides wood dry distillation, turpentine can also be made from "naphtha + logs" in the Synthesis Tower (likewise without fungus stems).
- Carbon fiber is reserved for an equipment upgrade line and is not covered yet.

## Strategic elements (§142)

- **PGM sludge**: leaching Monazite Concentrate (hydrochloric acid) always yields 1 sludge plus a 50% extra, with a 35% Strontium Dust byproduct; rare-earth separation (centrifuge) now also yields Lanthanum Dust.
- **PGM processing**: sludge + phosphoric acid 500 → activated sludge; activated sludge ×2 + aqua regia 1000 → Pt-Pd / Ru-Rh / Ir-Os rich concentrates; then **centrifuge** pair splits: Pt-Pd + hydrochloric acid + ammonia + hydrogen → Platinum + Palladium dust; Ru-Rh / Ir-Os + hydrochloric acid + chlorine → the two metal dusts; each split recovers 250 mB hydrochloric acid. Phosphoric acid = phosphate + sulfuric acid + water; aqua regia = nitric acid 250 + hydrochloric acid 750.
- **Bismuth**: 35% byproduct of Lead Concentrate Sand leaching. **Coltan** (deep overworld / Moon): ore → raw → sand → concentrate (HCl leach) → hydrofluoric + sulfuric acid leach → Niobium + Tantalum dust.
- **Polybenzimidazole (PBI)**: nitrobenzene + hydrogen → aromatic diamine monomer; benzene + methanol + oxygen + sulfuric acid → aromatic diester monomer; both monomers polymerize in the Polymerizer → PBI + phenol.
- **Bedrock fallback (chance byproducts)**: s1 heavy 20% Tantalum Dust; s2 heavy 20% each of the six PGM dusts; s3 rare-earth 25% Lanthanum Dust / 15% Strontium Dust; s4 sulfide 20% Bismuth Dust. Low-yield fallback, not a replacement for the Monazite / Lead / Coltan main lines.
- **BSCCO casting (§143 / §144)**: Arc furnace melting mode (tank above + oxygen from tank below, no parallel, 9-slot multi-item input): Bismuth Dust ×2 + Strontium Dust ×2 + Calcium Hydroxide ×2 + Copper Dust ×3 + Oxygen 2,000 → Molten BSCCO 1,440 mB (= 10 ingots, 144 mB/ingot); Polymerizer: Molten BSCCO 720 + Nitrogen 1,000 → Nitrogen 500 + BSCCO Ingot ×5 (Ceramic Plate catalyst, not consumed). §144 removed BSCCO Alloy Dust and the dust→ingot recipe, §147 removed BSCCO Alloy Gear; BSCCO keeps 4 forms (ingot / plate / rod / wire); the Molten BSCCO texture is recolored from the steam animation strip. Downstream: Strong Magnetic Cavity (assembler: Rugged High-Speed Steel Welding Plate ×6 + BSCCO Plate ×4 + Tantalum Plate ×2 + Superconducting Coil ×6 + Nitrogen 1,000), Cryostat (assembler: Vacuum Chamber + BSCCO Rod ×8 + Platinum Wire ×16 + Thermostat ×8 + Ultrapure Water 1,000), Accelerator Ring / ADS / Collider (hot chamber).

## Fuels

The 30 fuels are assigned by grade to the Burning Engine, Industrial Combustion Engine, Combined-Cycle Gas Turbine and Aerospace Rocket Engine; see the [fuel table](fuels.md) for full values.

## Examples

- [Coal / wood chemistry line](../example-setups/coal-wood-line.md): Coke Oven → Gasifier → Combined-Cycle Gas Turbine.

## Tips

- The coal and wood lines share the Coke Oven; only the input differs.
- Keep intermediates that have no downstream yet (vinyl acetate, creosote, furfural, etc.) instead of hunting for a use.
- Trust JEI for exact recipes, yields and cycles.
