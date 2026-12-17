归档日期：2026-12-17
推翻原因：用户 2026-12-17 要求「拆成单独的 mod，不要把它加在一起了」→ 弹窗功能从 dungeon-manager 抽出，改成独立 mod `killpop`（见 decisions.md D-113）。

### D-111 击杀怪物弹窗：自己写进 dungeon-manager，弹怪自己的小模型 + 短音效 + 连杀 ×N
状态：`superseded`
理由：用户 2026-12-17：「只需要击杀怪物的时候，屏幕上当的一下弹出来一个小图标，再杀再弹，很有打击感」，图标口径选「怪物头」。现成 mod 走不通（Krylix 的击杀条只在死者是玩家时触发、杀怪只进左上角统计；Modrinth `kill-feed` 只有 Fabric 且 ARR）。
口径：副本维度里玩家杀**非玩家**生物 → 只给击杀者本人发 `MobKillPopupPayload(ResourceLocation entityTypeId)`；客户端在准星下方（屏幕高度 0.62 处）画约 30px 小框（淡金边 + 半透明黑底），用原版 `InventoryScreen.renderEntityInInventory` 画那只怪自己的 3D 小模型（正脸偏 22°、scissor 裁到框里），120ms 内 0.5→1.18 倍弹起、160ms 回落 1 倍、总 720ms，末尾 160ms 淡掉底衬；同时播原版 `entity.player.attack.strong`（1.25 起，连杀每杀 +0.06、最多 5 档）；1.5 秒内连杀算连杀，框右下角 `×N`。杀玩家不弹；主世界杀怪不弹。
落地：新类 `net/MobKillPopupPayload`、`client/ClientMobKillPopup`、`client/MobKillPopupRenderer`；`ServerEvents.onLivingDeath` 发（`!(victim instanceof Player) && isRaidDimension`）；`DungeonManager.registerPayloads` 注册 `mob_kill_popup`。`build.sh` exit=0；jar 661,328 字节 md5 `6d0722724eef3d8420da3793f1d8907a` 已拷入实例 mods（比上版 655,387 / `9a44e556` 多 3 个 class，无 0 字节 class）；`launch-instance.py` 起到主菜单（Sound engine started、Game took 95.8 s），日志 `loaded bundled raid pool (42 entries)`、mod 列表含 Dungeon Manager 1.0.0，无本次新增报错；进程已关。
代价/待验：① 未进游戏实测：模型朝向/大小/位置、弹出节奏、音量音调、×N 位置；② 画的是整只怪的小模型（没有截脸），恶魂/蜘蛛/幻翼这类宽扁模型可能被框边裁；③ 模型不跟着淡出（末尾直接消失）；④ 新建的干净实体，不显示装备/粒子（例如穿 Epic Knights 钢甲的怪这里光着）；⑤ 每人各自弹自己的击杀，队友击杀不通知。
