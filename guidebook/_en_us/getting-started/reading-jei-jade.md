---
navigation:
  parent: getting-started/getting-started-index.md
  title: Reading JEI and Jade
  icon: minecraft:spyglass
  position: 4
---
# Reading JEI and Jade

## JEI

Machine recipes all live in the matching JEI categories, grouped by production line:

- Bio-processing, petrochemical, coal chemistry, ore processing, fission, fusion, high-energy physics
- Beam recipes show the "particle stream type" as a special ingredient

This book does not repeat the recipe tables; when it says "see JEI", JEI is the reference.

## Jade

Aim at a block in the thermal pressure network and Jade shows three lines:

1. **Energy bar**: `occupancy / capacity DP`
2. **Heat flow rate**: transmitters show the network value, generators show the output value, consumers show the effective value
3. **Status**: OK / Heat-pressing / Stopped / OVERLOADED

## Commands

- `/se thermal`: scan the thermal pressure network starting from the block under your crosshair
- `/se large`: view a large machine's thermal pressure connection and logistics containers
- `/se large recipes`: list the recipes available to the current machine
- `/se petro recipes` / `/se petro machine`: petrochemical / coal chemistry recipes and machine status
- `/se hep recipes` / `/se hep machine`: cyclotron recipes and machine status

## This book

- The left-hand table of contents is ordered "Getting Started → Mechanics → Machines → Examples → Reference".
- Hold **G** over an item tooltip to jump to its page.
- The search box in the book supports full-text search; Chinese text is indexed by Chinese word segmentation.
