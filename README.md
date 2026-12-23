# Enchant Splitter

A Fabric mod for splitting a multi-enchantment book into separate single-enchantment books, using the anvil you already have.

One lucky fishing catch or librarian trade can carry three or four enchantments, and only one of them is the one you want. This mod pulls them apart: put the book in an anvil with a plain Book, name the enchantment you want in the rename field, and take the result. The source book keeps everything else.

![An anvil with a three-enchantment book in the first slot, two plain books in the second, and a single-enchantment book previewed in the result slot.](docs/anvil.png)

- Adds no blocks, no items and no screens. It hooks the vanilla anvil, so it drops into an existing world cleanly.
- Splits without destroying: the source book keeps every enchantment except the one you took.
- Costs one plain Book per split, with no lapis and no XP levels.
- Curses can be split off too, which is the usual way to salvage a book you would otherwise throw away.

## Download

Get the jar for your Minecraft version from the [latest release](https://github.com/hxpeerr/enchant-splitter/releases/latest):

- **26.1:** `enchant-splitter-1.1.0+mc26.1.jar`
- **26.1.1:** `enchant-splitter-1.1.0+mc26.1.1.jar`
- **26.1.2:** `enchant-splitter-1.1.0+mc26.1.2.jar`
- **26.2:** `enchant-splitter-1.1.0+mc26.2.jar`
- **26.3:** `enchant-splitter-1.1.0+mc26.3.jar`

Each jar was compiled against its own Minecraft version. Pick the one that matches your game, not the newest one.

## Quick start

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for your Minecraft version.
2. Drop [Fabric API](https://modrinth.com/mod/fabric-api) for that same Minecraft version into `mods/`.
3. Drop the jar matching your Minecraft version into `mods/`.
4. Open any anvil. Put the enchanted book in the first slot and a plain Book in the second.
5. Type the enchantment you want into the rename field, then take the result.

The mod is required on both client and server. The result is computed server-side, and the mod hooks the anvil menu on both sides so the preview matches what you receive.

## Choosing the enchantment

The anvil's rename field is the selector. Leave it blank and the first enchantment in registry-id order splits off; type a name and that one splits off instead.

| Rename field | What splits off |
|:--|:--|
| blank | the first enchantment in registry-id order |
| `mending` | Mending |
| `minecraft:mending` | Mending |
| `Mending` | Mending |

Matching is case-insensitive and accepts the full id, the id path, or the display name. If the field names an enchantment the book does not carry, the result slot stays empty rather than falling back to something else — clear the field to get the first one again.

Because the field is the selector, splitting takes over the anvil's rename for that book: the split book keeps its own name rather than the typed one. Rename books with a single enchantment, or books you are not splitting, as usual.

## How splitting works

- **The source book keeps the rest.** Taking the result removes only the chosen enchantment, so a four-enchantment book becomes a one-enchantment book plus a three-enchantment book.
- **One plain Book per split.** The second slot holds plain Books; each split uses one up.
- **No XP cost.** The anvil's level cost stays at zero for a split.
- **The last enchantment can't be split.** A book with a single enchantment has nothing to pull off, so the result slot stays empty.
- **Shift-click works.** Shift-clicking the result sends the split book straight to your inventory, and stops once the plain Books run out.
- **Everything else is untouched.** Combining, repairing and renaming work exactly as they do in vanilla.

## Supported versions

Works with Minecraft **26.1 to 26.3**. Requires **Fabric Loader 0.20.1+** and **Fabric API**.

| Minecraft | Jar | Fabric API |
|:--|:--|:--|
| 26.1 | `enchant-splitter-1.1.0+mc26.1.jar` | 0.145.1+26.1 |
| 26.1.1 | `enchant-splitter-1.1.0+mc26.1.1.jar` | 0.145.4+26.1.1 |
| 26.1.2 | `enchant-splitter-1.1.0+mc26.1.2.jar` | 0.155.3+26.1.2 |
| 26.2 | `enchant-splitter-1.1.0+mc26.2.jar` | 0.161.0+26.2 |
| 26.3 | `enchant-splitter-1.1.0+mc26.3.jar` | 0.167.0+26.3 |

26.4 is not supported yet: the 26.4 pre-releases rename some rendering and registry APIs, so the mod does not compile against them.

## Upgrading from 1.0.x

1.0.x added an **Enchantment Splitter** block with its own GUI. That block is gone in 1.1.0 and splitting now happens in a vanilla anvil.

- Remove the old jar before adding the new one.
- Blocks already placed in a world are left behind as unknown blocks. Break them before upgrading, or they will disappear with their contents.
- The recipe, loot table and block textures are no longer shipped, so nothing new appears in the creative menu or JEI.

## Troubleshooting

- **The result slot is empty.** The book has fewer than two enchantments, the second slot has no plain Book, or the rename field names an enchantment the book does not carry. Clear the field to fall back to the first one.
- **The wrong enchantment split off.** The field was blank, so the first in registry-id order was taken. Type the name you want.
- **Shift-click only gave me one book.** That is intended: it stops when the plain Books run out, so the source book is never consumed by accident.
- **The split book has the wrong name.** The rename field is the selector, so it is not applied as a name. Rename the split book in a second anvil pass.
- **Nothing happens at all.** Check that the jar matches your Minecraft version and that Fabric API is installed for the same version.

Still stuck? [Open an issue](https://github.com/hxpeerr/enchant-splitter/issues/new) and include your Minecraft version, your Fabric API version, and the mod list from the crash report or log.

## Development

Needs **JDK 25**.

Build one version — the Fabric API build must match the Minecraft version:

```sh
./gradlew -Pminecraft_version=26.2 -Pfabric_api_version=0.161.0+26.2 \
          -Pmod_version=1.1.0+mc26.2 -Pmc_dependency=26.2 build
```

`runClientGameTest` (same `-P` flags) opens a real client, builds a world, places an anvil, opens it and asserts the split logic; screenshots land in `build/run/clientGameTest/screenshots`.

The mod icon is generated — do not hand-edit it:

```sh
python3 tools/generate.py
```

It needs Pillow and is deterministic: regenerating from a clean checkout reproduces the committed PNG pixel for pixel.

## License

MIT — see [LICENSE](LICENSE).

## Disclaimer

Enchant Splitter is an independent project and is not affiliated with, approved by, or endorsed by Mojang, Microsoft, or the Fabric project. "Minecraft" is a trademark of Mojang Synergies AB.
