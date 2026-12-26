# Backrooms: mod description

This is the living description of what the mod should be. It changes whenever the idea changes.

- **Decided** comes from 0skrrr and stays until they change it.
- **Proposed** is a suggestion that nobody has agreed to yet.

## The idea in one paragraph

Under your world there is another world, and under that one another, without end. Every layer is built by the same rules. It has its own hallways, and it copies the interesting places from the layer above at the same coordinates: villages, monuments, outposts and the things players built. It also copies everything those places are made of, and every copy is damaged. Parts of each block, item, creature and even fire are deleted, and something that never saw the original fills in the gaps with whatever it imagines. One layer down, a door is slightly wrong. Three hundred layers down, nothing works the way you know it.

## Pillars

| Pillar | Status | What it means |
|---|---|---|
| Infinitely recursive | Decided | Layers go on forever, and every layer copies only the layer directly above it |
| Same rules everywhere | Decided | No layer is special. Layer 300 is made the same way as layer 1 |
| Inspired by Kane Pixels | Decided | Slow dread, empty architecture and found footage, not an arcade monster mod |
| Extremely optimised | Decided | The mod costs almost nothing while nobody is near a rift or inside a layer |
| It looks like Minecraft | Decided | The Backrooms are made of Minecraft's own architecture, such as woodland mansion hallways. They are not yellow office rooms |
| Everything can mutate | Decided | Blocks, items, entities, fire and anything else in the game are described as data and can be damaged and refilled |
| Things keep their home layer's rules | Decided | A block from layer 31 still works like a layer 31 block in layer 32 or layer 300 |
| Grown from vanilla | Proposed | Nothing new is drawn by hand. Every strange block, creature or mechanic grows out of vanilla through damage and repair |
| Never explained in game | Proposed | No quest text, no level names and no sanity bar. Players work out the rules themselves |

## Layers

**Decided**

- **The Backrooms are a world type.** A player picks them when creating a world. Other worlds have no Backrooms. See [World type](features/world-type.md).
- There is one world of layers, and every layer follows the same rules.
- Coordinates are 1:1 with the Overworld on every layer.
- Each layer has its own **core structure** of hallways and rooms. See [Hallways](#hallways).
- Where the layer above has a **point of interest** at the same coordinates, the layer adds a copy of it. Examples are villages, ocean monuments, pillager outposts and player-built structures.
- Layer 1 looks at the Overworld. Layer 2 looks at layer 1, layer 3 at layer 2, and so on forever.
- Each layer runs everything it contains through the mutation engine. See [The mutation engine](#the-mutation-engine).
- Layers copy only points of interest. Hallways, rooms and passages are never copied, because each layer makes its own.
- Layers use the full height of the world, with floors of hallways stacked from bottom to top. That way a rift at any height leads somewhere.
- The floors don't touch. About 10 blocks of solid material separate one from the next.
- **Every block a player placed is copied,** even a single torch. There is no minimum size for a build.
- **Copies are snapshots.** A part of a layer is copied when someone first visits it, and never updated afterwards. Layer 1 may hold your base as it was weeks ago.
- **Chests are copied with their items.** The items are cursed like everything else in that layer, and the chest itself can be too damaged to use.
- **Valuable blocks are copied too.** A diamond block in layer 5 isn't a normal diamond block. It is layer 5's cursed variant, and every layer has a different one.
- **Layers get flatter with depth.** After many copies there is less difference in height between the blocks. See [Wear](features/wear.md).
- **Blocks lose their place.** In deep layers blocks aren't in the same positions any more, and some have strange rotations and sizes.
- **Mobs and other entities are copied as well,** but only from build steps 5 and 6 on.

**Proposed**

- **Buildings flatten more slowly than land,** so a village in layer 300 is still a village.
- **Crooked blocks only look crooked.** You walk on them and click on them as on ordinary blocks.
- **Generated structures are known without generating terrain.** The world seed tells the mod where villages, monuments and outposts are, so a layer can find them even in Overworld areas nobody has explored. No Overworld chunks have to be generated.
- **Player builds are found by tracking placed blocks.** The mod remembers which blocks players placed, in a compact form per chunk.
- **Moved blocks stay tracked.** A placed block pushed by a piston, or sand and gravel that fall, still counts as placed at its new position.
- **Player builds stand in small halls.** A copied build gets a small room cut out of the hallways around it, so it can be seen and walked around.
- **Points of interest stand in halls.** A copied structure stands in one huge dark hall cut out of the hallways, and the corridors open straight into it. The hall's ground follows the land the structure stood on. Upper floors become balconies with ladders down. Structures that are buried in the Overworld, such as strongholds, stay sealed in solid material, and you have to dig to find them.
- **A layer exists only once someone visits it.** Layer 300 is computed when a player first arrives and costs nothing before that.
- **Things placed in a layer also count as points of interest** for the layer below. A base built in layer 5 turns up, damaged, in layer 6.

## Things keep their home layer's rules

**Decided**

- Nothing changes when it moves to another layer. A layer 31 block placed in layer 32 keeps its layer 31 rules.
- This covers items, placed blocks, mobs, fire and fluids. Layer 31 fire in layer 32 keeps spreading as layer 31 fire.
- Items from different layers don't stack, even if they look identical. The game never explains why, so it is a quiet clue.
- World rules such as gravity, hunger and light stay with the place. They affect everyone who is in that layer.
- Players don't mutate. This is the rule for now and may change in a later version.
- **Each layer mutates what is really there.** If a layer 31 block is placed in layer 32, that block doesn't change. When layer 33 copies it, layer 33 takes the layer 31 block's data and mutates that, instead of using its own ordinary version.

**Proposed**

- **It also works with the Overworld.** A normal sword stays normal in layer 40, and a layer 40 sword stays strange in the Overworld.
- **The copy is a version of its own.** Layer 33's copy of a layer 31 block is different from ordinary layer 33 blocks, so the two don't stack.

## Hallways

**Decided**

- The hallways are not yellow. They look like they belong in Minecraft, for example like the corridors of a woodland mansion.
- They contain places where you can travel between layers. See [Passages](#passages).

**Proposed**

- **Built from the game's own pieces.** Minecraft stores the woodland mansion as 73 separate pieces, such as corridor floors, carpets, walls, doors and rooms. The mod can join those pieces endlessly, in ways the real mansion never would.
- **Other styles in other areas.** Trial chambers, ancient cities, bastions and villages are stored as pieces too. Walk far enough and the mansion corridor turns into a different building.
- **Wrong as a building, not just as a colour.** There are no windows to the outside, no entrance and no end. Doors open onto walls, and the same room turns up again.
- **The look drifts with depth.** Hallways are made of mutated blocks like everything else, so layer 1 looks like a mansion and layer 300 looks like something that was once described as one.

## The mutation engine

**Decided**

- Everything inside a layer is described as data and examined in full: blocks, items, entities, fire and anything else in the game. That includes textures, models, states and rotations, behaviour and recipes.
- The engine changes this data. It never rewrites or generates real code. See [decision 0002](decisions/0002-everything-as-data.md).
- **Pruning:** random parts are removed, but the game must keep running. A function might no longer be called, a limit might disappear, part of the texture might be wiped, or a recipe might vanish.
- The amount removed is set as a percentage. The default is **1% per layer**, and it can be changed in the settings.
- **Filling:** the pruned version is handed to something that has never seen the original. It really tries to guess how the thing was before: its looks, its numbers, its behaviour and everything else. The more is forgotten, the worse the guesses get, until it makes up complete nonsense. It can invent new mechanics, blocks, items, recipes, effects and interactions, and change things like villager pathfinding or models.
- Layer 2 prunes and fills layer 1's versions, layer 3 does the same to layer 2's, and so on forever.

At 1% per layer, about 90% of the original is left in layer 10, 37% in layer 100 and 5% in layer 300. Higher values make deep layers equally random, so going deeper would stop mattering.

**What can mutate (decided: anything; the details are proposed)**

| Thing | Examples of what can be damaged or invented |
|---|---|
| Blocks | Texture, shape, hardness, light, rotation, what happens when you use or step on it |
| Items | Texture, stack limit, durability, food value, what using it does |
| Entities | Model parts, size, speed, health, sounds, drops, trades, what it wants and how it finds its way |
| Fire | How fast it spreads, what it burns, what it leaves behind, its colour, whether water stops it |
| Fluids | How far and which way they flow, what they do to you, what they turn into when they meet |
| Effects and enchantments | Strength, duration, what they actually do |
| Recipes, loot and trades | Ingredients, results, amounts |
| World rules | Gravity, fall damage, hunger, breathing, light, sounds |

**Mobs can grow and shrink enormously (decided),** and both are equally likely. The proposed limits widen with depth, from half and double in layer 1 to 1/16 and 16 times in layer 300. Giants need open space, so in narrow rooms they stay small.

Examples of results: fire that doesn't burn but freezes, a villager that has lost its idea of doors and walks into walls, or a chest that opens a crafting table.

## Rifts

Rifts are the way into the layers.

**Decided**

- A rift is a thin line along the edge where two blocks meet, exactly 1 pixel wide, with no border.
- You can see through it into the Backrooms. For now this is a painted depth view: a dark hallway wall that seems to sit a few blocks behind the seam and shifts as you move.
- It can be horizontal or vertical, and from 1 to about 10 blocks long.
- Touching a rift takes you through, from any side: walk, fall or jump into it. That still works when the blocks around it are gone.
- Rifts can open anywhere, above ground and below, wherever one fits into a floor or a wall.
- You arrive at the same coordinates in the Backrooms.
- Each rift leads to one specific layer, chosen when the rift spawns. That can be layer 300, and you have no way of telling.
- Rifts work both ways. Where you arrive, another rift leads back to the one you came through.
- The other end of an Overworld rift is in its layer even when nobody has gone through it, so you can run into it while exploring.
- For now, most rifts lead to layers 1 to 10, some to layers 10 to 100, and very few to layer 300 or deeper.
- Your view direction is preserved, and the change should feel seamless.

**Proposed**

- **A faint hum** when you are close.
- **A real view through the rift.** Instead of the painted wall, the server sends the blocks behind the rift in its target layer, and the client draws them through the slit. Every rift would then show its own place. It costs network, memory and drawing time, so it has to fit the performance targets.
- **When they appear:** never while someone is looking.
- **Safe arrival:** if the matching position is inside solid blocks, the mod moves you to the nearest open hallway.
- **Speed and falling carry over,** so jumping into a floor rift means you are still falling on the other side.
- **Rifts exist inside the layers too,** leading to other layers, deeper or shallower.

## Passages

Passages are places in the hallways that lead to another layer. Rifts get you into the Backrooms at an unknown depth, and passages let you move around once you are there.

**Decided**

- The mansion-style hallways contain places that allow travel between layers.
- How far they lead depends on the passage. Some lead to the next layer, and some are long drops that skip a few layers.

**Proposed**

- **Every layer has them,** because every layer follows the same rules.
- **They look like part of the building:** a staircase, a trapdoor, a ladder shaft or a door at the end of a corridor. The mansion's own pieces already include staircase rooms.
- **Stairs, ladders and doors lead one layer up or down.** They exist on both sides. A staircase down from layer 31 is the staircase up from layer 32, at the same coordinates, so you can go back the way you came.
- **Long drops only go down.** You can see that a shaft is deep, but not how many layers it skips, and you can't climb back up.
- **Going up from layer 1 leads to the Overworld.**
- **They are uncommon,** so finding one matters.

## Crafting

**Proposed**

- **Recipes belong to the ingredients.** Layer 31 planks follow layer 31's recipes on any table. If layer 31 lost a recipe, its planks can't be used for it anywhere.
- **The station only decides how you craft.** A layer 31 furnace may be faster or go out at random, but normal ore in it still gives a normal ingot.
- **Ingredients from one layer** give a normal result from that layer.
- **Ingredients from different layers** give a hybrid. See below.

### Hybrids

**Decided**

- Ingredients from different layers can be mixed into a hybrid.
- The same ingredients always give the same hybrid, so players can discover good combinations and share them. Crafting again doesn't roll new dice.
- Something can be mixed at most **8 times**. Without a limit, an automatic crafter could create new versions forever and fill up the save file.

**Proposed: how a hybrid is made**

1. **Find the recipe.** The game checks the recipes of every layer involved. If they disagree about the result, the layer with the most ingredients wins.
2. **Line up the parents.** For a sword made from layer 31 planks and a normal stick, the parents are the layer 31 sword and the normal sword.
3. **Inherit piece by piece.** Each piece of DNA comes from one parent: each number, each behaviour and each pixel. A parent with more ingredients passes on more.
4. **Save the family tree.** The hybrid becomes a version of its own, with all of its parents in its history.

**Proposed: more rules**

- **Hybrids can be mixed again.** Nine mixed ingots make a hybrid block, which turns back into nine hybrid ingots that can be mixed further.
- **How mixes are counted.** A hybrid has one mix more than its most-mixed ingredient. Crafting with identical versions doesn't count as a mix.
- **At 8 mixes** an item still crafts with identical ones, but it no longer mixes with anything else.
- **Layers treat hybrids like anything else.** A layer that finds one in a build above copies its data and mutates it.
- **Fuel isn't an ingredient.** It affects how something burns, not what comes out.

## Building the mutation engine

**Decided:** everything is described as data. The reasons, and why real code is not rewritten, are in [decision 0002](decisions/0002-everything-as-data.md). The rest of this section is proposed.

### Everything gets DNA

Each thing in the game gets a description made of two parts:

- **Facts, read automatically from the game:** texture pixels, model, states, numbers such as hardness or health, sounds, recipes and loot.
- **Behaviour, as a list of small building blocks,** each made of a trigger, an action and settings. For example:
  - Block: "when stepped on, apply an effect for 5 seconds"
  - Entity: "when a player is within 16 blocks, move towards them"
  - Fire: "every few ticks, spread to a burnable neighbour"

Blocks, entities and fire all share one library of building blocks. That means the filler can give a behaviour to something that never had it: planks that follow you, or a cow that spreads like fire.

### Pruning and filling

- **Pruning** deletes building blocks, settings, model parts and pixels.
- **Filling** sees only what remains, and guesses from the things that are most alike. See [decision 0018](decisions/0018-gaps-are-filled-by-guessing-the-original.md). When it no longer recognises a thing, it adds building blocks from the library, changes settings, paints pixels in the style of the remaining texture, and invents new blocks, items, creatures and recipes.
- **Nothing can crash the game.** Every building block is safe on its own, and settings are kept within limits. For example, a block that spreads can only spread a certain amount per tick.
- **Each step is deterministic.** The same seed, layer and input always give the same result, so the server and every client get the same answer without sending it.

### How the changes appear in game

- **Everything has a version.** Oak planks are still saved as oak planks and a cow is still a cow, but the game also knows which version they are. A version is the list of layers that mutated it. Ordinary layer 3 planks are "1, 2, 3". A layer 31 block copied by layer 33 is "1 to 31, then 33".
- **Versions are made only when needed.** An unusual version exists only if someone really brought that block there and a deeper layer copied it.
- **Only exceptions are stored.** A block without a note is the ordinary version for the layer it is in. Only brought-in blocks and their copies need a note. Items and entities always carry their version with them.
- **New inventions use spare slots.** The mod registers a fixed pool of spare blocks, items and entity types once, at startup. Each layer assigns its own inventions to those slots, so a slot only means something together with its version.
- **Textures and models load when they are needed.** Versions from several layers can be on screen at once, so the game loads only the ones near the player and drops them when they are gone.

### An optional AI step for later

An AI could be used as an offline tool that suggests **new building blocks or combinations as data**. Every suggestion would be checked against a strict format, and no code from an AI would ever run.

## Getting out

**Proposed**

- You can't tell which layer a rift leads to, so finding your way back is the game.
- There are three ways home: go back through the rift you came from, climb through passages, usually one layer at a time, or risk another rift that might take you deeper.
- Because coordinates match 1:1, distance counts. Walk 500 blocks inside a layer and you come out 500 blocks from where you entered.
- If you die inside, you respawn normally and your items stay where you died.

## Threats

**Proposed**

- Most of the time you are alone, and emptiness is the main threat.
- Danger mostly comes from the mutations themselves: a block that hurts you, a villager that walks wrong, or a recipe that makes something it shouldn't.
- The deeper you go, the less you can trust anything.

## Sound and picture

**Decided**

- Sounds and lights mutate like everything else: the sounds of blocks, mobs and items, and the way lamps shine.
- There is no VHS look. Other mods already do that.

**Proposed**

- No music. Only room tone, light hum and distant noises made from vanilla sounds, damaged by the mutation engine too.
- Flickering lights get an off switch for photosensitive players. Important sounds have subtitles.

## Multiplayer

**Proposed**

- All players share the same layers.
- The server decides everything that affects play: where rifts are, which layer they lead to and how things mutate. Clients compute the same mutations from the seed instead of downloading them.
- The server owner sets the mutation percentage and how rare rifts are.

## Performance targets

**Decided:** the mod must be extremely optimised.

**Proposed way to get there**

- Check for rifts only in chunks that contain one, never by scanning the world.
- Compute a layer's version of something the first time it is needed, then cache it.
- Keep a limit on how many layers' textures are loaded at once, and reuse identical ones.
- Limit how much mutated behaviour may run per tick, so no invention can slow the game down.
- Load only the layers that have players in them.
- Generate and copy each chunk once, spread over several ticks, then save it like a normal chunk.
- Measure it: set a millisecond budget per tick for each feature, and test against it before release.

## Platforms

**Decided:** Minecraft 26.1, 26.3 and 26.4 on Fabric, Quilt (through the Fabric jar) and NeoForge, with 26.3 as the most important one. See [decision 0001](decisions/0001-supported-loaders.md) and [decision 0026](decisions/0026-one-source-tree-for-several-minecraft-versions.md).

## Not in this mod

**Proposed**

- Numbered wiki levels, almond water and hand-made monster lists.
- Names, characters, logos or footage from Kane Pixels' series. The mod takes inspiration from the mood and uses its own story.
- Loud jump scares.
- Mojang textures or code inside the mod's jar. Mutations are made at runtime from the player's own copy of the game, so no Mojang files are distributed.

## Known hard parts

- **The mutation engine.** It is the heart of the mod and the biggest job. Vanilla behaviour has to be mapped onto building blocks by hand, so it will grow over many versions instead of covering everything at once.
- **Endless layers.** Minecraft normally defines its dimensions before the world loads. The mod has to create a dimension for a layer at the moment someone first enters it. Fabric libraries already do this, and NeoForge needs the same.
- **Seamless travel.** Minecraft reloads the client's world when a player changes dimension. Seeing through a rift into another layer would mean rendering two worlds at once, which conflicts with the performance goal. Current answer: the rift shows a painted view instead of the other world, and a very short cut to black hides the switch. A real view is listed under [Rifts](#rifts) as proposed.
- **Mixing layers.** Because things keep their home layer's rules, one room can hold blocks from many layers. Minecraft expects each block type to look and behave the same everywhere, so every place that looks up a block's behaviour or texture has to ask for its version first. That lookup has to be extremely fast.

## Build order

**Proposed**

1. **Rifts:** a working rift between the Overworld and a single empty layer, including the target layer stored in each rift.
2. **Endless layers:** create a layer's dimension when someone first enters it.
3. **Hallways and passages:** the core structure generator, and travel between neighbouring layers.
4. **Points of interest:** copy generated structures first, then everything players placed, from the layer above. Mobs and entities are left out until steps 5 and 6.
5. **DNA for facts:** describe textures, numbers and recipes as data, then prune and fill them. Versions are part of this step, because adding them later would break saved worlds.
6. **DNA for behaviour:** blocks first, then fire and fluids, then entities, then world rules.
7. **Hybrid crafting:** mix items from different layers. Before this step, mixed ingredients don't craft anything.
8. **Inventions:** new blocks, items and creatures in the spare slots.
9. **Atmosphere:** sounds and lights.

## Open questions

None right now.
