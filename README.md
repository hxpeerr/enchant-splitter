# Enchant Splitter

A Fabric mod that lets you split a multi-enchantment book (fished up, or looted from a mineshaft, deep dark, etc.)
into separate single-enchantment books.

Adds the **Enchantment Splitter** block. Put an enchanted book with 2+ enchantments in the top slot and a plain
Book in the lower slot, click an enchantment in the list, and take the new single-enchantment book from the result
slot. The chosen enchantment is removed from the source book and one plain Book is used up. Repeat until the
source book holds a single enchantment.

**Recipe:** lapis, book, lapis / iron ingot, grindstone, iron ingot.

## Supported versions

One jar per Minecraft version, each compiled against that version and tested in the real client
(`runClientGameTest`). Requires Fabric Loader 0.20.1+ and Fabric API.

| Minecraft | Jar | Status |
|-----------|-----|--------|
| 26.1      | `enchant-splitter-1.0.0+mc26.1.jar`   | tested |
| 26.1.1    | `enchant-splitter-1.0.0+mc26.1.1.jar` | tested |
| 26.1.2    | `enchant-splitter-1.0.0+mc26.1.2.jar` | tested |
| 26.2      | `enchant-splitter-1.0.0+mc26.2.jar`   | tested |
| 26.3      | `enchant-splitter-1.0.0+mc26.3.jar`   | tested |

26.4 is not supported yet: the 26.4 pre-releases rename some rendering/registry APIs, so the mod doesn't compile
against them.

## Development
Needs JDK 25.

Build for one version (the Fabric API build must match the Minecraft version):

    ./gradlew -Pminecraft_version=26.2 -Pfabric_api_version=0.161.0+26.2 \
              -Pmod_version=1.0.0+mc26.2 -Pmc_dependency=26.2 build

`runClientGameTest` (same `-P` flags) opens a real client, builds a world, clicks through the GUI with the mouse and
asserts the split logic; screenshots land in `build/run/clientGameTest/screenshots`.

The PNG art is generated: `python3 tools/generate.py`. Don't hand-edit the PNGs.

| Minecraft | Fabric API used |
|-----------|-----------------|
| 26.1      | 0.145.1+26.1    |
| 26.1.1    | 0.145.4+26.1.1  |
| 26.1.2    | 0.155.3+26.1.2  |
| 26.2      | 0.161.0+26.2    |
| 26.3      | 0.168.0+26.3    |

## License
MIT
