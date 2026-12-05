# Historical verification

Current supported versions and the latest CraftEngine test scope are in the [compatibility guide](../docs/COMPATIBILITY.md).

During these runs, Paper 1.21.2, Paper 26.1, and Folia 26.3 were unavailable from the official download service.

## English localization verification — 1.2.9, 2026-10-14

The English localization patch passed 1,001 Java tests, seven language-checker cases and 31 content-checker cases. Paper 26.3 build 140 / `977da0d` passed 49 native checks with CE 26.9.2 and another 49 with the CE 26.10 snapshot, using the same plugin and content-pack artifacts.

Those runs exercised actual FD/CE English and Chinese lookups, English regional fallback, bound reload-message arguments, category labels and tank unit conversions. This verifies loaded translations and headless behavior, not a physical client's rendering. The original plugins, pack/config inputs and FluidCore language file were restored. See the [English verification record](english-localization-2026-10-14/README.md).

## Native verification — 1.2.8, 2026-10-11

The frozen 1.2.8 JAR and matching manually installed content pack passed **181 native checks across four configurations**. The Java suite passed **1000 tests**, with no failures, errors or skipped tests. Static-checker regression tests also passed **4 language failure cases** and **31 content failure cases**.

| Server | Exact core build | Java | CraftEngine | Passed checks |
| --- | --- | --- | --- | --- |
| Paper 26.3 | 140 / `977da0d` | 25 | 26.9.2 | 45 / 45 |
| Paper 26.3 | 140 / `977da0d` | 25 | 26.10 snapshot | 46 / 46 |
| Paper 1.21.8 | 60 / `29c8822` | 21 | 26.9.2 | 45 / 45 |
| Folia 26.2 | 7 / `14b7fee` | 25 | 26.9.2 | 45 / 45 |

These runs checked manual content installation, restored items, mushroom visual pools and generation, basket storage/redstone/reload preservation, native water states, pie comparator signals, crop growth events, rope connections and wet-rope visual allocation, and skillet heat-source support. The 26.10 snapshot run also replayed a historical cache with its kelp visual pool full: all 32 wet-rope variants registered using one shared visual state. The [results](mod-alignment-2026-10-11/results.json) retain the individual checks, exact reports, static content results and hosted Chinese resource-pack validation. See the [review notes](mod-alignment-2026-10-11/README.zh-CN.md) for the remaining interactive checks.

This revision did not repeat the full historical version matrix or performance benchmarks. Native crop tests used real blocks and cancellable events with controlled input guards, rather than a player clicking bone meal. Real-client rope climbing and outlines, basket/fence appearance, protection-plugin combinations, physical hopper transfers and player break/drop interactions remain outside these runs. The shrub dispenser bone-meal entry is not implemented in this revision. Earlier failed diagnostic reports are retained, and each final run restored its original plugin configuration.

## Historical native-format verification — 1.2.2, 2026-10-05

FD 1.2.2 uses the native `farmersdelight_recipes` root and configuration version 4. Its 836-test full suite passed against the supplied stable CE API and the default Maven compile API. After the final FluidCore dependency refresh, all 65 FD fluid tests passed. The refreshed FluidCore platform suite passed 221 tests; its unchanged core retains the recorded 73-test result.

| Server | Exact build | CE | Result |
| --- | --- | --- | --- |
| Paper 26.3 | 140 / `977da0d` | 26.9.2 | 19 native + 2 loading checks passed |
| Folia 26.2 | 7 / `14b7fee` | 26.10 snapshot (`26.10-20260929.192451-4`) | 19 native + 2 loading checks passed |

Both runs used the same FD JAR, SHA-256 `b9c892f3df897965a408399f20b772737ca7b5884d4c9af98b4389265d6155b1`, and FluidCore SHA-256 `ae4c584cf18c1c11d716fed395bb8cdcdf05a204d1fcb68b784128220933f04a`. The UAA JAR remained unchanged. Actual native loading confirmed configuration version 4, the independent recipe root, exactly 28/107/24 workstation recipes and absence of the removed compatibility registrations. Source data for all 159 bundled recipes was compared without changing item IDs or gameplay rules.

The [verification manifest](native-format-1.2.2/manifest.json) retains results, fixed artifact hashes and exclusions. Original files, cache, plugins and registry entries were restored; the [restoration proof](native-format-1.2.2/restore-proof.json) records those checks. This round did not repeat the full-version matrix or performance benchmarks. Real-client rendering, manual menus and the other excluded interactive scenarios remain untested.

## Historical native verification — 1.2.1, 2026-10-05

The same FD and dependency JARs passed **14 combinations**, using both listed CraftEngine builds on every server below. Each combination ran 19 native correctness checks and two checks of actual CraftEngine loading diagnostics: **266 native checks and 28 loading checks passed**. The final FD unit suite passed **846 tests**.

Exact JAR checksums, core builds and byte-for-byte native reports are included in the [verification manifest](compatibility-1.2.1/manifest.json), with [scope and exclusions](compatibility-1.2.1/README.md).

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

## Configuration format

- [Migration to the native recipe format](native-format-1.2.2/configuration-migration.zh-CN.md)

## 1.1.0 服内检查

1.1.0 通过 493 项自动测试和仓库语言、资源、配置及 API 边界检查。使用 CraftEngine 26.10 快照与 FluidCore，在 Paper 26.3 和 Folia 26.2 各通过 52 项服内原生检查，覆盖实际事件分发与权限拒绝、流体事务、失败回滚、延迟取消、编辑保存及储罐掉落后重新放置恢复内容。服内检查使用原生玩家与背包测试对象，没有连接游戏客户端；完整内容包的客户端模型及其他未适配玩法仍应单独验收。

## 玩家手测验收

原生探针和单测不能代替客户端显示、真实点击及多人操作。以下项目需使用本轮资源包在测试服逐项确认，记录操作前后的物品数和罐内 mB；遇到差异时保留截图与时间。

| 步骤 | 操作与预期 |
| --- | --- |
| 1 模型与提示 | 分别获取普通罐和玻璃罐，确认名称、空罐提示、容量与物品模型；放置后不存在黑紫贴图、重复外壳或悬空液面。 |
| 2 灌装与排空 | 生存模式用水桶注入，再用空桶取回；每次正好改变 1000 mB，桶只交换一次。用瓶验证 250 mB 换算；水瓶须为真实水药水。满罐、不足一桶、不同流体和满背包均不吞物品或剩余流体。 |
| 3 液位与颜色 | 从少量到满罐检查玻璃罐液位逐级变化，水、牛奶、蜂蜜与岩浆颜色可区分。玻璃罐用染料染色时只扣一件；重复同色不再扣，玻璃颜色变化不改变流体数量或流体颜色。 |
| 4 朝向与含水 | 两种罐分别朝四个方向放置，并在水中放置。模型朝向正确；环境含水不增加罐内 mB。再改变罐内流体和玻璃颜色，确认客户端立即更新。 |
| 5 拆放与携带 | 记录精确数量和颜色后打掉罐，确认单件掉落的提示、容量条与液位模型；输入输出物品单独掉落，重新放置恢复流体和颜色。保存重启及区块卸载再加载后，仍在世界里的罐保留输入输出。 |
| 6 真实菜单 | 空手打开四行菜单，检查输入整叠、右键拆分、Shift 合叠和溢出余量；空光标取整叠输出，非空光标拒绝。只允许拖入输入，不能取走装饰；没有光标复制或幽灵物品。两人同时查看；走远、拆罐、失去权限或退出后不能返回旧窗口。配方编辑另用 `/fd recipe edit` 检查权限、取消返回与保存后重载。 |
| 7 加工与漏斗 | 海绵产出湿海绵并扣 1000 mB；泥土、混凝土粉等不耗水配方保持数量。漏斗持续输入、输出，输出满时不继续扣输入或流体；移走堵塞后恢复，拆除漏斗后空闲罐停止工作。 |
| 8 拒绝与恢复 | 在无权限位置尝试打开和转移，确认没有物品或流体变化。Folia 的跨区域成功、目标满、目标变更及区块卸载由专门原生报告核对；若日志出现恢复记录，先保留并检查记录，再操作原物品，不能靠重复点击判断已经补偿。 |

全部默认配方还需分别执行；“已注册 24 条”不表示 24 条均已实测。附加内容包、修改后的容量或高级组件配方应再跑同样步骤。旧格式流体存档不自动转换，保留未知原数据属于保护行为。
