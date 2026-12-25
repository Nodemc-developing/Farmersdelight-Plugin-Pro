# Farmersdelight-Plugin-Pro

[Download](https://github.com/Nodemc-developing/Farmersdelight-Plugin-Pro/releases/latest) · [Documentation](docs/README.md) · [简体中文](README.zh-cn.md)

![Farmer’s Delight Plugin Pro](.github/assets/farmersdelight-banner.svg)

Farmer's Delight gameplay for Paper and Folia, with custom crops, cooking stations, recipe editing, and villager farming. CraftEngine supplies the items, blocks, and client resource pack. FluidCore adds fluid processing and tanks. All features are free.

## Install

1. Use Paper or Folia for Minecraft 1.21–26.4.1. Run Java 21 for 1.21.x or Java 25 for 26.x.
2. Install CraftEngine 26.9–26.12.1 and the same Farmersdelight JAR in `plugins/`. Minecraft 26.4.1 requires CraftEngine 26.12 or later. Add FluidCore for fluids or UltimateAdvancementAPI for advancements. The server bundle includes both optional dependencies.
3. Extract `farmersdelight/` from the matching content pack into `plugins/CraftEngine/resources/`. Add `farmersdelight_fluids/` if you installed FluidCore. Merge any existing pack edits before replacing files.
4. Start the server and generate the CraftEngine resource pack for players.

Use `/fd recipe` to browse recipes and `/fd recipe edit` to edit them with admin permissions. See the [compatibility guide](docs/COMPATIBILITY.md) for tested builds and upgrade limits.

## Credits and license

HuiDu_OwO (IOVEYOUMC0) created the [original plugin](https://github.com/IOVEYOUMC0/Farmersdelight-Plugin). ydxc2009 maintains this fork. Farmer's Delight comes from [vectorwing and contributors](https://github.com/vectorwing/FarmersDelight).

The plugin uses [AGPL-3.0-only](LICENSE). [LICENSE-OWN-CODE.txt](LICENSE-OWN-CODE.txt) covers the separately licensed script. See [attribution](NOTICE.md) and [third-party licenses](THIRD_PARTY.md).
