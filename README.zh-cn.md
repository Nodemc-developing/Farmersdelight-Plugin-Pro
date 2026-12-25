# Farmersdelight-Plugin-Pro

[下载](https://github.com/Nodemc-developing/Farmersdelight-Plugin-Pro/releases/latest) · [文档](docs/README.md) · [English](README.md)

![农夫乐事插件版 Pro](.github/assets/farmersdelight-banner.svg)

面向 Paper 和 Folia 的农夫乐事插件，包含自定义作物、烹饪工作站、配方编辑和村民耕作。CraftEngine 提供物品、方块与客户端资源包。流体加工和储罐由 FluidCore 提供。所有功能免费。

## 安装

1. 使用 Minecraft 1.21–26.4.1 的 Paper 或 Folia。1.21.x 用 Java 21，26.x 用 Java 25。
2. 所有版本共用同一个插件 JAR。将它与 CraftEngine 26.9–26.12.1 放入 `plugins/`。Minecraft 26.4.1 需要 CraftEngine 26.12 或更高版本。需要流体时安装 FluidCore，需要成就时安装 UltimateAdvancementAPI。服务端整合包已附这两个依赖。
3. 将对应内容包的 `farmersdelight/` 解压到 `plugins/CraftEngine/resources/`。已安装 FluidCore 的服务器也可加入 `farmersdelight_fluids/`。已有自定义内容时，先合并自己的修改。
4. 启动服务器，用 CraftEngine 生成客户端资源包。

用 `/fd recipe` 查看配方。管理员可用 `/fd recipe edit` 编辑。实测版本和升级限制见[兼容性说明](docs/COMPATIBILITY.md)。

## 致谢与授权

[原插件](https://github.com/IOVEYOUMC0/Farmersdelight-Plugin)由灰度 HuiDu_OwO（IOVEYOUMC0）制作，本分支由 ydxc2009 维护。原模组来自 [vectorwing 和贡献者](https://github.com/vectorwing/FarmersDelight)。

插件主体使用 [AGPL-3.0-only](LICENSE)。独立脚本的许可范围见 [LICENSE-OWN-CODE.txt](LICENSE-OWN-CODE.txt)，素材和依赖见[来源声明](NOTICE.md)与[第三方授权](THIRD_PARTY.md)。
