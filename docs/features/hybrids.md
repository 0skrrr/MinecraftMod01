# Hybrids

Ingredients from different layers can be crafted together. The result is a **hybrid**: a [version](dna.md#versions) of its own that takes each piece of its DNA from one of its ingredients. The reasons are in [decision 0023](../decisions/0023-hybrids-are-versions-with-a-family-tree.md).

## Making one

Two layer 300 planks and an Overworld stick make a hybrid sword.

1. **Find the recipe.** The recipes of every version among the ingredients are tried, the most common version first. If layer 300 has lost the sword recipe, the Overworld's still works. A tie is decided by the text of the version, so it is always the same.
2. **Line up the parents.** They are the layer 300 sword with a share of 2/3 and the normal sword with 1/3.
3. **Inherit.** Every number, behaviour, recipe gene and pixel comes from one parent. The share is the chance to pass a piece on.

| Ingredients | Result |
|---|---|
| All of the same version, also the same hybrid | That version. This isn't a mix |
| Different versions | A hybrid |
| Different versions, one of them mixed 8 times | Nothing |

- **The same ingredients always give the same hybrid** in a world. Only the amounts count, not the places in the grid, and 2 to 1 is the same as 6 to 3.
- **More of an ingredient passes on more,** and it keeps everything it passed on before.
- **What is left in the grid keeps its own version.** A layer 5 milk bucket leaves a layer 5 bucket.
- **Fuel isn't an ingredient,** and furnaces and stonecutters have only one, so only crafting grids, crafters and smithing tables make hybrids.

## Using one

A hybrid behaves like any other version. It can be placed, broken, smelted and mixed again. Nine hybrid ingots make a hybrid block that turns back into the same ingots. A deeper layer that finds one in a build copies it and mutates the copy.

**[Inventions](inventions.md) can be hybrids too.** If the ingredients come from different layers, each of those layers may recognise its own invention in them. A hybrid invention takes each trait from an ancestor that has an idea for that slot, so it never turns into "Nothing".

A hybrid also has recipes of its own, inherited from its parents. That is why a block made of hybrid ingots can be something else entirely.

## Limits

- **8 mixes.** A hybrid has one mix more than its most-mixed ingredient. Copying doesn't reset the count. After 8 mixes it still crafts with identical items.
- **48 entries in a family tree.** Each vanilla ancestor and each run of layers is one entry. Ancestors with the smallest shares are forgotten first. If only one is left, the result is that version.

## Saved text

A hybrid is written as `(mixes:share*parent|share*parent)`, followed by the layers that changed it since. Shares are parts of 10,000.

| Text | Meaning |
|---|---|
| `(1:6667*1-300\|3333*vanilla)` | Mixed once, 2/3 layer 300 and 1/3 Overworld |
| `(1:5000*1-31\|5000*vanilla),33` | The copy that layer 33 made of a hybrid |

Text from players in creative mode is checked while it is read. More than 64 entries, more than 8 mixes or a parent with too many mixes is refused.

## How it is built

| Part | Job |
|---|---|
| `Mix` | The family tree: how often something was mixed, its ancestors and their shares |
| `Inheritance` | Which ancestor passes on a piece |
| `VersionText` | Reads and writes versions |
| `IngredientVersions` | Counts the versions among the ingredients |
| `RecipeVersions` | Tries the recipes of each version and gives the result its hybrid version |
| `MutationEngine`, `PicturePainter`, `Imagination` | Put DNA, pictures and ideas together from the parents before they apply further layers |

What a thing is still [recognised by](dna.md#clues) is inherited as well, so a copy of a hybrid is guessed as well or as badly as its parent.

`Inheritance` uses `StrictMath`, because `Math.log` may differ between computers and then clients would see other blocks than the server.

## Known limits

- Anvils, grindstones, looms, cartography tables and brewing stands don't use recipes, so they don't make hybrids.
- An ancestor that several ingredients share counts a little less than it should, because only its largest share is kept.
- The recipe book shows vanilla recipes. A mix can give something else.
- The first hybrid with a new version takes as long as [building that version's recipes](dna-recipes.md#how-it-is-built).
