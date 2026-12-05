# Documentation / 文档

[English README](../README.md) · [中文 README](../README.zh-cn.md)

## Server setup / 服主指南

- [Supported versions and known limits / 兼容性](COMPATIBILITY.md)
- [配置、配方与内容包](guides/CONFIGURATION-RECIPES.zh-CN.md)
- [流体罐](guides/FLUID-TANK.zh-CN.md)
- [村民](guides/VILLAGER.zh-CN.md)
- [森罗物语与模糊配方](guides/KALEIDOSCOPE-COMPAT.zh-CN.md)

### Commands / 常用命令

| Command | 用途 |
| --- | --- |
| `/fd help` | 查看可用命令 |
| `/fd recipe` | 浏览工作站配方 |
| `/fd recipe book` | 打开配方书 |
| `/fd recipe edit` | 编辑配方 |
| `/fd reload` | 重载插件配置与配方 |
| `/fd stats` | 查看运行时统计 |
| `/fd villager inventory` | 查看或管理附近村民的背包 |
| `/ce reload config` | 重载 CraftEngine 配置 |
| `/ce reload pack` | 重新生成 CraftEngine 资源包 |

Editing, reloading, and runtime statistics require administrator permissions.

For English menus, set `language: en_us` in the plugin's `config.yml`. FluidCore uses `default-language: en` in `lang.yml`. Item names and advancements follow the client language and the installed resource pack.

## Development and releases / 开发与发布

- Build and addon API · [English](DEVELOPMENT.md) · [中文](DEVELOPMENT.zh-cn.md)
- [Dependencies and corresponding sources / 依赖及源码](../libs/README.md)
- [Repository checks / 仓库检查](../tools/README.md)
- [Release notes / 发布记录](releases/) · [GitHub downloads](https://github.com/Nodemc-developing/Farmersdelight-Plugin-Pro/releases)
- [Historical verification / 历史验证](../verification/README.md)
