# Build & technical notes

[README](../README.md) · [中文](DEVELOPMENT.zh-cn.md)

## Supported environment

- Target range: **Minecraft 1.21–26.4.1 on Paper/Folia**. Exact tested builds and old-client presentation differences are listed in [COMPATIBILITY.md](COMPATIBILITY.md). An implemented version branch does not prove every server build has been tested.
- Server runtime: **Java 21 for 1.21.x; Java 25 for 26.x**. The build toolchain uses JDK 25; Farmersdelight-Plugin-Pro and FluidCore emit Java 21 bytecode. Shared FD gameplay compiles against the Paper 1.21 API.
- Use the same FD JAR with CraftEngine **26.9–26.12.1**. Minecraft 26.4.1 requires CraftEngine 26.12 or later. At startup FD checks the host version and required APIs. Content loading also checks the parser and resource structures it uses.
- Fluid mechanics require the compatible **FluidCore 0.1.0-SNAPSHOT** supplied in `libs/`. Advancements require **UltimateAdvancementAPI 2.8.1-pro.3**, which contains ten native adapter families. Neither dependency is bundled into the plugin or its API JAR. Old dependency builds do not acquire this coverage by upgrading FD alone.

Dependency artifacts, corresponding sources, build instructions and licenses are listed in [libs/README.md](../libs/README.md).

## Build

Use JDK 25. On a fresh checkout, obtain the public API documentation required by the verification tests:

```text
git clone https://github.com/IOVEYOUMC0/FarmersdelightPluginWiKi.git wiki
```

Then build:

```text
./gradlew build
```

The release build compiles against CraftEngine's published **26.9** Maven API. To run the tests against the **26.12.1** API with that compilation baseline, use

```text
./gradlew test -PceTestVersion=26.12.1
```

To compile and test against a local CraftEngine server JAR, use

```text
./gradlew build -PceJar=<supported-CraftEngine-jar> -PceLibraries=<CraftEngine/libs-directory> -PfluidCoreJar=<FluidCore-jar>
```

`-PceJar` also works for releases such as 26.9.2, which has a server JAR but no published Maven API. The optional `ceLibraries` property supplies CraftEngine's remapped runtime libraries.

The build produces the plugin JAR and an API-only JAR for addon compilation. The API package is `com.huidu.farmersdelight.api`; use the API JAR as `compileOnly`. The existing addon build arrangement expects addon checkouts beside this repository.

## Content loading

Recipes load from enabled CraftEngine content packs. Editing saves to the original file, root node and recipe ID while preserving unmanaged fields.

Build the standalone pack with `contentPackZip` and extract it manually into `plugins/CraftEngine/resources/`. Startup and reload never extract or inject JAR content, assets or recipes; only enabled packs are loaded. Historical ownership records retain their file-priority meaning. Duplicate category/full-ID definitions between external packs are reported. Models and textures are selected by resource path; language JSON is merged by key. Generated resources use a managed overlay without rewriting external asset directories.

Standard browsing categories use one root with nine groups: tools, ingredients, crops, processed food, food, feasts, decorations, wild plants and pet food. Loaded items are combined without duplicates; normal and glass tanks have separate entries. Set `craftengine-resources.unified-categories: false` to retain the original category trees. This changes the loading copy rather than source-pack files.

Old fluid-library world/item data is not migrated. Recognized legacy payloads are protected rather than overwritten as empty tanks. See [configuration and recipes](guides/CONFIGURATION-RECIPES.zh-CN.md) and [fluid tanks](guides/FLUID-TANK.zh-CN.md).

## Scheduling & updates

World, player and inventory access stays on the owning server thread. File parsing and database work run asynchronously. Cooking pots and fluid tanks use CraftEngine's native sleeping ticker when the host provides it. On older builds the ticker skips work while asleep, and FluidCore uses a chunk index for wake notifications.

Ordinary advancement updates synchronize changed nodes. Resource-pack reloads resend definitions. Details and adapter limits are in [the dependency guide](../libs/README.md).

The runtime resolves villager food access and item metadata differences once. Inventory packets use the host version’s native format. On early Paper builds, FD initializes Bukkit sound and potion types before CraftEngine parses configuration in parallel. See the [historical test results](../verification/README.md) for the exact builds.

## Metrics

bStats 3.2.1 uses plugin ID **34448**, registered as **FarmersDelightPro**. To opt out globally, set `enabled: false` in `plugins/bStats/config.yml` and restart the server. Metrics use asynchronous transport, support Folia and stop when the plugin is disabled.

## Source & licenses

All plugin features, including the recipe editor, recipe links and handheld skillet, are present in this repository. AGPL-3.0-only permits use, modification and redistribution, including for a fee, subject to its conditions: preserve copyright and license notices, provide complete corresponding source, release modified versions under AGPL-3.0, and offer source to users interacting with a modified version over a network.

Farmer's Delight assets retain vectorwing's MIT license, including the golden apple and golden carrot crate models/textures. Bundled materials retain their source notices; additional assets supplied by external pack owners need their own distribution permission. Dependencies retain their own licenses and distribution policies. See [LICENSE](../LICENSE), [NOTICE](../NOTICE.md), [THIRD_PARTY](../THIRD_PARTY.md) and the notices shipped in the JAR.
