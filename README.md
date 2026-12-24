# Enchant Splitter

[![Release](https://img.shields.io/github/v/release/hxpeerr/enchant-splitter?label=release&cacheSeconds=3600)](https://github.com/hxpeerr/enchant-splitter/releases/latest) [![Minecraft versions](https://img.shields.io/badge/Minecraft-26.1%20--%2026.3-2f62e8)](#supported-versions)

Splits a book with multiple enchantments into separate books with one enchantment each using an anvil; does not require xp, and works on curses too.

![Minecraft anvil interface showing a multi-enchantment book in the first slot, a plain Book in the second slot, and a single-enchantment book in the result slot](https://raw.githubusercontent.com/hxpeerr/enchant-splitter/main/docs/anvil.png)

### Usage

Put an enchanted book with two or more enchantments in the anvil's first slot and a plain Book in the second. The result slot shows a book with one enchantment. Taking it removes that enchantment from the first book and uses one plain Book.

Type an enchantment's name in the anvil's name field to pick which one splits off. Capital letters do not matter, and both short and full names work (for example, `mending`, `Mending`, or `minecraft:mending`). Leave the field empty for the first enchantment in the game's own order.

- **Unmatched names:** If the book does not have the enchantment you typed, the result slot stays empty until you clear or change the field.
- **No renaming during a split:** The name field only picks the enchantment. Rename single-enchantment books as usual in a separate pass.
- **Vanilla behavior preserved:** Combining, repairing, and renaming are unchanged, and shift-clicking stops once the plain Books run out.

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
