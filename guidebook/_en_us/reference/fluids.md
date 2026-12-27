---
navigation:
  parent: reference/reference-index.md
  title: Fluids
  icon: minecraft:water_bucket
  position: 4
---
# Fluids

Fluid buckets are all in the creative "Fluids" tab; in survival, move them with buckets / tanks / machine pipes.

| Line | Examples | Use |
|---|---|---|
| Bio-processing | Biomass Slurry, Fermentation Broth, Ethanol, Enzyme Solution, Nutrient Medium, Biogas | Bio-processing line |
| Petrochemical | Crude Oil, Naphtha, Reformate, Gasoline, High-Octane Gasoline, Leaded Gasoline, Diesel, Aviation Kerosene, Rocket Fuel | Fuel / plastics / rubber |
| Air separation | **Liquid Air, Nitrogen, Argon, Helium** (helium is the same fluid as in the fission line) | Ammonia synthesis / argon welding / air separation byproducts |
| Coal chemistry | Coal Tar, Syngas, Clean Syngas, Coke Oven Gas, Producer Gas, SNG, Dimethyl Ether, Synthetic Jet Fuel, BTX Aromatics, Naphthalene, Acetylene, Vinyl Chloride, Vinyl Acetate, **Coal Water Slurry, Coal Liquefied Oil** | Coking / gasification / calcium carbide / PVC / fuel / coal liquefaction |
| Wood chemistry | Wood Tar, Wood Vinegar, Turpentine, Creosote, Furfural, Furfuryl Alcohol, Turpentine-Nitric Acid, Furfuryl Alcohol-Nitric Acid, Ethanol-LOX | Wood dry distillation / distillation / rocket fuel |
| Fuels | 30 liquid / gas fuels | See the [fuel table](fuels.md) |
| Fission | Uranium Hexafluoride, helium, etc. | Fuel cycle |
| Ore processing | Sulfuric Acid, leachate, etc. | Ore processing |
| Bedrock | Isotope solvents, extraction liquid | Infinite resources |
| Welding | **Welding Flux** (borax + water), **Argon** | Welding Machine; oxygen is no longer used for welding |

## Notes

- The Steam / supercritical steam fluids exist only so JEI can show recipes; actual steam travels through the pressure pipe data network.
- Crude Oil can be swum in / floats you like water, but do not use it as a water source.
- Store fluids in a [tank](../machines/industry/tank.md): copper 8 buckets per block, steel 32 buckets per block, hardened 128 buckets per block; machine pipes connect to any face, but **copper pipes never connect to tanks**.
- Oxygen is produced by **water electrolysis** in the Decomposer (with a Gold Rod catalyst): water 1 000 mB → hydrogen 1 000 + oxygen 500; it requires the thermophilic high-temperature band and a heat flow rate ≥ 64 HP/t. It is now mainly used for combustion / gas boosting, nitric acid and rocket fuel, and no longer for welding.
- Welding flux is produced by the **Slurry Mixer**: borax ×1 + water 500 → welding flux 500.
- Argon is produced by a **Stainless Steel Grate + Distillation Tower**: liquid air 5 000 → nitrogen 3 840 + oxygen 1 050 + argon 100 + helium 10; the grate supplies gas only in the Overworld, and only when any face touches an air block.
