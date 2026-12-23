# Enchant Splitter

[![Release](https://img.shields.io/github/v/release/hxpeerr/enchant-splitter?label=release&cacheSeconds=3600)](https://github.com/hxpeerr/enchant-splitter/releases/latest) [![Minecraft versions](https://img.shields.io/badge/Minecraft-26.1%20--%2026.3-2f62e8)](#supported-versions)

A Fabric mod that splits a book with multiple enchantments into separate single-enchantment books using the normal anvil.

One lucky fishing catch or librarian trade can carry three or four enchantments when you only want one. Put the book in an anvil with a plain book, type the enchantment you want in the name field, and take the result—the original book keeps everything else.

![An anvil with a three-enchantment book in the first slot, two plain books in the second, and a single-enchantment book shown in the result slot.](docs/anvil.png)

## Features

- **Vanilla-friendly:** Adds no blocks, items, or new screens. It uses the normal anvil and works safely in existing worlds.
- **Non-destructive:** The original book keeps every enchantment except the one you pull off.
- **No XP or lapis:** Each split costs only one plain book.
- **Supports curses:** Split curses off a book to salvage enchantments you would otherwise throw away.

## Choosing an Enchantment

Use the anvil's name field to pick which enchantment splits off. Leave it blank to take the first enchantment in the game's default order.

| Name field | What splits off |
|:--|:--|
| *(empty)* | First enchantment in default order |
| `mending` | Mending |
| `Mending` | Mending |
| `minecraft:mending` | Mending |

Capitalization does not matter, and both short names and full IDs work. If you type an enchantment the book does not have, the result slot stays empty instead of falling back to another one—clear the field to reset it.

Because the name field acts as a picker during a split, the output book keeps its default name. You can still rename single-enchantment books or books you are not splitting as usual.

## How Splitting Works

- **The original book keeps the rest:** Removing one enchantment from a four-enchantment book leaves you with a one-enchantment book and a three-enchantment book.
- **One plain book per split:** Place plain books in the second slot; each split consumes one.
- **Zero XP cost:** Splitting does not cost levels.
- **Single-enchantment books cannot be split:** A book with only one enchantment leaves the result slot empty.
- **Shift-click supported:** Shift-clicking sends split books to your inventory and stops automatically when the plain books run out.
- **Vanilla behavior unchanged:** Combining, repairing, and renaming work exactly as they do without the mod.

## Supported Versions

Requires **Minecraft 26.1 – 26.3**, **Fabric Loader 0.20.1+**, and **Fabric API**.

| Minecraft | Mod Jar | Fabric API |
|:--|:--|:--|
| 26.1 | `enchant-splitter-1.1.1+mc26.1.jar` | `0.145.1+26.1` |
| 26.1.1 | `enchant-splitter-1.1.1+mc26.1.1.jar` | `0.145.4+26.1.1` |
| 26.1.2 | `enchant-splitter-1.1.1+mc26.1.2.jar` | `0.155.3+26.1.2` |
| 26.2 | `enchant-splitter-1.1.1+mc26.2.jar` | `0.161.0+26.2` |
| 26.3 | `enchant-splitter-1.1.1+mc26.3.jar` | `0.167.0+26.3` |

*Note: Minecraft 26.4 is not supported yet. Test versions of 26.4 changed internal code this mod relies on, so it does not currently build for them.*

## Troubleshooting

- **The result slot is empty:** Make sure the first book has at least two enchantments, there is a plain book in the second slot, and the name field is either empty or matches an enchantment on the book.
- **The wrong enchantment split off:** Leaving the name field blank selects the first enchantment in default order. Type the specific enchantment name you want instead.
- **Shift-click only gave me one book:** Shift-clicking stops once the plain books in the second slot run out so your original book is never consumed by accident.
- **The new book didn't get renamed:** The name field only selects the enchantment during a split. Rename the output book in a separate anvil pass.
- **Nothing happens at all:** Verify that your mod jar matches your exact Minecraft version and that the matching version of Fabric API is installed.

Still stuck? [Open an issue](https://github.com/hxpeerr/enchant-splitter/issues/new) and include your Minecraft version, Fabric API version, and the mod list from your log or crash report.

## Disclaimer

Enchant Splitter is an independent project and is not affiliated with, approved by, or endorsed by Mojang, Microsoft, or the Fabric project. "Minecraft" is a trademark of Mojang Synergies AB.
