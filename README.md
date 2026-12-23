# Enchant Splitter

[![Release](https://img.shields.io/github/v/release/hxpeerr/enchant-splitter?label=release&cacheSeconds=3600)](https://github.com/hxpeerr/enchant-splitter/releases/latest) [![Minecraft versions](https://img.shields.io/badge/Minecraft-26.1%20--%2026.3-2f62e8)](#supported-versions) [![Blocks added](https://img.shields.io/badge/blocks%20added-0-2f62e8)](#how-splitting-works)

A Fabric mod that splits a book with several enchantments into separate books with one enchantment each, using the anvil you already have.

One lucky fishing catch or librarian trade can carry three or four enchantments, and you only want one of them. This mod pulls them apart. Put the book in an anvil with a plain Book, type the enchantment you want in the name field, and take the result. The first book keeps everything else.

![An anvil with a three-enchantment book in the first slot, two plain books in the second, and a single-enchantment book shown in the result slot.](docs/anvil.png)

- Adds no blocks, no items and no new screens. It changes the normal anvil, so it works in a world you already have.
- Splits without destroying: the first book keeps every enchantment except the one you took.
- Uses one plain Book per split. No lapis and no levels.
- Curses can be split off too, which is the usual way to save a book you would otherwise throw away.

## Download

Get the jar for your Minecraft version from the [latest release](https://github.com/hxpeerr/enchant-splitter/releases/latest):

- **26.1:** `enchant-splitter-1.1.0+mc26.1.jar`
- **26.1.1:** `enchant-splitter-1.1.0+mc26.1.1.jar`
- **26.1.2:** `enchant-splitter-1.1.0+mc26.1.2.jar`
- **26.2:** `enchant-splitter-1.1.0+mc26.2.jar`
- **26.3:** `enchant-splitter-1.1.0+mc26.3.jar`

Each jar is built for one Minecraft version. Pick the one that matches your game, not the newest one.

## Quick start

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for that same Minecraft version in `mods/`.
3. Put the jar that matches your Minecraft version in `mods/`.
4. Open any anvil. Put the enchanted book in the first slot and a plain Book in the second.
5. Type the enchantment you want in the name field, then take the result.

Install the mod on both the client and the server. The anvil works out the result on the server, and the mod changes the anvil on both sides so the result slot shows what you will really get.

## Choosing the enchantment

The anvil's name field picks the enchantment. Leave it empty and you get the first one in the game's own order. Type a name and you get that one instead.

| Name field | What splits off |
|:--|:--|
| empty | the first enchantment in the game's own order |
| `mending` | Mending |
| `minecraft:mending` | Mending |
| `Mending` | Mending |

Capital letters do not matter, and you can use the short name or the full name. If the field names an enchantment the book does not have, the result slot stays empty instead of picking something else. Clear the field to get the first one again.

The name field is the picker, so a split book keeps its own name and does not take the name you typed. Rename books with a single enchantment, or books you are not splitting, as usual.

## How splitting works

- **The first book keeps the rest.** Taking the result removes only the enchantment you picked, so a book with four enchantments becomes a book with one and a book with three.
- **One plain Book per split.** The second slot holds plain Books, and each split uses one.
- **No levels.** A split costs no XP.
- **The last enchantment cannot be split.** A book with one enchantment has nothing to pull off, so the result slot stays empty.
- **Shift-click works.** Shift-clicking the result sends the new book to your inventory, and it stops once the plain Books run out.
- **Everything else is unchanged.** Combining, repairing and renaming work exactly as they do without the mod.

## Supported versions

Works with Minecraft **26.1 to 26.3**. Needs **Fabric Loader 0.20.1+** and **Fabric API**.

| Minecraft | Jar | Fabric API |
|:--|:--|:--|
| 26.1 | `enchant-splitter-1.1.0+mc26.1.jar` | 0.145.1+26.1 |
| 26.1.1 | `enchant-splitter-1.1.0+mc26.1.1.jar` | 0.145.4+26.1.1 |
| 26.1.2 | `enchant-splitter-1.1.0+mc26.1.2.jar` | 0.155.3+26.1.2 |
| 26.2 | `enchant-splitter-1.1.0+mc26.2.jar` | 0.161.0+26.2 |
| 26.3 | `enchant-splitter-1.1.0+mc26.3.jar` | 0.167.0+26.3 |

26.4 is not supported yet. The 26.4 test versions changed parts of the game's code that this mod uses, so it does not build for them.

## Upgrading from 1.0

1.0 added an **Enchantment Splitter** block with its own screen. That block is gone in 1.1.0, and splitting now happens in a normal anvil.

- Remove the old jar before you add the new one.
- Break any splitter blocks you placed before you upgrade. After the upgrade the game does not know what they are, so they will vanish along with anything inside them.
- The recipe, the drop table and the block pictures are no longer included, so nothing new shows up in the creative menu.

## Troubleshooting

- **The result slot is empty.** The book has fewer than two enchantments, the second slot has no plain Book, or the name field names an enchantment the book does not have. Clear the field to fall back to the first one.
- **The wrong enchantment split off.** The field was empty, so you got the first one in the game's own order. Type the name you want.
- **Shift-click only gave me one book.** That is on purpose. It stops when the plain Books run out, so your first book is never used up by accident.
- **The new book has the wrong name.** The name field is the picker, so it is not used as a name. Rename the new book in a second pass through the anvil.
- **Nothing happens at all.** Check that the jar matches your Minecraft version, and that Fabric API is installed for the same version.

Still stuck? [Open an issue](https://github.com/hxpeerr/enchant-splitter/issues/new) and include your Minecraft version, your Fabric API version, and the mod list from the crash report or log.

## Development

Needs **Java 25**.

Build one version. The Fabric API version has to match the Minecraft version:

```sh
./gradlew -Pminecraft_version=26.2 -Pfabric_api_version=0.161.0+26.2 \
          -Pmod_version=1.1.0+mc26.2 -Pmc_dependency=26.2 build
```

`runClientGameTest` with the same `-P` flags opens a real game, builds a world, places an anvil, opens it and checks that splitting works. Screenshots are saved in `build/run/clientGameTest/screenshots`.

The mod icon is generated. Do not edit it by hand:

```sh
python3 tools/generate.py
```

It needs the Pillow package. Running it again gives exactly the same image, so a clean checkout reproduces the icon that is committed.

## License

MIT. See [LICENSE](LICENSE).

## Disclaimer

Enchant Splitter is an independent project. It is not affiliated with, approved by, or endorsed by Mojang, Microsoft, or the Fabric project. "Minecraft" is a trademark of Mojang Synergies AB.
