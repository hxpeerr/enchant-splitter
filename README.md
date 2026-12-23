# Enchant Splitter

A Fabric mod that splits a multi-enchantment book into separate single-enchantment books, using the anvil you
already have. No new block, no new item, no new GUI.

## Features

- **Works in a vanilla anvil.** Put a multi-enchantment book in the first slot and a plain Book in the second.
- **Split, don't destroy.** The source book keeps every enchantment except the one you took.
- **Curses included.** Curses can be split off too, which is the usual way to salvage a book you would
  otherwise throw away.
- **Costs one plain Book per split.** No lapis and no XP levels.
- **Nothing new to craft.** The mod adds no blocks or items, so it drops into an existing world cleanly.

## Usage

Open any anvil and place:

| Slot | Item |
|------|------|
| First (left) | An enchanted book with **2 or more** enchantments |
| Second (right) | A plain **Book** |
| Result | A book carrying only the chosen enchantment |

Take the result and the enchantment is removed from the source book while one plain Book is used up. Repeat
until the source book holds a single enchantment — that last one cannot be split further, and the result slot
stays empty.

Type an enchantment's name into the anvil's rename field to pick which one splits off; leave it blank for the
first in registry-id order. See [Choosing the enchantment](#choosing-the-enchantment).

Shift-clicking the result sends the new book straight to your inventory.

### Choosing the enchantment

The anvil's rename field is the selector:

| Rename field | Result |
|---|---|
| blank | the first enchantment in registry-id order |
| `mending` | Mending |
| `minecraft:mending` | Mending |
| `Mending` | Mending |

Matching is case-insensitive and accepts the full id, the id path, or the display name. If the field names an
enchantment the book does not carry, the result slot stays empty — clear the field to fall back to the first
enchantment.

Because the field is the selector, splitting a book takes over the anvil's rename for that book: the split book
keeps its own name rather than the typed one. Rename books with a single enchantment, or books not being split,
as usual.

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

The mod is required on both client and server: the anvil result is computed server-side, and the mod hooks the
anvil menu on both sides so the preview matches what you receive.

## How it works

The mod ships two Mixins: `AnvilMenuMixin` hooks `AnvilMenu`, and `ItemCombinerMenuAccessor` exposes the menu's
`ContainerLevelAccess` so the hook can play the anvil sound and wear the anvil. When the first slot holds an
enchanted book with two or more enchantments and the second holds a plain Book, it takes over `createResult` to
preview the split book, allows the result to be taken at no XP cost, and on take strips the enchantment and
consumes one Book. Every other anvil use — combining, repairing, renaming — is left untouched.

## Development

Needs **JDK 25**.

Build one version — the Fabric API build must match the Minecraft version:

    ./gradlew -Pminecraft_version=26.2 -Pfabric_api_version=0.161.0+26.2 \
              -Pmod_version=1.0.2+mc26.2 -Pmc_dependency=26.2 build

`runClientGameTest` (same `-P` flags) opens a real client, builds a world, places an anvil, opens it and
asserts the split logic; screenshots land in `build/run/clientGameTest/screenshots`.

The mod icon is generated — do not hand-edit it:

    python3 tools/generate.py

It needs Pillow and is deterministic: regenerating from a clean checkout reproduces the committed PNG pixel
for pixel.

## License

MIT — see [LICENSE](LICENSE).
