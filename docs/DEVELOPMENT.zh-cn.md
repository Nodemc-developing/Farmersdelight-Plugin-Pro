# 构建与技术说明

[README](../README.zh-cn.md) · [English](DEVELOPMENT.md)

## 支持环境

- 目标范围：**Paper/Folia，Minecraft 1.21–26.4.1**。具体已验证构建和旧客户端表现差异见 [COMPATIBILITY.md](COMPATIBILITY.md)；适配分支存在不代表逐一验证了所有核心构建。
- 服务端 **1.21.x 使用 Java 21，26.x 使用 Java 25**；构建工具链使用 JDK 25。FD 与 FluidCore 均输出 Java 21 字节码，FD 通用业务按 Paper 1.21 API 编译。
- CraftEngine **26.9–26.12.1** 共用同一个 FD 插件 JAR。Minecraft 26.4.1 需要 CraftEngine 26.12 或更高版本。FD 启动时检查版本号和所需 API，加载内容时还会检查解析器和资源结构。
- 流体玩法需单独安装 `libs/` 中的兼容版 **FluidCore 0.1.0-SNAPSHOT**；成就需单独安装 **UltimateAdvancementAPI 2.8.1-pro.3**，其中包含十组原生适配器。两项依赖均不打入本插件或 API JAR；仅升级 FD 不会让旧依赖自动获得版本覆盖。

依赖构建、对应源码、构建步骤与授权见 [libs/README.md](../libs/README.md)。

## 构建

使用 JDK 25。首次检出时，先获取验证测试所需的公开 API 文档：

```text
git clone https://github.com/IOVEYOUMC0/FarmersdelightPluginWiKi.git wiki
```

随后构建：

```text
./gradlew build
```

发布版默认使用 CraftEngine 官方 Maven 仓库中的 **26.9** API 编译。要保留这个编译基线并使用 **26.12.1** API 运行测试，可执行

```text
./gradlew test -PceTestVersion=26.12.1
```

要使用本地 CraftEngine 服务端 JAR 编译和测试，可执行

```text
./gradlew build -PceJar=<受支持的CraftEngine-JAR> -PceLibraries=<CraftEngine/libs目录> -PfluidCoreJar=<FluidCore构建JAR>
```

`-PceJar` 也可用于 26.9.2 等只发布服务端 JAR 的版本。可选的 `ceLibraries` 参数用于指定 CraftEngine 的重映射运行库。

构建产物包括主插件 JAR 和供附属编译的 API-only JAR。API 包为 `com.huidu.farmersdelight.api`，附属以 `compileOnly` 引用 API JAR。现有附属构建方式要求其源码检出至本仓库的同级目录。

## 内容加载

配方从已启用的 CraftEngine 内容包加载。编辑时按原文件、根节点与配方 ID 保存，并保留不受管理的扩展字段。

内容包通过 `contentPackZip` 构建，手动解压到 `plugins/CraftEngine/resources/`。启动和重载不释放或补入 JAR 中的定义、资源及配方；只处理已启用的内容包。历史安装清单仅保留文件优先级识别。外部包之间同类别、同完整 ID 的配置定义冲突会明确报错。资源文件之间的冲突使用 CE 当前的 `resource-pack.duplicated-files-handler` 规则，保留 CE 输入顺序和文件扩展名排除设置；没有匹配规则时，保留首个外部文件并报告来源。资源生成使用受管理覆盖层，不改写外部素材目录。

标准浏览分类合并为一个入口，包含工具、食材、农作物、加工食品、食物、盛宴、装饰、野生植物和宠物食物九类。已加载物品去重并集，普通罐与玻璃罐分别提供入口。设置 `craftengine-resources.unified-categories: false` 可保留原分类树；该处理仅修改加载副本，不改写原内容包。

不转换旧流体库的世界或物品数据。已识别的旧载荷受到保护，不会被当作空罐覆盖。详见[配置与配方](guides/CONFIGURATION-RECIPES.zh-CN.md)及[流体罐说明](guides/FLUID-TANK.zh-CN.md)。

## 调度与更新

世界、玩家与背包操作留在所属服务端线程，文件解析和数据库操作异步执行。CraftEngine 提供原生休眠 ticker 时，烹饪锅与流体罐会使用它。旧版中，ticker 在休眠期间跳过业务逻辑，FluidCore 通过区块索引发送唤醒通知。

成就平时只同步变化的节点，资源包重载后重发定义。适配器限制与实现说明见[依赖文档](../libs/README.md)。

村民食物和物品数据的版本差异在初始化时绑定，背包数据包使用服务端对应版本的格式。较早的 Paper 构建会在 CraftEngine 并行解析前初始化 Bukkit 的声音和药水类型。精确构建见[历史验证](../verification/README.md)。

## 使用统计

bStats 3.2.1 的插件 ID 为 **34448**，登记名 **FarmersDelightPro**。在 `plugins/bStats/config.yml` 设置 `enabled: false` 并重启，可全局关闭统计。统计异步发送，支持 Folia，并在插件停用时结束任务。

## 源码与授权

配方编辑器、配方关联与手持煎锅等全部功能源码均在本仓库。AGPL-3.0-only 允许使用、修改与再分发，包括收费分发；须保留版权与许可声明、提供完整对应源码，并以相同许可发布修改版。修改版通过网络提供服务时，也须向与该服务交互的用户提供源码。

Farmer's Delight 素材保留 vectorwing 的 MIT 授权，包括装箱金苹果和装箱金胡萝卜模型、纹理。随附素材保留来源声明；服主自行提供的外部素材需确认相应分发权限。第三方依赖保留各自许可和发布规则。详见 [LICENSE](../LICENSE)、[NOTICE](../NOTICE.md)、[THIRD_PARTY](../THIRD_PARTY.md) 与 JAR 内声明。
