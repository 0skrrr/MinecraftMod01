# DNA for using creatures

Every layer changes what happens when a player right-clicks one of its creatures. Versions and the way a layer mutates are described in [DNA and versions](dna.md), the library of actions in [DNA for behaviour](dna-behaviour.md), and the bodies of creatures in [DNA for creatures](dna-creatures.md). The reasons for this part are in [decision 0015](../decisions/0015-clients-know-the-version-of-creatures.md).

## What counts as using

Using is everything a mob itself does when you right-click it: giving milk or stew, being sheared, ridden or tamed, opening its trades or its inventory, sitting down on command. A layer changes all of it at once.

These always stay as usual:

- **Feeding an animal,** so animals of every layer can still breed and grow.
- **Leads, name tags and spawn eggs,** and cutting leads or armour off with shears.
- **What the item in your hand does by itself,** such as dyeing a sheep.
- **Sneaking with an item in hand** skips a changed mob and only uses the item, as with [blocks](dna-behaviour.md#triggers).

## Actions

| Action | Setting |
|---|---|
| Set on fire, freeze, teleport, launch, echo, throw away, pull closer, hurt, disarm, and all effects | As for [contact](dna-contact.md#actions) |
| Give milk | Needs an empty bucket in either hand |
| Carry you | Needs a mob without a rider. You can't steer it |
| Open a crafting table, stonecutter, loom, cartography table, grindstone, smithing table, anvil or ender chest | Closes when the mob dies or gets too far away |

Milk and stew have the version of the creature, also from cows, goats and mooshrooms that didn't change.

## Genes

Each creature has an action and a strength for being used, which work like the [genes of blocks](dna-behaviour.md#genes): each is removed with a 1% chance per layer and then guessed from similar creatures. All creatures start with "as usual". A cow that lost it gets it back when it is mistaken for a creature that is used through the same code.

Of 90 kinds of creatures, this many changed, on average over 5 test worlds:

| Layer | Do nothing when used | Do something new |
|---|---|---|
| 1 | 0 | 0 |
| 10 | 1 | 1 |
| 30 | 4 | 3 |
| 100 | 18 | 17 |
| 300 | 37 | 39 |

## How it is built

| Part | Job |
|---|---|
| `ContactGenes`, `Contact` | The genes, next to those for hits and touches |
| `CreatureUse` | Called by the mixins. It runs a changed action, or says that the game should do its own thing |
| `CreatureAccess` | Lets a menu belong to a creature instead of a block |
| `CreatureSync`, `CreatureVersionPayload` | Tell clients the version of each creature they see |
| `MobMixin`, `PlayerMixin` | The places where a mob and the item in hand answer a right-click |
| `MilkedMobMixin` | Gives milk and stew their version |

**Clients know the version of creatures.** A player's own computer guesses at once what a right-click does and shows it before the server answers. Without the version, it would fill the bucket at a cow that gives no milk any more. The server sends the version when a player starts to see a creature, and only for creatures that aren't vanilla. The client uses it to decide whether the mob answers, and to draw [how it looks](dna-looks.md). The action itself runs only on the server.

**NeoForge shears mobs through the shears,** and Fabric through the mob. `PlayerMixin` holds the shears back for changed mobs, so that both behave the same.

## Known limits

- Armour stands can't change what using them does.
- Using a creature changes as a whole. A cow can't lose its milk but keep something else.
- A tamed pet of a changed kind can't be told to sit. Wolves and cats still can while you hold their food.
- Boats, minecarts, item frames and other things that aren't mobs don't change.
