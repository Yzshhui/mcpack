# D-121 dungeonmanager 自授 `belt` 腰带槽（补回 LSP 移走后缺的槽）

归档日期：2026-12-17
推翻原因：用户 2026-12-17「怎么腰带还不一样，统一度量衡吧，可以咱们manager规定槽位，灾变饰品装进来吗」——不再单独补一个基础 `belt` 槽跟灾变的 `waist` 并存，改成 dungeonmanager 一次性授全套槽并沿用灾变槽 id（见 D-124）。

原条目：

状态：`active`（2026-12-17 已加数据文件 + 重编部署 jar、启动主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 「没有腰带槽位吗，可以补一个」。LSP 移出（D-120）后 `charm` / `belt` 两个槽随它一起没了，而 `dungeonmanager:soul_lantern`（引魂灯）挂在 `curios:belt`；灾变的 `waist` 槽中文也叫「腰带」但那是另一个槽，引魂灯挂不进去。
落地：新增 `mcpack-dev/dungeon-manager/src/main/resources/data/dungeonmanager/curios/entities/slots.json` = `{"entities": ["player"], "slots": ["belt"]}`（Curios 数据格式，给 player 授 belt）；槽定义仍用 `curios-neoforge-9.6.1` 自带的 `data/curios/curios/slots/belt.json`（order 180、`validators: ["curios:tag"]`、size 默认 1），dungeonmanager 里的 `data/curios/tags/item/belt.json`（`replace:false`）本来就有 `dungeonmanager:soul_lantern`。重编 `dungeon-manager-1.0.0.jar` 677,283 字节 md5 `fbede12d8cf290f6f286ad68c72ea236`（覆盖 D-119 的 `1ecf362a`）已拷入实例 `mods/`；`tools/launch-instance.py` 起到主菜单 76.889 s、curios 无数据解析报错（唯一 ERROR 是 DH 连 Modrinth 超时旧噪声），已关进程。
代价：① 只补了 `belt`（腰带）一个槽，`charm`（护符）没补 → `dungeonmanager:music_box` 仍无槽可戴（要补就在 slots.json 的 slots 里加 `"charm"`）；② 两个「腰带」并存：灾变 `waist`（1 位，belt_of_beginner 等用）和基础 `belt`（1 位，引魂灯用），中文同名但不通用；③ 要重启游戏才生效，老存档玩家的 Curios 栏会多 1 个腰带位。
