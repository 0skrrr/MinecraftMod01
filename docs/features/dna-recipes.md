# DNA for recipes

Every layer changes a few recipes. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0008](../decisions/0008-recipes-follow-their-ingredients.md).

## Which recipes count

**Recipes belong to the ingredients, not to the table.** Layer 5 logs follow layer 5's recipes on any station in any dimension, and Overworld logs follow the vanilla recipes inside layer 5.

| Ingredients | Result |
|---|---|
| All vanilla | The vanilla recipe and a vanilla item |
| All of one version | That version's recipe, and a result of that version with its numbers |
| Different versions, or vanilla mixed with a version | Nothing, until hybrids exist (build step 7) |

This covers the crafting grid, crafters, furnaces, blast furnaces, smokers, campfires, stonecutters and smithing tables. Two ingredients of one version that no recipe wants can still make something the layer [invented](inventions.md). Fuel isn't an ingredient. What is left in a crafting grid, such as an empty bucket, keeps the version too.

A result is never larger than its version's stack size. If layer 5 planks don't stack, a log gives one.

## Genes

| Gene | Recipes that have it | Limits |
|---|---|---|
| Result | All | The result of any other recipe |
| Amount | All that make a new item | 1 to 99, and at most the result's vanilla stack size |
| Cooking time | Furnaces and campfires | 1 to 1200 ticks |
| Ingredient 1 to 5 | Crafting | The same ingredient of another crafting recipe |
| Ingredient | Each kind of furnace, campfires | An ingredient of the same station |
| Template, base, addition | Smithing | The same slot of another smithing recipe |

A removed gene is always filled again, by [guessing](dna.md#guessing) from the most similar recipes. A cherry door that lost its result makes cherry signs, and coal ore that is no longer known to smelt into coal is mistaken for deepslate coal ore. Results are rarely guessed right, because hardly two recipes make the same thing. In layer 1, 34 of 1,497 recipes are different, in layer 30 about half of them and in layer 300 nearly all.

So a recipe "vanishes" when its result or an ingredient is replaced: the old combination makes something else or nothing.

- **Equal ingredients change together.** All the planks in a door are one gene. A recipe's sixth and later different ingredients never change.
- **Ingredients stay at their station.** Clients only let known items into campfires and smithing tables, so a borrowed ingredient from elsewhere could never be put in.
- **Stonecutter inputs don't change,** because clients list the stonecutter's buttons themselves. The button shows the vanilla result, and the result slot shows the real one.
- **Recipes that keep the ingredient's data have no amount gene.** Dyeing a shulker box keeps its content, so a higher amount would duplicate it.
- **Special recipes don't change,** such as repairing, fireworks, armour trims and dyeing leather. Their results still get the version.
- **If two recipes of a version accept the same ingredients,** the first one by id wins, unless it would destroy stored items.
- **Crafting never destroys stored items.** A shulker box or bundle with something inside only works in recipes that give a shulker box or bundle with the same content. In any other recipe it makes nothing until you empty it. Two full ones never go into one recipe. To change this rule, change `StoredItems`.

## How it is built

| Part | Job |
|---|---|
| `RecipeFacts` | One recipe as data, read with Minecraft's own recipe format |
| `RecipeGenes` | The genes of all recipes, and writing changed values back |
| `JsonChoice` | A gene for a part of a recipe that is swapped as a whole. [Trades](dna-trades.md) use it too |
| `RecipeVersions` | The entry point. One per loaded set of recipes, so `/reload` starts fresh |
| `VersionedRecipes` | All recipes of one version |
| `VersionedCrafting`, `VersionedSmithing` | Give results and leftovers the version of the ingredients |
| `StoredItems` | Skips recipes that would destroy what an ingredient stores |
| `IngredientVersions` | Finds the version that all ingredients share |
| `RecipeManagerMixin` | Every station looks up recipes in `RecipeManager`, so this one place covers them all |
| `StonecutterMenuMixin` | The exception: the stonecutter picks from a list instead |

Results and ingredients are not numbers. Each such gene is a number that points into the sorted list of all values the gene has in vanilla, so the same `MutationEngine` handles them.

Before a recipe is assembled, the ingredients are turned back into vanilla ones, and the result gets the version afterwards. That way a netherite sword gets its own durability instead of the diamond sword's.

Recipes exist only on the server. Clients see the result slot and need no packet. Vanilla ingredients only cost a check of their versions. A version's recipes are built when something of that version is first crafted. On a test server that took 20 to 100 ms, and about a second at layer 10,000.

A recipe that can't be read as data keeps its vanilla form, and the log says so.

## Known limits

- The recipe book shows vanilla recipes and may fill the grid with items of different versions, which make nothing.
- Shift-clicking an item into a furnace only works for vanilla furnace inputs. Placing it by hand or with a hopper works.
- Experience from a furnace is always the vanilla recipe's.
- Containers from other mods that hold items count as full too. They make nothing unless they are in the shulker box or bundle item tag.
- A bucket left over from fuel, and loot cooked by fire, use vanilla recipes. The loot still gets its version.
- Recipe types added by other mods ignore versions.
- NeoForge names some ingredients differently from Fabric. A world moved between loaders could get a few different recipes.
