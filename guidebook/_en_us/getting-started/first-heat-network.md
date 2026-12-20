---
navigation:
  parent: getting-started/getting-started-index.md
  title: Your first thermal pressure network
  icon: copper_pipe
  position: 1
---
# Your first thermal pressure network

Goal: get one consumer up to temperature.

## 1. Craft copper pipes and copper blocks

Craft <ItemLink id="copper_pipe" /> in JEI. Use vanilla copper blocks for the copper blocks — in this system they act as **intermediate conductors**.

<Row>
  <ItemImage id="copper_pipe" scale="4" />
  <BlockImage id="minecraft:copper_block" scale="4" />
</Row>

## 2. Place a generator

Place a <ItemLink id="heat_engine" /> on top of an **item container** (a chest or barrel) and put any furnace fuel inside. The engine no longer requires a lit furnace below it; it only stops when the fuel runs out.

<BlockImage id="heat_engine" scale="6" />

## 3. Deliver the energy to a consumer

Run copper pipes from the engine to a **copper block**, then place a small consumer (furnace, barrel, or mechanical soil) against the copper block. Small consumers **cannot connect directly to copper pipes** — they must go through a copper block. Large machines can use a copper block or bottom-row copper pipes; single-block processing machines (crusher, welding machine, steel furnace, stone generator, mining drill, etc.) accept copper pipes on any face.

<GameScene zoom="5" background="transparent" interactive={true}>
  <Block id="stellar_evolution:heat_engine" x="0" y="0" z="0" />
  <Block id="minecraft:chest" x="0" y="-1" z="0" />
  <Block id="stellar_evolution:copper_pipe" x="1" y="0" z="0" p:east="true" p:west="true" />
  <Block id="stellar_evolution:copper_pipe" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="minecraft:copper_block" x="3" y="0" z="0" />
  <Block id="minecraft:furnace" x="4" y="0" z="0" p:lit="true" />
  <BoxAnnotation color="#5CA7CD" min="3 0 0" max="4 1 1">Copper block</BoxAnnotation>
  <BoxAnnotation color="#82CD5C" min="4 0 0" max="5 1 1">Consumer</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

Common starter consumers: furnace / smoker / blast furnace, barrel, and <ItemLink id="mechanical_farmland" />.

## 4. Read the numbers

Point at a block in the network and Jade shows three lines:

1. Orange energy bar: `occupancy / capacity DP`
2. `Heat flow N HP/t`
3. State (normal / running / stopped / overloaded)

You can also run `/se thermal` to scan the whole network starting from the block you are looking at.

## Common mistakes

- A consumer touching a copper pipe instead of a copper block → not connected to the network.
- Treating a **mechanical pipe** as a copper pipe → mechanical pipes only carry items/fluids and never join the thermal network.
- No container below the engine, or no furnace fuel in it → the engine stops and heat flow is 0.
- Too many consumers on one network → occupancy exceeds capacity and every consumer stops (overload).
