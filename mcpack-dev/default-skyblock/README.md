# default-skyblock

客户端小 mod：**新建世界默认就是空岛**，玩家不用去「世界类型」里手动选。

- MC 1.21.1 / NeoForge 21.1.268
- 依赖 Skyblock Builder（`skyblockbuilder:skyblock`）；没装就静默不动，保持原版默认
- 纯客户端，服务端不需要装

## 原理

`CreateWorldScreen.openFresh`（新建世界）会传 `Optional.of(WorldPresets.NORMAL)` 和空的种子给
`WorldCreationUiState` 的构造；而「重建已有世界」走 `createFromExisting`，种子一定非空。

所以注入点选在 `WorldCreationUiState.<init>` 的 TAIL：种子为空时，从 `getNormalPresetList()`
里找出 `skyblockbuilder:skyblock`，调 `setWorldType(entry)`。`setWorldType` 内部会
`updateDimensions`，所以按钮显示和实际地形是一致的（这点很重要——只改显示不改维度的话，
界面写着空岛、生成出来还是普通地形）。

### 显示文字

「世界类型」那个按钮的文本来自 `WorldTypeEntry.describePreset()`，原版是
`generator.skyblockbuilder.skyblock` =「空岛」。`WorldTypeEntryMixin` 把这一项替换成我们自己的
key `defaultskyblock.world_type`，所以现在显示「推荐」。

改字只改 `src/main/resources/assets/defaultskyblock/lang/zh_cn.json` 里那一个 key，重跑
`build.sh` 就行；英文在 `en_us.json`。**只改显示，存档里的 preset key 不变。**

## 构建

```bash
bash build.sh          # -> build/default-skyblock-1.0.0.jar
```

不用 Gradle：这台机器上 `maven.neoforged.net` 被 DNS 污染，NeoGradle / ModDevGradle 拉不到
userdev。`libs/` 里放的是官方映射名的 jar（Mojang `client_mappings` + tiny-remapper 重映射
vanilla client.jar 得到），NeoForge 1.21.1 运行时就是官方名，所以编出来的字节码名字直接对得上，
不需要 refmap。

`libs/` 来源：

| 文件 | 来源 |
|---|---|
| `mc-1.21.1-official-client.jar` | Mojang client.jar(1.21.1) 用 client_mappings.txt 重映射成官方名 |
| `fancymodloader-loader-4.0.45.jar` | `.minecraft/libraries/net/neoforged/fancymodloader/loader/4.0.45/` |
| `mixin-0.8.5.jar` | `.minecraft/libraries/org/spongepowered/mixin/0.8.5/` |
| `slf4j-api-2.0.9.jar` | `.minecraft/libraries/org/slf4j/slf4j-api/2.0.9/` |

## 安装

把 jar 丢进实例的 `mods/`。测试实例：
`E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\`

## 验证（2026-12-13 实测，截图在 `evidence/`）

1. 载入日志：`Default Skyblock 1.0.0 (defaultskyblock)` + mixin 生效
2. 点「创建新的世界」直接进建世界屏，「世界」页显示 **世界类型：推荐**（原名「空岛」，已改名，见下），没动过任何按钮
3. 点「创建新的世界」进游戏 = 虚空 + 出生岛（`Successfully generated spawn` / template `default`）
4. 日志证据：`defaultskyblock: default world type = skyblockbuilder:skyblock (of 6 options)`

## 已知边界

- 只管「玩家自己新建存档」。要是以后整合包以「服务器 + 客户端」形式发，主世界空岛由服务端
  level.dat / world preset 决定，这个 mod 管不到。
- 「重建」已有世界走 `createFromExisting`，种子非空 → 跳过，不改那个世界的维度。
