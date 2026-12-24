# 0023 — Lamps colour the eye and switch the world

**Status: accepted for the lamps slice (issue #61).**

## Context

Lamps should mutate in more than brightness: colour, flicker and when they shine. Minecraft stores light as one number per block, without colour. Changing it means running the light engine and redrawing the terrain around the lamp.

## Decision

- **Colour and flicker only change the view.** The client mixes the lamps that light the player's place into Minecraft's lightmap. That costs almost nothing, works on both loaders and can be switched off by each player.
- **Shining times change the real light.** Monsters and plants notice, and it is the same for everybody. Lamps switch at most every few seconds, because each switch costs work.
- **Server and clients decide on their own** from the same rules, like everywhere else in the DNA. Players, time of day and game time are known to both.
- **Only vanilla lamps have habits.** A layer may make stone glow. If whole mountains could switch, the light engine would stop the game.
- **Habits are a species of their own,** like [sounds](0021-sounds-are-pieces-from-vanilla.md), so existing layers keep their other numbers.
- **Flicker is safe by design and can be turned off.** The mod has no settings screen, so the switch sits next to Minecraft's accessibility options.

## Alternatives considered

- **Coloured light in the terrain.** Every corner of every block would need the colour of the light that reaches it. Minecraft has no place for it, both loaders draw terrain differently, and mods such as Sodium replace that code. It would look better in rooms with lamps of several colours.
- **Flicker through the light engine.** The world would really get darker, but the terrain around every lamp would be drawn again several times a second.
- **The server tells clients which lamps are out.** It would be exact, but needs packets for every switch of every lamp.
- **Our own settings file.** One switch doesn't need it, and players look for it in the accessibility settings.

## Consequences

- A lamp in the distance takes on the colour of the lamps next to you.
- Client and server can disagree for up to half a second.
- Deep hallways have dark stretches at certain times, where monsters can spawn.
