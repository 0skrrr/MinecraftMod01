# DNA for minds

Every layer changes what its mobs want and how they find their way. Versions and the way a layer mutates are described in [DNA and versions](dna.md), and the bodies of mobs in [DNA for creatures](dna-creatures.md). The reasons for this part are in [decision 0012](../decisions/0012-minds-lose-drives-and-gain-urges.md).

## Drives

A drive is a reason to do something. Each one is a gene with a 1% chance per layer to be lost. A lost drive is [guessed](dna.md#guessing) from the most similar creatures. If they still have it, it comes back. If one of them has an [urge](#urges) in its place, the creature gets that urge. A layer that no longer recognises the creature leaves nothing behind in half of the cases, and otherwise a random urge.

| Drive | What goes when it is lost |
|---|---|
| Fear | Panicking, fleeing from enemies and from the sun |
| Hunt | Picking a victim |
| Revenge | Hitting back, defending owners and villages |
| Love | Breeding |
| Appetite | Following food, eating grass, begging |
| Company | Following parents, owners, herds and caravans, villagers meeting |
| Errands | Going to a certain block, such as a bed, a crop or a nest, and villagers working |
| Wandering | Walking or swimming around |
| Curiosity | Looking at players and looking around |

Swimming up, sitting when told to, a creeper's fuse and the attack itself belong to no drive and always stay.

**A drive can come back as something else.** Monsters and peaceful mobs mean different things by some drives, so each drive has a closest urge. A pig that is mistaken for a zombie doesn't get the zombie's own way of hunting, but the urge to hunt players.

Every creature has all nine genes, also for drives it never had. A zombie that loses its love shows nothing, but the urge that replaces it does.

## Urges

| Urge | What it does |
|---|---|
| Flee from players, others or its own kind | Runs away when one is within 10 blocks |
| Follow players, others or its own kind | Walks after the nearest one and stops close to it |
| Hunt players, others or its own kind | Chases the nearest one and bites. A creature without an attack of its own does 1 heart of damage |
| Stare at players | Stands still and looks at you |
| Creep up on players | Comes closer, but only while no player looks at it |
| Face a wall | Walks to the nearest wall and stands with its face to it |
| Seek light, seek darkness | Walks to a brighter or darker place |
| Run around | Runs without a goal |
| Hop | Jumps now and then |

An urge has the rank of the drive it replaces: one in place of fear interrupts nearly everything, one in place of curiosity almost nothing. It lasts at most 30 seconds and then rests for 5, so other wishes get their turn. Fleeing doesn't rest. Pets that were told to sit, villagers that trade and sleeping mobs don't follow urges. The usual rules for victims apply: creative players, a pet's own owner and players in a peaceful world aren't hunted.

## Finding the way

| Gene | What it covers |
|---|---|
| Walls | Solid blocks, fences and leaves |
| Doors | Open and closed doors |
| Water, lava, fire | Also the blocks next to water and fire |
| Thorns | Cacti, berry bushes and other blocks that hurt |
| Snow | Powder snow |
| Extra drop | How far it dares to drop: from never to 16 blocks. Usually 3 |
| Climbing | How high it steps up without jumping: 0 to 2.5 blocks |

Lost ones are guessed from similar creatures too. All but extra drop and climbing are attitudes:

- **Lost:** it no longer notices. It plans its way straight through walls, lava or fire and walks into them. A creature that lost doors also can't open them any more, which is the villager that has lost its idea of doors.
- **Avoids:** it goes there only when every other way is much longer.
- **Refuses:** it never goes there. For doors, that includes open ones.
- **Opens:** only for doors. It opens and closes wooden doors like a villager.

Walls can only be lost or avoided, because every creature refuses them already.

## How it is built

| Part | Job |
|---|---|
| `Drive`, `Urge`, `Terrain`, `Attitude` | The library in `features/minds` |
| `Mind` | What changed for one creature, as data |
| `UrgeGoal`, `JourneyGoal` and the goals based on them | How each urge works |
| `ImplantedGoals` | The goals a mind adds to a mob |
| `MindGenes` | Genes for all of it, and the mind that follows from a creature's DNA |
| Mixins in `mixin/minds` | Ask the mind before a goal starts, a behaviour starts, a path is planned or a door opens |

**Lost drives are blocked, not removed.** Minecraft adds and removes some goals while a mob lives, for example when a skeleton gets a bow. A block works for those as well. Goals are recognised by their class, so goals of mobs from other mods that extend the game's own take part.

**Each mob keeps its mind in a field.** Planning one path asks for hundreds of costs, so looking the mind up by version each time would be too slow. The field is set at birth and again whenever the mob gets another version, such as when it is loaded.

**Some mobs think with a brain instead of goals:** villagers, piglins, hoglins, axolotls, frogs, goats, allays, wardens and a few more. For them a lost drive blocks a whole activity, such as panicking or fighting, or a behaviour that has its own class, such as breeding. While an urge moves such a mob, the brain's own walking and looking targets are cleared, so the two don't pull in different directions.

**Cost.** 1,376 mobs of all kinds with completely changed minds took 70 to 85 ms per tick in one crowded place, against 75 to 87 ms for the same crowd with vanilla minds. An urge looks for something to do at most once per second.

## Known limits

- Mobs with a brain keep wandering and looking around when they lose those drives, because Minecraft gives those behaviours no name to recognise them by. Their fight and revenge are one: both go with the hunt drive.
- Goals that only one kind of mob has, such as a bee's flowers, a squid's fleeing or an enderman's freezing, belong to no drive and always stay.
- Slimes, magma cubes, ghasts, phantoms and bats can lose drives but don't get urges, because they don't walk along paths. Squids and shulkers get them but can hardly follow them.
- Wide mobs, such as cows and pigs, can open doors but don't fit through them.
- What a mob does to you when it hits or touches you is part of [DNA for contact](dna-contact.md).
