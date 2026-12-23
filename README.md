# Enchant Splitter

A Fabric mod that splits a multi-enchantment book into separate single-enchantment books, so one lucky
fishing catch or villager trade can become several books you actually want.

## Features

- **Split, don't destroy.** Pull one enchantment off a book and keep the rest — the source book stays intact
  minus the enchantment you took.
- **Pick exactly what you want.** Every enchantment on the book is listed in the GUI; click one to preview it.
- **Curses included.** Curses can be split off too, which is the usual way to salvage a book you would
  otherwise throw away.
- **Costs one plain Book per split.** No lapis, no XP levels, no anvil wear.
- **Vanilla-shaped.** A normal block with a normal recipe, a loot table, and a pickaxe mineable tag.

## Usage

Place an **Enchantment Splitter** and right-click it.

| Slot | Item |
|------|------|
| Top left | An enchanted book with **2 or more** enchantments |
| Bottom left | A plain **Book** |
| Right | The result |

Click an enchantment in the list to preview a book carrying only that enchantment, then take the result.
The enchantment is removed from the source book and one plain Book is consumed. Repeat until the source
book holds a single enchantment — that last one cannot be split further, and the list says so.

Shift-clicking the result sends the new book straight to your inventory.

## Crafting

| | | |
|---|---|---|
| Lapis Lazuli | Book | Lapis Lazuli |
| Iron Ingot | Grindstone | Iron Ingot |

## Supported versions

One jar per Minecraft version, each compiled against that version. Requires **Fabric Loader 0.20.1+** and
**Fabric API**.

| Minecraft | Jar | Fabric API |
|-----------|-----|------------|
| 26.1      | `enchant-splitter-1.0.2+mc26.1.jar`   | 0.145.1+26.1   |
| 26.1.1    | `enchant-splitter-1.0.2+mc26.1.1.jar` | 0.145.4+26.1.1 |
| 26.1.2    | `enchant-splitter-1.0.2+mc26.1.2.jar` | 0.155.3+26.1.2 |
| 26.2      | `enchant-splitter-1.0.2+mc26.2.jar`   | 0.161.0+26.2   |
| 26.3      | `enchant-splitter-1.0.2+mc26.3.jar`   | 0.167.0+26.3   |

26.4 is not supported yet: the 26.4 pre-releases rename some rendering and registry APIs, so the mod does
not compile against them.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for your Minecraft version.
2. Drop [Fabric API](https://modrinth.com/mod/fabric-api) for that same Minecraft version into `mods/`.
3. Drop the jar matching your Minecraft version into `mods/`.

The mod is required on both client and server; the block and menu are server-authoritative, and the screen
is client-only.

## Development

Needs **JDK 25**.

Build one version — the Fabric API build must match the Minecraft version:

    ./gradlew -Pminecraft_version=26.2 -Pfabric_api_version=0.161.0+26.2 \
              -Pmod_version=1.0.2+mc26.2 -Pmc_dependency=26.2 build

`runClientGameTest` (same `-P` flags) opens a real client, builds a world, clicks through the GUI with the
mouse and asserts the split logic; screenshots land in `build/run/clientGameTest/screenshots`.

The PNG art is generated — do not hand-edit it:

    python3 tools/generate.py

It needs Pillow and is deterministic: regenerating from a clean checkout reproduces the committed PNGs
pixel for pixel.

## License

MIT — see [LICENSE](LICENSE).
