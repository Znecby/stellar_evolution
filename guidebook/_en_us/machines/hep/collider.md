---
navigation:
  parent: machines/machines-index.md
  title: Collider
  icon: collider
  position: 33
categories:
  - machines
item_ids:
  - stellar_evolution:collider
---
# Collider

The only machine that requires **two beam streams powered at the same time**; while running it also sprays a muon stream outward.

<BlockImage id="collider" scale="6" />

<GameScene zoom="4" background="transparent" interactive={true}>
  <Block id="stellar_evolution:collider" x="0" y="0" z="0" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="0" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:beam_pipe" x="2" y="1" z="2" p:stream="1" p:east="true" p:west="true" />
  <Block id="stellar_evolution:accelerator_ring" x="0" y="2" z="0" />
  <BoxAnnotation color="#ee3333" min="2 1 0" max="3 2 3">Two beam streams</BoxAnnotation>
  <BoxAnnotation color="#5CA7CD" min="0 2 0" max="1 3 1">Accelerator ring</BoxAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Operation

- Beam-beam collision: the recipe requires both streams connected at the same time and both full.
- Each required stream accumulates progress on its own; materials are consumed and the product comes out only when both are full.
- It also acts as a `StreamEndpoint` outputting a muon stream outward, which beam pipes can carry on.

## Accelerator ring

Place <ItemLink id="accelerator_ring" /> against the collider; they are scanned and counted (max 16). Once the count reaches the recipe threshold, the "batch exotic matter / batch antimatter" recipes unlock.

## Notes

- Only one stream connected → the recipe does not start.
- Wrong types on the two streams → no recipe match.
- The collider is both a consumer and a source; Jade shows demand and output at the same time.
