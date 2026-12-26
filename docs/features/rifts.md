# Rifts

A rift is a seam 1 pixel wide between two blocks, with no border, that you can see through into the Backrooms. Touching it moves a player into another layer, at the same coordinates or the nearest free spot to them. Another rift near there leads back.

## How it behaves

| Kind | Where | How you enter |
|---|---|---|
| Floor rift | On the seam between two floor blocks, 1 to 10 blocks long | Touch it: walk onto it, fall or jump into it |
| Wall rift | On the seam between two wall blocks, 1 to 10 blocks high | Touch it, for example by walking into the wall |

- Any contact counts, from every side. If the blocks around a rift are dug away, the seam hangs in the air, and touching it with any part of the body still works. So does standing still with the seam inside you.
- Position, view direction, speed and fall distance carry over. A fall into a floor rift deals no damage, because the fall simply continues on the other side. You do take it when you land there.
- If the same coordinates are inside a block, you arrive a little higher or in the nearest corridor. See [Safe arrival](hallways.md#safe-arrival).
- Every rift stores its target layer, picked once: 80% lead to layers 1 to 10, 19% to layers 11 to 100, and 1% to layer 300 or deeper, with no fixed bottom. A rift inside a layer never leads back to that same layer. Target layers are created on arrival, see [Layers](layers.md).
- Spectators, dead players and players riding something don't enter. Mobs and items don't either.
- A rift stays where it is when the blocks around it change. It never expires.
- Rifts open in water as well as in air, so they also turn up in flooded caves and in ocean monuments. Swim into them.

## The other end

Every rift between the Overworld and a layer, or between two layers, has another end that leads back.

- **It opens near the matching coordinates.** If the same seam fits there, it is used. Otherwise it is the nearest floor or wall seam that fits, in sight of the spot where a player arrives, at most 8 blocks away sideways and 3 up or down. It can be shorter than the rift it belongs to, and a floor rift can have a wall rift as its other end.
- **It opens when somebody goes through,** or earlier for a rift in the Overworld: once the place in its target layer is loaded, one attempt every 5 seconds opens it without anybody having used the rift. So you can run into the other ends of Overworld rifts while exploring a layer. This never happens in sight of a player and never loads the place.
- **Going back ends beside the original rift,** not at the surface. If that place has been filled in, you arrive like from a passage: on the surface of the Overworld, or in the nearest free spot of a layer.
- **You don't bounce back.** After a trip no rift takes you until you have landed and your body is clear of every rift by 0.1 block. The same holds after joining the server or respawning. In water, on a ladder or while flying you count as landed.
- If no seam fits near the arrival spot, the rift stays one-way until the next trip or attempt. A rift that an operator places in the Nether or the End always stays one-way.
- Rifts from older versions get their other end in the same way.

## Natural spawning

Rifts open on their own only in worlds that have the Backrooms, see [World type](world-type.md).

The Overworld makes one attempt every 2.5 minutes, and a layer makes one every 10 minutes, as long as there are players in it: pick a random player, pick a random spot 24 to 96 blocks away and up to 32 blocks higher or lower, and place a rift only if all of this holds:

1. The spot is air or water, and a rift fits near it in at least one direction. It can be anywhere: under the open sky, on a hillside, on the sea floor, in a cave or in a building.
2. The surrounding chunks are already loaded. An attempt never loads or generates chunks.
3. There is no other rift within 8 chunks.
4. No player has a clear line of sight to any part of the rift. View direction is ignored on purpose, so turning around quickly or using the third-person camera can't catch a rift appearing.

To find a rift that fits, the spot is first moved down to the floor, at most 10 blocks. From there the finder tries six rifts in random order: one in the floor along each axis, and one in the nearest wall in each of the four directions, at most 10 blocks away. The first that fits is made as long as there is room, up to a random length. A step in the terrain one block high counts as a wall. "Fits" means the same as for the command: air or water in front, and full block faces behind. Snow, grass and flowers in front of a surface therefore keep rifts out.

Measured at 11 places in one Overworld, with 6000 attempts from the surface and 6000 from each of two caves below it, about 1 in 13 attempts succeeds, both on the surface and underground. That is roughly one new rift per 35 minutes. It varies with the land, from 1 in 7 to 1 in 53. For a player standing in plains, a desert or a forest, about 5 in 6 rifts open under the sky. At sea most open under water or in the caves below. Most rifts are 1 to 4 blocks long, because natural ground is uneven. An attempt took 0.01 ms on average and 21 ms at worst.

In a layer about 1 in 3.5 attempts succeeds, because hallways have walls and floors everywhere. That is why layers try less often. The result is about the same: one new rift per 35 minutes.

Rifts spawn in the Overworld and in layers, not in the Nether or the End.

## Placing one by hand

Operators only. `position` is the open block in front of the surface, air or water, and the rift starts at that block's north-west corner.

```
/backrooms rift place floor <position> <x|z> <length> [layer]
/backrooms rift place wall <position> <north|south|west|east> <length> [layer]
```

The direction of a wall rift is the side it faces, so a rift on a wall south of you faces `north`. Without a layer, one is picked the same way as for natural rifts. The command never tells you which.

## Finding the closest one

Operators only.

```
/backrooms rift locate
```

It names the closest rift in the dimension you are in and the distance to the nearest part of its seam, height included. Click the coordinates to get a teleport command to the open block in front of the rift. It works for natural and hand-placed rifts, also in chunks that aren't loaded.

Rifts open over time instead of being generated with the world, so the command finds only rifts that are already open. If there are none, it says so. It never tells you the target layer.

## How it is built

| Part | Job |
|---|---|
| `RiftSeam` | The visible geometry, and the test whether a moving body touches it |
| `Rift` | A seam, its target layer, the seam of its other end, and whether it is a way back |
| `RiftData`, `RiftIndex` | Saves the rifts of one dimension and finds them by chunk |
| `RiftPassage` | Notices that a player enters a rift and sends them on their way through `LayerTravel` |
| `OtherEnds`, `OtherEndFinder` | Opens the other end of a rift and finds the seam for it |
| `RiftArrivals`, `RiftTraveller` | Finds the spot beside the original rift, and keeps players from bouncing back |
| `RiftSpawner`, `RiftSiteFinder` | Natural spawning |
| `RiftSync`, `RiftsInChunkPayload`, `ClientRifts`, `RiftRenderer` | Sending and drawing |

### Why it is built this way

- **Saved data instead of chunk attachments.** Each dimension has one `data/backrooms/rifts.dat`. Both loaders offer chunk attachments, but in different formats, and a world would lose its rifts when moved between Fabric and NeoForge. Rifts are rare enough that one small file per dimension is fine.
- **One hash lookup for most moves.** Every rift is listed under each chunk from which it can be touched. A move looks up only the chunks it passes through, which is one unless the player is at a chunk border. Looking up only the chunk where the move ends would miss rifts that a very fast player flies through.
- **The check runs on the server, between movement validation and fall damage.** That is the only moment when the new position is trusted and the fall distance is still intact. The client never reports touching a rift.
- **Whole movements are tested, not just positions,** so a player falling several blocks per tick can't skip through a rift. Floor and wall rifts share this one test. The contact zone reaches 0.05 blocks out of the surface, because a wall or floor stops the body right at the seam.
- **Speed comes from the previous movement.** The last movement before contact is cut short by the floor or wall, so the faster of the last two is used for each axis.
- **Rotation is sent as "unchanged" instead of a number.** Otherwise mouse movement during the network delay would snap back.
- **The client only receives `RiftSeam`.** The target layer is never sent, so nobody can read it from the network.
- **Saved data uses the `SAVED_DATA_COMMAND_STORAGE` data fixer type.** Saved data needs a vanilla type, and this one leaves unknown content alone.

### The view through the seam

The seam doesn't show the real target layer. The client doesn't have that world, and drawing it would mean rendering two worlds at once. Instead `RiftRenderer` draws the seam with the dark oak plank texture of the mansion hallways, dimmed, and `RiftView` picks each corner's texture spot as if the planks were a wall 3 blocks behind the surface. Seen straight on, the wall sits right behind the slit. Seen from the side, it shifts the other way, so the slit reads as an opening rather than a painted line.

- The texture comes from the player's own game at runtime, so no Mojang file is in the jar.
- The seam is cut into pieces of 1/8 block, because the texture's position is only exact at the corners.
- At a grazing angle the wall would move infinitely far away, so the stretch is capped.
- Minecraft hides the back of a surface, and which side is the back depends on the order of its corners. `SeamPiece` orders them for the side the viewer is on, so a rift whose surrounding blocks are gone can be seen from behind and from below too. While the blocks are there, they hide that side.
- A real view, with the target layer's own blocks, is proposed in the [mod description](../mod-description.md#rifts).

### The cut to black

Minecraft shows a loading screen during every dimension change. When the new dimension is a layer, `LevelLoadingScreenMixin` draws it as plain black without text. It lasted 0.5 to 0.8 seconds in testing when the player was the first to enter a layer, because its hallways have to be built first. Taking a passage up from layer 1 to the Overworld shows the normal loading screen. Opening a saved world inside a layer still shows the normal progress screen.

### A trap in `handleMovePlayer`

The method calls `doCheckFallDamage` twice, once for accepted moves and once for rejected ones. The order of the two calls in the compiled class **differs between Fabric and NeoForge**, because NeoForge recompiles the game. Selecting "the first call" therefore picks the wrong one on Fabric. `ServerGamePacketListenerImplMixin` selects the first call after `setOnGroundWithMovement`, which only accepted moves reach. In 26.3 this code moved to `handlePlayerPositionChange`, so the mixin names both methods. 26.4 calls `updateFallDistanceAndCheckFallDamageForClientControlledEntity` instead, also twice, so it has a mixin of its own that is built the same way.
