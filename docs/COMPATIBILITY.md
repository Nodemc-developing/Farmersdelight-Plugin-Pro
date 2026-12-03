# Minecraft compatibility

This version targets **Minecraft 1.21 through 26.3 on Paper and Folia**. The same FD JAR supports **CraftEngine 26.9.x, 26.10.x and 26.11.x** when the host provides the required APIs. Install the compatible FluidCore build supplied in `libs/` for fluids and UltimateAdvancementAPI **2.8.1-pro.3** for advancements. Upgrading FD alone does not replace those plugins. UltimateAdvancementAPI is independent of CraftEngine.

| Server version | Java runtime | Gameplay and menus |
| --- | --- | --- |
| 1.21 / 1.21.1 | 21 | Original food component format, legacy inventory-slot packets, Bukkit container/recipe menus |
| 1.21.2 / 1.21.3 | 21 | Separate consumable/remainder components, Bukkit tank and recipe-book menus |
| 1.21.4–1.21.11 | 21 | Sparrow virtual menus and modern item models |
| 26.1 / 26.1.1 / 26.1.2 / 26.2 / 26.3 | 25 | Modern menus/models; version-specific native advancement adapters |

Folia support applies to available official server builds. Folia 26.3 was not tested in this revision. Paper 1.21.2 and 26.1, and Folia 26.3, were unavailable from the official download service during the historical verification below; that records availability at the time, rather than their current download status. Those exact builds must not be described as tested.

## CraftEngine 26.9–26.11 verification

The same FD JAR passed on Paper 1.21.11 build 132 (`c5eb079`, Java 21) with CraftEngine 26.9, 26.9.1, and 26.11. All three runs used the standalone content pack and FluidCore from `libs/`. Startup and `ce reload config` each loaded 28 cooking pot, 112 cutting board, and 24 fluid recipes. The server checks built and identified five custom items, including the fluid jug and tank. They placed, identified, and removed a cooking pot and a fluid tank.

`ce reload pack` generated a ZIP containing the verified tomato model and texture in all three runs. CraftEngine reported duplicate paths from the original pack directories and FD's managed resource layer during this operation.

The Java suite passed against the CraftEngine 26.9, 26.9.1, 26.10, and 26.11 Maven APIs and the 26.9.2, 26.10-SNAPSHOT, and 26.11 server JARs. The built FD JAR also passed static linkage checks against all six API or server variants.

## English localization verification — 1.2.9, 2026-10-14

The English localization patch passed 1,001 Java tests, seven language-checker cases and 31 content-checker cases. Paper 26.3 build 140 / `977da0d` passed 49 native checks with CE 26.9.2 and another 49 with the CE 26.10 snapshot, using the same plugin and content-pack artifacts.

Those runs exercised actual FD/CE English and Chinese lookups, English regional fallback, bound reload-message arguments, category labels and tank unit conversions. This verifies loaded translations and headless behavior, not a physical client's rendering. The original plugins, pack/config inputs and FluidCore language file were restored. See the [English verification record](../verification/english-localization-2026-10-14/README.md).

For English server messages and menus, set FD `config.yml` to `language: en_us`; for carried-fluid names, set FluidCore `lang.yml` to `default-language: en`. Client item and advancement translations require the updated resource pack. Some admin messages and menus use the server language, so a client language change alone does not select every server-defined label.

## Presentation differences on old clients

- Before 1.21.4, tanks retain their capacity, fluid, quantity and stored glass color, but clients lack the modern multi-color model format. Explicit legacy models retain the tank shell and all sixteen fill levels, with a fixed blue liquid texture and the original glass color. Dynamic fluid/glass tinting and generated skillet ingredient overlays are unavailable on those clients.
- Before 1.21.2, invisible GUI fillers use a generated empty CraftEngine model with integer CustomModelData instead of `item_model: air`. Tooltips stay disabled through item metadata; no transparent-tooltip resource layer is added.
- Before 1.21.5, the client cannot hide only the durability line through `tooltip_display`. The normal item name and lore remain visible.
- Bundled wild cabbages, onions and tomatoes share the `higher_tripwire` visual pool so they fit alongside CraftEngine's default assets. Custom block IDs, models, loot and generation remain the same. The carrier can affect the client's selection outline; client interaction still requires visual review.

These are client format differences. Bucket/bottle transactions, recipe execution, storage, cooking, automation and owner-thread scheduling use the same business rules. Unknown or contradictory food conversion settings are reported; source pack files remain unchanged.

## Materials provided by Minecraft

Recipes using newer vanilla materials require the material to exist and its feature to be enabled in the world. The pale-oak cabinet's `minecraft:pale_oak_trapdoor` ingredient is normally available from Minecraft 1.21.4. Some earlier builds include it behind the Winter Drop experiment; a registry entry alone does not make it available in ordinary gameplay. Servers lacking that material report the unavailable ingredient and retain the original definition. No substitute ingredient is silently inserted.

## Implementation boundaries

FD gameplay compiles against **Paper 1.21** and **CraftEngine 26.9** and emits Java 21 bytecode. FluidCore also compiles against the earliest Paper API and emits Java 21 bytecode. CraftEngine supplies the version-specific component codecs and block entities.

FD selects its ticker during initialization. Builds with CraftEngine's native sleeping ticker can suspend host callbacks for idle workstations. On older builds, the ticker receives the callback and skips work while asleep. FluidCore uses indexed chunk-load notifications when the host lacks native subscriptions.

Startup checks the host's version metadata and required APIs, including for snapshots and rebuilds within the supported series. Content loading reports incompatible parser and resource structures. Artifact digests in the historical verification records identify the exact files used in those runs.

Native villager food access links once against either package name. Item metadata and enchantment differences use cached method handles. Inventory packets select the version's real native format. No new per-tick reflection, inventory-wide refresh or benchmark instrumentation is included in the plugin.

Builtin Bukkit potion-effect and sound types are initialized serially during plugin enable before CraftEngine's delayed parallel configuration load. This avoids the API/Craft implementation class-initialization cycles observed during a cold Paper 1.21.3 startup; document parsing remains asynchronous.

Early food components keep nutrition, effects and the complete `using_converts_to` item when preparing full-hunger eating or temporary skewer use. Cancellation restores only owned fields; changes made by other plugins remain intact.

Exact runs and their limitations are recorded with the local verification results. This compatibility revision does not make a new performance comparison claim.

## Current native verification — 1.2.8, 2026-10-11

The frozen 1.2.8 JAR and matching manually installed content pack passed **181 native checks across four configurations**. The Java suite passed **1000 tests**, with no failures, errors or skipped tests. Static-checker regression tests also passed **4 language failure cases** and **31 content failure cases**.

| Server | Exact core build | Java | CraftEngine | Passed checks |
| --- | --- | --- | --- | --- |
| Paper 26.3 | 140 / `977da0d` | 25 | 26.9.2 | 45 / 45 |
| Paper 26.3 | 140 / `977da0d` | 25 | 26.10 snapshot | 46 / 46 |
| Paper 1.21.8 | 60 / `29c8822` | 21 | 26.9.2 | 45 / 45 |
| Folia 26.2 | 7 / `14b7fee` | 25 | 26.9.2 | 45 / 45 |

These runs checked manual content installation, restored items, mushroom visual pools and generation, basket storage/redstone/reload preservation, native water states, pie comparator signals, crop growth events, rope connections and wet-rope visual allocation, and skillet heat-source support. The 26.10 snapshot run also replayed a historical cache with its kelp visual pool full: all 32 wet-rope variants registered using one shared visual state. The [results](../verification/mod-alignment-2026-10-11/results.json) retain the individual checks, exact reports, static content results and hosted Chinese resource-pack validation. See the [review notes](../verification/mod-alignment-2026-10-11/README.zh-CN.md) for the remaining interactive checks.

This revision did not repeat the full historical version matrix or performance benchmarks. Native crop tests used real blocks and cancellable events with controlled input guards, rather than a player clicking bone meal. Real-client rope climbing and outlines, basket/fence appearance, protection-plugin combinations, physical hopper transfers and player break/drop interactions remain outside these runs. The shrub dispenser bone-meal entry is not implemented in this revision. Earlier failed diagnostic reports are retained, and each final run restored its original plugin configuration.

## Historical native-format verification — 1.2.2, 2026-10-05

FD 1.2.2 uses the native `farmersdelight_recipes` root and configuration version 4. Its 836-test full suite passed against the supplied stable CE API and the default Maven compile API. After the final FluidCore dependency refresh, all 65 FD fluid tests passed. The refreshed FluidCore platform suite passed 221 tests; its unchanged core retains the recorded 73-test result.

| Server | Exact build | CE | Result |
| --- | --- | --- | --- |
| Paper 26.3 | 140 / `977da0d` | 26.9.2 | 19 native + 2 loading checks passed |
| Folia 26.2 | 7 / `14b7fee` | 26.10 snapshot (`26.10-20260929.192451-4`) | 19 native + 2 loading checks passed |

Both runs used the same FD JAR, SHA-256 `b9c892f3df897965a408399f20b772737ca7b5884d4c9af98b4389265d6155b1`, and FluidCore SHA-256 `ae4c584cf18c1c11d716fed395bb8cdcdf05a204d1fcb68b784128220933f04a`. The UAA JAR remained unchanged. Actual native loading confirmed configuration version 4, the independent recipe root, exactly 28/107/24 workstation recipes and absence of the removed compatibility registrations. Source data for all 159 bundled recipes was compared without changing item IDs or gameplay rules.

The [verification manifest](../verification/native-format-1.2.2/manifest.json) retains results, fixed artifact hashes and exclusions. Original files, cache, plugins and registry entries were restored; the [restoration proof](../verification/native-format-1.2.2/restore-proof.json) records those checks. This round did not repeat the full-version matrix or performance benchmarks. Real-client rendering, manual menus and the other excluded interactive scenarios remain untested.

## Historical native verification — 1.2.1, 2026-10-05

The same FD and dependency JARs passed **14 combinations**, using both listed CraftEngine builds on every server below. Each combination ran 19 native correctness checks and two checks of actual CraftEngine loading diagnostics: **266 native checks and 28 loading checks passed**. The final FD unit suite passed **846 tests**.

Exact JAR checksums, core builds and byte-for-byte native reports are included in the [verification manifest](../verification/compatibility-1.2.1/manifest.json), with [scope and exclusions](../verification/compatibility-1.2.1/README.md).

| Server | Exact core build | Java | CE 26.9.2 | CE 26.10 snapshot |
| --- | --- | --- | --- | --- |
| Paper 1.21 | 130 / `b1b5d4c` | 21 | Passed | Passed |
| Paper 1.21.3 | 83 / `d6c81da` | 21 | Passed | Passed |
| Paper 1.21.4 | 232 / `12d8fe0` | 21 | Passed | Passed |
| Paper 1.21.11 | 132 / `c5eb079` | 21 | Passed | Passed |
| Paper 26.3 | 140 / `977da0d` | 25 | Passed | Passed |
| Folia 1.21.4 | 6 / `b785bcc` | 21 | Passed | Passed |
| Folia 26.2 | 7 / `14b7fee` | 25 | Passed | Passed |

Checks covered plugin enablement, region ownership, loaded recipes and common items, native wild-generation definitions, version-limited pale-oak recipes, the sleeping ticker bridge, food conversion items, invisible menu fillers, slots 0/8/40 and display-packet codec round trips, temporary skewer metadata restoration, native villager food access and tank model-data preservation. Detached bucket/bottle simulation and execution conserved items and fluid; native item-byte serialization preserved water bottles and tank contents, capacity, identity and stored glass color. Incomplete buckets and full destinations rejected transfers without consumption.

Cold-start verification also found and corrected Bukkit sound class/interface differences, empty potion-effect lists in Paper 1.21 and boolean tooltip settings interpreted as component names. Compatibility handling preserves source configurations and real potion effects.

This was headless verification. Real client appearance, packet delivery to a connected player, manual inventory clicks, a full placed-tank save/restart and cross-region player transactions were not tested by this suite. Pale-oak ingredients were unavailable on 1.21 and remained experimental and disabled in the 1.21.3 test world. Other exact patch versions are covered by the compatibility implementation, not by these 14 runs.

| Verified artifact | SHA-256 |
| --- | --- |
| FD 1.2.1 | `e2dfdd1222951b6cbeb6e39e0db10e383079feb604130f17018a6e479e12a932` |
| FluidCore 0.1.0-SNAPSHOT | `cb5ae27460a4857202b840e31133ccb95c52e7684904a6af8942dfca15a16f91` |
| UltimateAdvancementAPI 2.8.1-pro.3 | `23c42974685fbdbed4b6be6e29903df4be11bed89b1e46cb0136603bdec8a589` |
