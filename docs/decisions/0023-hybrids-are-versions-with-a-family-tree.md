# 0023 — Hybrids are versions with a family tree

**Status: accepted for hybrid crafting (issue #59).**

## Context

Build step 7 lets players mix ingredients from different layers. The [mod description](../mod-description.md#hybrids) decides that the same ingredients always give the same hybrid and that something can be mixed at most 8 times. It proposes that a hybrid inherits every number, behaviour and pixel from one of its parents, and that it can be mixed again. An item with nine ingredients mixed eight times could have millions of ancestors, so the family tree needs a limit too.

## Decision

- **A hybrid is a [version](../features/dna.md#versions).** A version now starts from vanilla or from a mix, and lists the layers that changed it since. Everything that already asks for a version, such as placed blocks, textures, recipes and copies, handles hybrids without knowing about them.
- **Every ancestor draws a waiting time for every piece of DNA, and the shortest wins.** The time is a hash of the world seed, the ancestor and the piece, divided by the ancestor's share. This makes three things true:
  - An ancestor's share is its chance to pass on a piece.
  - More of an ingredient adds pieces of it and never takes one away, so players can experiment on purpose.
  - A mix of mixes can be stored as one flat list of ancestors. The winner of the list is always the winner of one of the parents.
- **An ancestor that several parents share keeps its largest share.** Adding the shares up would let it win pieces that it lost in every parent.
- **At most 48 entries are kept.** The ancestors with the smallest shares are forgotten first.
- **A hybrid that a deeper layer changed is an ancestor of its own,** because its pieces no longer come from its parents alone.

## Alternatives considered

- **Draw one parent per piece with a new dice roll for every mix.** Simpler, but one extra stick would shuffle the whole sword, and trees of mixes could not be flattened.
- **Store the finished DNA in the item.** No tree and no limit, but thousands of values per item, and [versions exist to avoid that](0006-dna-for-facts-and-versions.md).
- **Refuse to mix when the tree is full.** Players would see a recipe fail for a reason nobody can guess.
- **Average the numbers of the parents.** Hybrids would all drift to the middle, and it can't work for behaviour or pictures.

## Consequences

- Items and block notes made before this keep their text and their DNA.
- An older version of the mod can't read hybrids.
- Shares are rounded to 1/10,000. Very rarely, a piece of a remix comes from an ancestor that lost it in both parents.
- Changing how waiting times are drawn changes every hybrid in existing worlds.
