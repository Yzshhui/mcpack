# D-011 归档

归档日期：2026-12-13
推翻原因：用户定实现方式——玩家不用选择、新建世界默认就是模板空岛，基地直接用 Skyblock Builder 的默认岛，不做自定义 schematic；「固定 schematic 基地模板」被 D-012 取代。

### D-011 基地 = 固定 schematic 模板，新建世界默认直接给空岛
状态：`superseded`
理由：用户定：主世界基地固定（虚空 + 建筑），要完全用同一个模板，且「玩家没的选」——不想每次手选世界类型。实现：Skyblock Builder 的 schematic 放固定基地 + 一个 NeoForge 客户端小 mod（mixin 进新建世界界面，初始世界类型设为 Skyblock，datapack 改不了默认值，见 facts 主世界工具链条 3）。
代价/顺序：小 mod 写在实测之后——先手选 Skyblock 建世界跑通（无 schematic 默认行为、配 schematic 效果），再写默认化 mod；否则默认指向一个没验证过的预设。
