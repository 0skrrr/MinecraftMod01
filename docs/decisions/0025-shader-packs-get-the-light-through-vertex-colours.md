# 0025 — Shader packs get the light through vertex colours

**Status: accepted for light colours with shader packs (issue #71).**

## Context

Lamp colours, flicker and the light of a layer are part of Minecraft's lightmap ([decision 0024](0024-lamps-colour-the-eye-and-switch-the-world.md)). A shader pack doesn't read the lightmap. It only takes the numbers for block light and sky light, and calculates colours of its own. So all of this was lost.

There are hundreds of packs and each has its own way to calculate light. Oskar wants the mod to work with shader packs in general.

## Decision

- **The tint goes into the colour of each vertex.** Iris rewrites every shader of a pack before it is compiled. After that step, the names of the inputs are the same for all packs. The mod wraps the vertex colour in a function. Packs multiply this colour with the texture, because grass, leaves and dyed things need it.
- **Only the difference to vanilla is added.** The function calculates the light that Minecraft would show with and without the DNA, and divides one by the other. The torches of a pack keep their own warmth, and places without changes are multiplied by exactly 1.
- **The tint never makes anything brighter.** Several packs squeeze two colour values into one number, and a value over 1 spills into its neighbour. In Bliss this drew blue and pink spots. Where a layer is brighter than vanilla, the hue is kept and the brightness isn't.
- **Nothing is written for a single pack.** There is no list of packs and no setting.
- **Iris stays optional,** like Sodium: a mixin config of its own in which nothing is required. If a new Iris moves a hook, the colours are gone and the game still starts.

## Alternatives considered

- **Changes for each pack.** They would look best, but every update of a pack could break them, and all other packs would get nothing.
- **A coloured filter over the finished picture.** It works with every pack without exception. It would also colour the sky, the sun and rooms that no lamp reaches.
- **Uniforms that packs can read.** Pack authors would have to know this mod.
- **Coloured block light like in Complementary's own settings.** It exists in few packs, and each does it differently.

## Consequences

- The light has the right colour, but every pack decides how strong it looks. In packs with orange torches, green lamps look more yellow than without shaders.
- Colours depend on the light at each corner of a block, so they stop where the lamp light stops. Reflections and bounced light take them on in packs that calculate them from the colour of the blocks.
- The formula of Minecraft's lightmap exists a second time in this mod. When Minecraft changes `lightmap.fsh`, `ShaderPackTint` must follow.
- The build compiles against Iris (LGPL-3.0), and nothing of it is in the jar.
