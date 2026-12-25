# Minecraft compatibility

One Farmersdelight JAR targets Paper and Folia for Minecraft 1.21–26.4.1 with CraftEngine 26.9–26.12.1. Minecraft 26.4.1 requires CraftEngine 26.12 or later. The [dependency guide](../libs/README.md) lists the FluidCore and UltimateAdvancementAPI builds for fluid gameplay and advancements.

| Server version | Java runtime | Gameplay and menus |
| --- | --- | --- |
| 1.21 / 1.21.1 | 21 | Original food component format, legacy inventory-slot packets, Bukkit container/recipe menus |
| 1.21.2 / 1.21.3 | 21 | Separate consumable/remainder components, Bukkit tank and recipe-book menus |
| 1.21.4–1.21.11 | 21 | Sparrow virtual menus and modern item models |
| 26.1 / 26.1.1 / 26.1.2 / 26.2 / 26.3 | 25 | Modern menus/models; version-specific native advancement adapters |
| 26.4.1 | 25 | CraftEngine 26.12+, data pack format 129. Live server verification pending. |

Live checks for [1.2.11](releases/1.2.11.en-US.md) covered Paper 26.2 and 26.3. The [historical test matrix](../verification/README.md) includes the earlier Paper and Folia builds and their exact versions.

## CraftEngine 26.9–26.12.1

CI compiles against Paper 1.21 and CraftEngine 26.9 with JDK 25 and targets Java 21. It runs the same tests with CraftEngine 26.9, 26.9.1, 26.10, 26.11, 26.12 and 26.12.1. The tests exercise hopper extraction and dry and waterlogged rope mappings against each host API.

## Earlier CraftEngine 26.9–26.11 verification

The same FD JAR passed on Paper 1.21.11 build 132 (`c5eb079`, Java 21) with CraftEngine 26.9, 26.9.1, and 26.11. All three runs used the standalone content pack and FluidCore from `libs/`. Startup and `ce reload config` each loaded 28 cooking pot, 112 cutting board, and 24 fluid recipes. The server checks built and identified five custom items, including the fluid jug and tank. They placed, identified, and removed a cooking pot and a fluid tank.

`ce reload pack` generated a ZIP containing the verified tomato model and texture in all three runs. CraftEngine reported duplicate paths from the original pack directories and FD's managed resource layer during this operation.

The Java suite passed against the CraftEngine 26.9, 26.9.1, 26.10, and 26.11 Maven APIs and the 26.9.2, 26.10-SNAPSHOT, and 26.11 server JARs. The built FD JAR also passed static linkage checks against all six API or server variants.

## Presentation differences on old clients

- Before 1.21.4, tanks retain their capacity, fluid, quantity and stored glass color, but clients lack the modern multi-color model format. Explicit legacy models retain the tank shell and all sixteen fill levels, with a fixed blue liquid texture and the original glass color. Dynamic fluid/glass tinting and generated skillet ingredient overlays are unavailable on those clients.
- Before 1.21.2, invisible GUI fillers use a generated empty CraftEngine model with integer CustomModelData instead of `item_model: air`. Tooltips stay disabled through item metadata; no transparent-tooltip resource layer is added.
- Before 1.21.5, the client cannot hide only the durability line through `tooltip_display`. The normal item name and lore remain visible.
- Bundled wild cabbages, onions and tomatoes share the `higher_tripwire` visual pool so they fit alongside CraftEngine's default assets. Custom block IDs, models, loot and generation remain the same. The carrier can affect the client's selection outline; client interaction still requires visual review.

## Materials provided by Minecraft

Recipes using newer vanilla materials require the material to exist and its feature to be enabled in the world. The pale-oak cabinet's `minecraft:pale_oak_trapdoor` ingredient is normally available from Minecraft 1.21.4. Some earlier builds include it behind the Winter Drop experiment; a registry entry alone does not make it available in ordinary gameplay. Servers lacking that material report the unavailable ingredient and retain the original definition. No substitute ingredient is silently inserted.
