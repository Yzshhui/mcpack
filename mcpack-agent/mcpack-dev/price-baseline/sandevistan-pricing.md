# Sandevistan 6.2.1 物品定价（281 件，含逐件理由）

> 口径：prices.json 只存「价值」；回收 = ceil(价值×0.9)、商店出售 = ceil(价值×1.1)（D-145）。
> 生成：2026-12-19，分 7 批外包给天翼 `xing4.1-preview`（另有 1 批 reasoning 截断拆两半重跑；合计约 8.9 万 token，含那次重跑）后本地校对（配方/档位，改动 12 条标了「校对」）。
> 0 价的刷怪蛋不进表。档案：`sandevistan-values.json`（id→价值，带理由）。

## 一、材料 / 组件 / 药品（81 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:imunossupressor` | Immunosuppressant | 50 | 抗排异医疗消耗品，配方低但功能稳定 |
| `sandevistan:estabilizador_neural` | Neural Stabilizer | 500 | 抗精神错乱核心消耗品，蜂蜜配方较贵 |
| `sandevistan:fibra_sinaptica` | Synaptic Fiber | 100 | 神经义体材料，四料合成 |
| `sandevistan:aluminio` | Aluminium Ingot | 30 | 铝金属基础材料，熔炼自铝土 |
| `sandevistan:litio` | Lithium | 40 | 高能电池核心，稀有金属 |
| `sandevistan:titanio` | Titanium Ingot | 180 | 钛金属锭，九粒合成，高强度材料 |
| `sandevistan:cromo` | Chromium | 80 | 稀有合金材料，义体能源相关 |
| `sandevistan:silicio` | Silicon | 20 | 半导体基础，硅石熔炼 |
| `sandevistan:borracha` | Rubber | 25 | 橡胶合成，弹性材料 |
| `sandevistan:plastico` | Plastic | 40 | 高分子材料，聚合物加工 |
| `sandevistan:chumbo` | Lead Ingot | 120 | 铅锭锚点120，蓄电池材料 |
| `sandevistan:liga_carbono` | Carbon Alloy | 300 | 碳合金，高强度结构材料 |
| `sandevistan:chapa_aco` | Steel Sheet | 230 | 钢板，钢锭压制 |
| `sandevistan:barra_aluminio` | Aluminium Bar | 20 | 铝条，铝锭加工 |
| `sandevistan:placa_aluminio` | Aluminium Plate | 30 | 铝板，铝材压制 |
| `sandevistan:bobina` | Coil | 90 | 铜铁线圈，能源基础 |
| `sandevistan:fibra_optica` | Optical Fibre | 12 | 光纤，玻璃塑料拉丝 |
| `sandevistan:contator` | Contactor | 80 | 电力接触器，电路组件 |
| `sandevistan:transformador` | Transformer | 150 | 变压器，能源设施 |
| `sandevistan:led` | LED | 70 | 发光二极管，电子元件 |
| `sandevistan:diodo` | Diode | 40 | 半导体二极管，硅塑合成 |
| `sandevistan:transistor` | Transistor | 40 | 晶体管，芯片核心 |
| `sandevistan:rele` | Relay | 60 | 继电器，控制元件 |
| `sandevistan:fusivel` | Fuse | 20 | 保险丝，电路保护 |
| `sandevistan:sensor` | Sensor | 180 | 传感器，电子感知 |
| `sandevistan:micro_computador` | Micro Computer | 960 | 配方校对：计算核心730+电路板70+芯片75+晶体管40≈960（原500） *(校对)* |
| `sandevistan:amostra_biologica` | Biological Sample | 10 | 生物样本，腐烂肉或蛛眼装瓶 |
| `sandevistan:rolamento` | Bearing | 160 | 轴承，铁料锻造 |
| `sandevistan:motor_inducao` | Electric Induction Motor | 500 | 感应电机，动力组件 |
| `sandevistan:cooler` | Cooler | 570 | 散热风扇，铝铁组装 |
| `sandevistan:wafer_silicio` | Silicon Wafer | 90 | 硅晶圆，半导体基底 |
| `sandevistan:bobina_supercondutora` | Superconducting Coil | 400 | 超导线圈，高能能源 |
| `sandevistan:turbina_ar_condensado` | Condensed Air Turbine | 600 | 压缩空气轮机，稀有动力 |
| `sandevistan:turbina_jato` | Jet Turbine | 800 | 喷气轮机，高价值动力 |
| `sandevistan:latex` | Latex | 10 | 橡胶原料，树木采集 |
| `sandevistan:extrator_latex` | Latex Extractor | 490 | 采胶设备，铁桶合成 |
| `sandevistan:polimero` | Polymer | 75 | 聚合物，生物树脂合成 |
| `sandevistan:pepita_titanio` | Titanium Nugget | 20 | 钛粒，钛锭分割 |
| `sandevistan:silicio_bruto` | Raw Silicon | 20 | 粗硅，沙石英烧制 |
| `sandevistan:chumbo_bruto` | Raw Lead | 120 | 粗铅，铅矿粉碎 |
| `sandevistan:bauxita` | Bauxite | 25 | 铝土矿，炼铝原料 |
| `sandevistan:ventoinha` | Fan | 440 | 风扇，铁轴承组装 |
| `sandevistan:bateria_energia` | Power Battery | 300 | 电力电池，锂铜红石 |
| `sandevistan:link_neural` | Neural Link | 2000 | 神经插槽，义体核心 |
| `sandevistan:chipware` | Chipware | 1500 | 芯片载体，神经模块 |
| `sandevistan:seringa` | Empty Syringe | 20 | 空注射器，铁粒制作 |
| `sandevistan:pilula_sanidade` | Sanity Pill | 300 | 精神稳定药，抗失控 |
| `sandevistan:sucata` | Scrap | 10 | 机器人废料，回收材料 |
| `sandevistan:lingote_aco` | Steel Ingot | 220 | 钢锭锚点220 |
| `sandevistan:carbono` | Carbon | 50 | 碳材料，合金原料 |
| `sandevistan:componente_comum` | Common Component | 30 | 机器人通用零件 |
| `sandevistan:componente_melhorado` | Improved Component | 80 | 机器人强化零件 |
| `sandevistan:componente_alta_precisao` | High-Precision Component | 250 | 配方校对：改进组件80+电容90+芯片75≈250（原120） *(校对)* |
| `sandevistan:conjunto_engrenagens` | Gear Set | 40 | 齿轮组，机器人掉落 |
| `sandevistan:fios_eletronicos` | Electronic Wires | 20 | 电子线，机器人掉落 |
| `sandevistan:nucleo_computacional` | Computing Core | 730 | 配方校对：改进组件80+电路板70+散热器570≈720（原150偏低） *(校对)* |
| `sandevistan:barra_solda` | Solder Bar | 70 | 焊条，铅铁合金 |
| `sandevistan:placa_circuito` | Circuit Board | 70 | 电路板，塑料铜焊 |
| `sandevistan:capacitor` | Capacitor | 90 | 电容器，铝塑焊 |
| `sandevistan:musculo_sintetico` | Synthetic Muscle | 100 | 合成肌肉，义体材料 |
| `sandevistan:resina_biocompativel` | Biocompatible Resin | 140 | 生物树脂，蜂蜜黏液 |
| `sandevistan:liga_reforcada` | Reinforced Alloy | 400 | 强化合金，高耐久材料 |
| `sandevistan:fluido_refrigerante` | Coolant Fluid | 50 | 冷却液，雪青金石 |
| `sandevistan:pigmento_falcon` | Green Pigment (Falcon) | 30 | Falcon绿色颜料 |
| `sandevistan:pigmento_apogee` | Light Green Pigment (Apogee) | 30 | Apogee浅绿颜料 |
| `sandevistan:pigmento_dynalar` | Blue Pigment (Dynalar) | 45 | 配方校对：蓝染料36+冷却液≈43（其他色颜料 30 不变） *(校对)* |
| `sandevistan:pigmento_zetatech` | Yellow Pigment (Zetatech) | 30 | Zetatech黄色颜料 |
| `sandevistan:pigmento_qiant` | Orange Pigment (QianT) | 30 | QianT橙色颜料 |
| `sandevistan:celula_basica` | Basic Cell | 40 | 基础电池单元 |
| `sandevistan:celula_ions` | Ion Cell | 100 | 离子电池单元 |
| `sandevistan:bateria_litio` | Lithium Battery | 500 | 锂电池，高容量能源 |
| `sandevistan:bateria_alta_densidade` | High-Density Battery | 1000 | 高密度电池，能源核心 |
| `sandevistan:nucleo_fusao` | Compact Fusion Core | 2000 | 紧凑聚变核心，高能 |
| `sandevistan:matriz_contencao` | Containment Matrix | 1500 | 约束矩阵，高阶装置 |
| `sandevistan:nucleo_estelar` | Stellar Core | 3000 | 恒星核心，终极能源 |
| `sandevistan:estabilizador_neural_2` | Neural Stabilizer II | 800 | II级精神稳定剂，配方升级 |
| `sandevistan:estabilizador_neural_3` | Neural Stabilizer III | 1200 | III级精神稳定剂，稀有材料 |
| `sandevistan:pilula_sanidade_2` | Sanity Pill II | 600 | II级精神药，效果增强 |
| `sandevistan:pilula_sanidade_3` | Sanity Pill III | 1000 | III级精神药，高阶抗失控 |
| `sandevistan:imunossupressor_2` | Immunosuppressant II | 120 | II级免疫抑制，配方增强 |
| `sandevistan:imunossupressor_3` | Immunosuppressant III | 250 | III级免疫抑制，稀有材料 |

## 二、方块与能源设备（17 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:minerio_litio` | Lithium Ore | 40 | 锂矿石，电池核心原料，矿藏产出 |
| `sandevistan:minerio_titanio` | Titanium Ore | 70 | 钛矿石，高端工具材料，矿藏产出 |
| `sandevistan:minerio_chumbo` | Lead Ore | 80 | 铅矿石，合金与电池材料，矿藏产出 |
| `sandevistan:minerio_bauxita` | Bauxite Ore | 50 | 铝土矿，铝材源头，矿藏产出 |
| `sandevistan:clinica_ripperdoc` | Ripperdoc's Clinic | 650 | 义体诊所，配方约635，解锁植入手术溢价 |
| `sandevistan:bancada_montagem` | Assembly Bench | 850 | 装配台，芯片加双电机，配方约867 |
| `sandevistan:bancada_medicinal` | Medicinal Bench | 250 | 医药台，低成本手术台，配方约235 |
| `sandevistan:reciclador_sucata` | Scrap Recycler | 2320 | 配方校对：风扇+2电机+漏斗+5铁锭≈2280（原850） *(校对)* |
| `sandevistan:carregador_baterias` | Battery Charger | 1900 | 配方校对：电容+2电机+电池+5铁锭≈1860（原1050） *(校对)* |
| `sandevistan:gerador_combustivel` | Fuel Generator | 700 | 燃油发电机，燃料发电，配方约700 |
| `sandevistan:painel_solar` | Solar Panel | 210 | 配方校对：3玻璃+2硅+电路板+3铝板≈210（原550，会合成套利） *(校对)* |
| `sandevistan:turbina_eolica` | Wind Turbine | 2120 | 配方校对：3风扇+感应电机+3铁锭≈2080（原600） *(校对)* |
| `sandevistan:gerador_termico` | Thermal Generator | 1300 | 热力发电机，岩浆供电，配方约1300 |
| `sandevistan:estatua_antiraid` | Anti-Raid Statue | 1250 | 防突袭雕像，绿宝石镶嵌，配方约1265 |
| `sandevistan:mesa_upgrades` | Upgrade Table | 5100 | 升级台，附魔砧加钢材，配方约5120 |
| `sandevistan:cabo_energia` | Energy Cable | 45 | 能量电缆，便宜基建，配方约44 |
| `sandevistan:bateria_armazenamento` | Storage Battery | 750 | 储能电池，万级FE储能，配方约771 |

## 三、Sandevistan 本体与系列部件（35 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:sandevistan` | Sandevistan Militech Apogee IV | 39000 | 顶级IV档Sandevistan，战力核心 |
| `sandevistan:neuralink` | Neuralink | 9000 | 神经链接基础件，义体必备 |
| `sandevistan:espinha` | Spine | 8800 | 脊柱组件，提供支撑与护甲 |
| `sandevistan:acelerador` | Accelerator | 9200 | 加速核心，提升攻速 |
| `sandevistan:sandevistan_falcon` | Militech Falcon IV | 38000 | Falcon IV档，强力时间减速 |
| `sandevistan:sandevistan_dynalar` | Dynalar Sandevistan IV | 38500 | Dynalar IV档，高阶时间装置 |
| `sandevistan:sandevistan_zetatech` | Zetatech Sandevistan IV | 40500 | Zetatech IV档，顶级时间武器 |
| `sandevistan:sandevistan_qiant` | QianT Warp Dancer IV | 43000 | QianT IV档，最高规格Sandevistan |
| `sandevistan:neuralink_falcon` | Neuralink Falcon | 9500 | Falcon系神经接口 |
| `sandevistan:espinha_falcon` | Spine Falcon | 9300 | Falcon系脊柱组件 |
| `sandevistan:acelerador_falcon` | Accelerator Falcon | 9700 | Falcon系加速核心 |
| `sandevistan:neuralink_dynalar` | Neuralink Dynalar | 9600 | Dynalar系神经接口 |
| `sandevistan:espinha_dynalar` | Spine Dynalar | 9400 | Dynalar系脊柱组件 |
| `sandevistan:acelerador_dynalar` | Accelerator Dynalar | 9800 | Dynalar系加速核心 |
| `sandevistan:neuralink_zetatech` | Neuralink Zetatech | 9800 | Zetatech系神经接口 |
| `sandevistan:espinha_zetatech` | Spine Zetatech | 9600 | Zetatech系脊柱组件 |
| `sandevistan:acelerador_zetatech` | Accelerator Zetatech | 10000 | Zetatech系加速核心 |
| `sandevistan:neuralink_qiant` | Neuralink QianT | 10000 | QianT系神经接口 |
| `sandevistan:espinha_qiant` | Spine QianT | 9800 | QianT系脊柱组件 |
| `sandevistan:acelerador_qiant` | Accelerator QianT | 10200 | QianT系加速核心 |
| `sandevistan:sandevistan_t1` | Sandevistan Militech Apogee I | 9000 | Apogee I档入门Sandevistan |
| `sandevistan:sandevistan_t2` | Sandevistan Militech Apogee II | 16000 | Apogee II档进阶Sandevistan |
| `sandevistan:sandevistan_t3` | Sandevistan Militech Apogee III | 26000 | Apogee III档高阶Sandevistan |
| `sandevistan:sandevistan_falcon_t1` | Militech Falcon I | 8500 | Falcon I档入门Sandevistan |
| `sandevistan:sandevistan_falcon_t2` | Militech Falcon II | 15000 | Falcon II档进阶Sandevistan |
| `sandevistan:sandevistan_falcon_t3` | Militech Falcon III | 25000 | Falcon III档高阶Sandevistan |
| `sandevistan:sandevistan_dynalar_t1` | Dynalar Sandevistan I | 8700 | Dynalar I档入门Sandevistan |
| `sandevistan:sandevistan_dynalar_t2` | Dynalar Sandevistan II | 15500 | Dynalar II档进阶Sandevistan |
| `sandevistan:sandevistan_dynalar_t3` | Dynalar Sandevistan III | 25500 | Dynalar III档高阶Sandevistan |
| `sandevistan:sandevistan_zetatech_t1` | Zetatech Sandevistan I | 9300 | Zetatech I档入门Sandevistan |
| `sandevistan:sandevistan_zetatech_t2` | Zetatech Sandevistan II | 16500 | Zetatech II档进阶Sandevistan |
| `sandevistan:sandevistan_zetatech_t3` | Zetatech Sandevistan III | 27000 | Zetatech III档高阶Sandevistan |
| `sandevistan:sandevistan_qiant_t1` | QianT Warp Dancer I | 9700 | QianT I档入门Sandevistan |
| `sandevistan:sandevistan_qiant_t2` | QianT Warp Dancer II | 17500 | QianT II档进阶Sandevistan |
| `sandevistan:sandevistan_qiant_t3` | QianT Warp Dancer III | 28500 | QianT III档高阶Sandevistan |

## 四、义体植入体（肢体 / 器官 / 芯片）（29 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:chip` | Circuit Chip | 75 | 铜红石铁锭金粒四材配方÷2≈74，取整75 |
| `sandevistan:braco_ferro` | Gorilla Arm | 5000 | 近战伤害植入体，医生售卖，按load锚点定档 |
| `sandevistan:chip_artes_marciais` | Martial Arts Chip | 2500 | 武术芯片强化格斗，医生售卖件 |
| `sandevistan:chip_supressao_dor` | Pain Suppression Chip | 2000 | 止痛芯片生存向，医生售卖件 |
| `sandevistan:chip_mineracao` | Mining Chip | 2500 | 采矿芯片效率向，医生售卖件 |
| `sandevistan:chip_andarilho` | Walker Chip | 2000 | 行走芯片移速向，医生售卖件 |
| `sandevistan:estrutura_ossea` | Reinforced Bone Structure | 4000 | 护甲抗抓减摔植入体，医生售卖件 |
| `sandevistan:sistema_nervoso` | Enhanced Nervous System | 5000 | 移速攻速植入体，战力核心，医生售卖 |
| `sandevistan:coracao_ferro` | Iron Heart | 4500 | 血量上限植入体，医生售卖件 |
| `sandevistan:pernas_ciberneticas` | Cybernetic Legs | 4500 | 移速跳跃减摔植入体，医生售卖件 |
| `sandevistan:braco_ferro_2` | Gorilla Arm II | 9000 | II档近战强化，约1.8倍上一档 |
| `sandevistan:braco_ferro_3` | Gorilla Arm III | 16000 | III档近战顶配，约1.8倍上一档 |
| `sandevistan:pernas_ciberneticas_2` | Cybernetic Legs II | 8500 | II档腿部强化，约1.9倍上一档 |
| `sandevistan:pernas_ciberneticas_3` | Cybernetic Legs III | 15000 | III档腿部顶配，约1.8倍上一档 |
| `sandevistan:estrutura_ossea_2` | Reinforced Bone Structure II | 7500 | II档骨骼强化，约1.9倍上一档 |
| `sandevistan:estrutura_ossea_3` | Reinforced Bone Structure III | 14000 | III档骨骼顶配，约1.9倍上一档 |
| `sandevistan:sistema_nervoso_2` | Enhanced Nervous System II | 9500 | II档神经强化，约1.9倍上一档 |
| `sandevistan:sistema_nervoso_3` | Enhanced Nervous System III | 17000 | III档神经顶配，约1.8倍上一档 |
| `sandevistan:coracao_ferro_2` | Iron Heart II | 8500 | II档心脏强化，约1.9倍上一档 |
| `sandevistan:coracao_ferro_3` | Iron Heart III | 15000 | III档心脏顶配，约1.8倍上一档 |
| `sandevistan:chip_artes_marciais_2` | Martial Arts Chip II | 5000 | II档武术芯片，约2倍上一档 |
| `sandevistan:chip_artes_marciais_3` | Martial Arts Chip III | 9000 | III档武术芯片，约1.8倍上一档 |
| `sandevistan:chip_supressao_dor_2` | Pain Suppression Chip II | 4000 | II档止痛芯片，约2倍上一档 |
| `sandevistan:chip_supressao_dor_3` | Pain Suppression Chip III | 7500 | III档止痛芯片，约1.9倍上一档 |
| `sandevistan:chip_andarilho_2` | Walker Chip II | 4000 | II档行走芯片，约2倍上一档 |
| `sandevistan:chip_andarilho_3` | Walker Chip III | 7500 | III档行走芯片，约1.9倍上一档 |
| `sandevistan:chip_ram` | RAM Chip | 1500 | 内存芯片，能源向，医生售卖件 |
| `sandevistan:chip_ram_2` | RAM Chip II | 3000 | II档内存芯片，约2倍上一档 |
| `sandevistan:chip_ram_3` | RAM Chip III | 6000 | III档内存芯片，约2倍上一档 |

## 五、义体植入体（机动 / 视觉 / 植入能源）（29 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:modulo_ram` | RAM Module | 400 | 赛博装备通用电子元件，合成材料 |
| `sandevistan:bota_voadora` | Flying Boot | 3000 | 飞行靴I，空中机动入门件 |
| `sandevistan:jetpack` | Jetpack | 4500 | 喷气背包I，机动性核心装备 |
| `sandevistan:implante_xp` | XP Implant | 4000 | 被动经验植入，加速升级 |
| `sandevistan:implante_xp_2` | XP Implant II | 7000 | XP植入II，经验收益提升 |
| `sandevistan:implante_xp_3` | XP Implant III | 12000 | XP植入III，高阶经验件 |
| `sandevistan:scanner_minerios` | Ore Scanner [WIP] | 2500 | 矿石扫描I，搜刮向导工具 |
| `sandevistan:scanner_minerios_2` | Ore Scanner II [WIP] | 4500 | 矿石扫描II，探测范围扩大 |
| `sandevistan:scanner_minerios_3` | Ore Scanner III [WIP] | 8000 | 矿石扫描III，终极扫描件 |
| `sandevistan:olho_zoom` | Zoom Eyes | 3200 | 变焦眼I，远程侦察实用 |
| `sandevistan:olho_tatico` | Tactical Eyes [WIP] | 3800 | 战术眼I，敌情标记透视 |
| `sandevistan:olho_laser` | Laser Eyes | 4500 | 激光眼I，瞄准辅助强 |
| `sandevistan:olho_visao` | Night Vision Eyes | 3200 | 夜视眼I，黑暗探索必备 |
| `sandevistan:bota_voadora_2` | Flying Boot II | 5400 | 飞行靴II，滞空与速度提升 |
| `sandevistan:bota_voadora_3` | Flying Boot III | 9500 | 飞行靴III，顶配飞行件 |
| `sandevistan:jetpack_2` | Jetpack II | 8000 | 喷气背包II，推力与续航增强 |
| `sandevistan:jetpack_3` | Jetpack III | 14000 | 喷气背包III，顶级机动件 |
| `sandevistan:olho_zoom_2` | Zoom Eyes II | 5600 | 变焦眼II，变焦倍率提升 |
| `sandevistan:olho_zoom_3` | Zoom Eyes III | 10000 | 变焦眼III，远距侦察顶配 |
| `sandevistan:olho_tatico_2` | Tactical Eyes II [WIP] | 6600 | 战术眼II，战术信息增强 |
| `sandevistan:olho_tatico_3` | Tactical Eyes III [WIP] | 11500 | 战术眼III，全战场感知件 |
| `sandevistan:olho_laser_2` | Laser Eyes II | 8000 | 激光眼II，瞄准更稳更远 |
| `sandevistan:olho_laser_3` | Laser Eyes III | 14000 | 激光眼III，精确打击顶配 |
| `sandevistan:olho_visao_2` | Night Vision Eyes II | 5600 | 夜视眼II，夜视距离增强 |
| `sandevistan:olho_visao_3` | Night Vision Eyes III | 10000 | 夜视眼III，全黑环境件 |
| `sandevistan:implante_solar` | Solar Implant | 3000 | 太阳能植入，省电池依赖 |
| `sandevistan:implante_solar_2` | Solar Implant II | 5400 | 太阳能植入II，产能提升 |
| `sandevistan:implante_solar_3` | Solar Implant III | 9500 | 太阳能植入III，高效供能件 |
| `sandevistan:reator_arc` | Arc Reactor | 6000 | 高效发电核心，能源枢纽 |

## 六、义体植入体（战斗 / 模块 / 皮肤 / 辅助）（59 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:reator_arc_2` | Arc Reactor II | 9500 | 档位校对：II 档须高于 I 档 6000 *(校对)* |
| `sandevistan:reator_arc_3` | Arc Reactor III | 15000 | 档位校对：III 档高于 II 档 *(校对)* |
| `sandevistan:reator_arc_4` | Arc Reactor IV | 20000 | 档位校对：IV 档高于 III 档 *(校对)* |
| `sandevistan:lamina_mantis` | Mantis Blade | 1500 | 近战植入武器，强于钻石剑，基准1500 |
| `sandevistan:lamina_mantis_2` | Mantis Blade II | 2500 | II档近战强化，基准2500 |
| `sandevistan:lamina_mantis_3` | Mantis Blade III | 4000 | III档近战强化，基准4000 |
| `sandevistan:lamina_mantis_4` | Mantis Blade IV | 6500 | IV档顶级近战，基准6500 |
| `sandevistan:injetor_automatico` | Auto Injector | 2000 | 自动回血生存植入，基准2000 |
| `sandevistan:injetor_automatico_2` | Auto Injector II | 3500 | II档自动回血，基准3500 |
| `sandevistan:injetor_automatico_3` | Auto Injector III | 5500 | III档自动回血，基准5500 |
| `sandevistan:jetpack_4` | Jetpack IV | 22000 | 档位校对：IV 档须高于 III 档 14000 *(校对)* |
| `sandevistan:ferramenta_multiuso` | Multi-Tool | 450 | 钢级多功能工具，基准450 |
| `sandevistan:modulo_velocidade` | Speed Module | 400 | I档移速模块，基准400 |
| `sandevistan:modulo_dano` | Damage Module | 450 | I档伤害模块，基准450 |
| `sandevistan:modulo_eficiencia` | Efficiency Module | 350 | I档挖掘效率模块，基准350 |
| `sandevistan:modulo_fortuna` | Fortune Module | 350 | I档时运模块，基准350 |
| `sandevistan:modulo_velocidade_2` | Speed Module II | 700 | II档移速模块，基准700 |
| `sandevistan:modulo_velocidade_3` | Speed Module III | 1100 | III档移速模块，基准1100 |
| `sandevistan:modulo_dano_2` | Damage Module II | 800 | II档伤害模块，基准800 |
| `sandevistan:modulo_dano_3` | Damage Module III | 1300 | III档伤害模块，基准1300 |
| `sandevistan:modulo_eficiencia_2` | Efficiency Module II | 600 | II档挖掘效率模块，基准600 |
| `sandevistan:modulo_eficiencia_3` | Efficiency Module III | 1000 | III档挖掘效率模块，基准1000 |
| `sandevistan:modulo_fortuna_2` | Fortune Module II | 600 | II档时运模块，基准600 |
| `sandevistan:modulo_fortuna_3` | Fortune Module III | 1000 | III档时运模块，基准1000 |
| `sandevistan:modulo_durabilidade` | Durability Module I | 300 | I档耐久模块，基准300 |
| `sandevistan:modulo_durabilidade_2` | Durability Module II | 550 | II档耐久模块，基准550 |
| `sandevistan:modulo_durabilidade_3` | Durability Module III | 900 | III档耐久模块，基准900 |
| `sandevistan:modulo_congelante` | Freezing Aspect I | 450 | I档冰冻元素模块，基准450 |
| `sandevistan:modulo_congelante_2` | Freezing Aspect II | 800 | II档冰冻元素模块，基准800 |
| `sandevistan:modulo_congelante_3` | Freezing Aspect III | 1300 | III档冰冻元素模块，基准1300 |
| `sandevistan:modulo_venenoso` | Venomous Aspect I | 450 | I档中毒元素模块，基准450 |
| `sandevistan:modulo_venenoso_2` | Venomous Aspect II | 800 | II档中毒元素模块，基准800 |
| `sandevistan:modulo_venenoso_3` | Venomous Aspect III | 1300 | III档中毒元素模块，基准1300 |
| `sandevistan:modulo_wither` | Wither Aspect I | 500 | I档凋灵元素模块，基准500 |
| `sandevistan:modulo_wither_2` | Wither Aspect II | 900 | II档凋灵元素模块，基准900 |
| `sandevistan:modulo_wither_3` | Wither Aspect III | 1500 | III档凋灵元素模块，基准1500 |
| `sandevistan:modulo_trovejante` | Thunderous Aspect I | 500 | I档雷电元素模块，基准500 |
| `sandevistan:modulo_trovejante_2` | Thunderous Aspect II | 900 | II档雷电元素模块，基准900 |
| `sandevistan:modulo_trovejante_3` | Thunderous Aspect III | 1500 | III档雷电元素模块，基准1500 |
| `sandevistan:modulo_encantamento` | Enchantment Module | 800 | 附魔赋能模块，功能独特，基准800 |
| `sandevistan:canhao_de_braco` | Arm Cannon I | 2000 | I档臂炮武器植入，基准2000 |
| `sandevistan:canhao_de_braco_2` | Arm Cannon II | 3500 | II档臂炮武器植入，基准3500 |
| `sandevistan:canhao_de_braco_3` | Arm Cannon III | 5500 | III档臂炮武器植入，基准5500 |
| `sandevistan:respiracao_aquatica` | Aquatic Breathing I | 1200 | I档水下呼吸，基准1200 |
| `sandevistan:respiracao_aquatica_2` | Aquatic Breathing II | 2000 | II档水下呼吸，基准2000 |
| `sandevistan:respiracao_aquatica_3` | Aquatic Breathing III | 3200 | III档水下呼吸，基准3200 |
| `sandevistan:pulmao_reforcado` | Reinforced Lungs I | 1000 | I档肺活量强化，基准1000 |
| `sandevistan:pulmao_reforcado_2` | Reinforced Lungs II | 1700 | II档肺活量强化，基准1700 |
| `sandevistan:pulmao_reforcado_3` | Reinforced Lungs III | 2800 | III档肺活量强化，基准2800 |
| `sandevistan:adrenalina` | Adrenaline Implant | 3000 | 战斗肾上腺素buff，基准3000 |
| `sandevistan:bomba_de_sangue` | Blood Pump Implant | 2500 | 血液泵战斗辅助，基准2500 |
| `sandevistan:microrrotores` | Microrotors Implant | 2500 | 微型转子悬浮辅助，基准2500 |
| `sandevistan:implante_pele` | Iron Skin Implant | 1200 | 铁皮减伤，基准1200 |
| `sandevistan:implante_pele_2` | Lead Skin Implant | 2000 | 铅皮减伤，基准2000 |
| `sandevistan:implante_pele_3` | Steel Skin Implant | 3200 | 钢皮减伤，基准3200 |
| `sandevistan:implante_pele_4` | Diamond Skin Implant | 5000 | 钻石皮减伤，基准5000 |
| `sandevistan:implante_pele_5` | Titanium Skin Implant | 8000 | 钛皮减伤，基准8000 |
| `sandevistan:implante_pele_6` | Netherite Skin Implant | 12000 | 下界合金皮顶级减伤，基准12000 |
| `sandevistan:regulador_dosagem` | Dosage Regulator Implant | 2000 | 剂量调节控负荷，基准2000 |

## 七、工具 / 武器 / 执照道具 / 刷怪蛋（31 件）

| 物品 id | 名称 | 价值 | 理由 |
|---|---|---:|---|
| `sandevistan:robo_zumbi_spawn_egg` | Robot Zombie Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:robo_creeper_spawn_egg` | Robot Creeper Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:robo_esqueleto_spawn_egg` | Robot Skeleton Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:robo_cao_spawn_egg` | Mechanical Dog Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:robo_seguranca_spawn_egg` | Security Robot Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:robo_drone_spawn_egg` | Scrap Drone Spawn Egg | 0 | 刷怪蛋按规则给0 |
| `sandevistan:espada_aco` | Steel Sword | 440 | 两根钢锭配方价，强度介于铁钻之间 |
| `sandevistan:espada_ciber` | Cyber Sword | 1200 | 钻石级战力加四模块槽，高于钢剑 |
| `sandevistan:picareta_aco` | Steel Pickaxe | 660 | 三钢锭配方，镐类基准价 |
| `sandevistan:picareta_ciber` | Cyber Pickaxe | 1800 | 钻石级镐，模块槽溢价 |
| `sandevistan:machado_aco` | Steel Axe | 660 | 同镐三锭配方，斧类基准 |
| `sandevistan:machado_ciber` | Cyber Axe | 1800 | 钻石级斧，模块槽溢价 |
| `sandevistan:pa_aco` | Steel Shovel | 230 | 单锭加棍，铲类低价工具 |
| `sandevistan:pa_ciber` | Cyber Shovel | 750 | 钻石级铲，模块槽溢价 |
| `sandevistan:enxada_aco` | Steel Hoe | 440 | 双锭配方，锄类基准价 |
| `sandevistan:enxada_ciber` | Cyber Hoe | 1200 | 钻石级锄，模块槽溢价 |
| `sandevistan:arco_aco` | Steel Bow | 700 | 三锭加弦，远程钢武器 |
| `sandevistan:arco_ciber` | Cyber Bow | 900 | 钻石级弓，远程战力溢价 |
| `sandevistan:besta_aco` | Steel Crossbow | 290 | 配方便宜但钢弩强于铁弩 |
| `sandevistan:besta_ciber` | Cyber Crossbow | 1000 | 钻石级弩，模块槽溢价 |
| `sandevistan:tridente_aco` | Steel Trident | 1000 | 钢三叉戟战力高于钢剑 |
| `sandevistan:tridente_ciber` | Cyber Trident | 1600 | 钻石级三叉戟，强力近战 |
| `sandevistan:maca_aco` | Steel Mace | 900 | 锤类重武器，钢制溢价 |
| `sandevistan:maca_ciber` | Cyber Mace | 1500 | 钻石级锤，高爆发武器 |
| `sandevistan:flecha_aco` | Steel Arrow | 60 | 四支产出摊薄钢锭成本 |
| `sandevistan:espada_titanio` | Titanium Sword | 700 | 钛锭稀有，介于钢钻之间 |
| `sandevistan:picareta_titanio` | Titanium Pickaxe | 1000 | 钛镐强于钢镐弱于赛博 |
| `sandevistan:machado_titanio` | Titanium Axe | 1000 | 同镐三钛锭配方 |
| `sandevistan:pa_titanio` | Titanium Shovel | 350 | 单钛锭铲，介于档位 |
| `sandevistan:enxada_titanio` | Titanium Hoe | 700 | 双钛锭锄，介于档位 |
| `sandevistan:sinal_de_alerta` | Alert Signal | 100 | mod独有功能道具，基准加调整 |

