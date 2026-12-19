# 默认鉴定产物与概率

[矿石联动与整合包覆盖](ore-integrations.md) · 0.1.6

石头偏向煤、铜和基础工业金属，深板岩偏向红石、贵金属和钻石。下界岩更容易产出硫磺，末地石更容易产出铂和铱。默认值参考矿脉大小、生成次数、稀有度过滤、地层分布和材料用途。游戏运行时直接使用表中数值。

## 如何读表

- 直接鉴定从已解锁的产物中抽一份。基础概率等于该项权重除以所有已解锁项的权重之和。下表的直接概率按混装示例全解锁计算，保留三位小数。
- 进阶鉴定逐项独立判定。权重 0.75 表示每次有 0.75% 的概率产出一份。每轮期望份数为已解锁项的总权重除以 100，包含圆石等副产物。以下均不含插件、模型、库存限制或脚本修改。
- 以下混装数据仅供对照，来自原 1.21.1 分支，不代表 Forge 1.20.1 的实际产物池。原示例用 ATM10SKY 中的 22 个联动模组及相关依赖在独立服务端加载。等级按该环境的工具标签计算。仅本体列保留四张默认配方手写的产物。
- “去重”表示本次混装未追加该候选，切换联动来源后可能出现。Powah 的贫矿和富矿与普通矿共享去重标签。Iron 的法术与魔法书没有加入这次运行，标记为“未加载”。标有 * 的等级按代码中的备用值计算。

## 不同等级的进阶鉴定期望份数

| 母岩 | 鉴定等级 | 仅本体 | 本体与 All The Ores | 混装示例 | 混装候选数 |
|---|---:|---:|---:|---:|---:|
| 石头 | 0 | 1.79 | 2.48 | 3.365 | 32 |
| 石头 | 1 | 1.97 | 2.96 | 4.145 | 48 |
| 石头 | 2 | 1.97 | 3.07 | 4.29 | 53 |
| 石头 | 3 | 1.97 | 3.07 | 4.3 | 54 |
| 深板岩 | 1 | 1.62 | 2.28 | 2.88 | 28 |
| 深板岩 | 2 | 2.01 | 3.07 | 4.01 | 43 |
| 深板岩 | 3 | 2.01 | 3.23 | 4.23 | 48 |
| 深板岩 | 4 | 2.01 | 3.23 | 4.245 | 49 |
| 下界岩 | 1 | 1.5 | 1.97 | 2.1375 | 17 |
| 下界岩 | 2 | 1.5 | 2.37 | 2.8275 | 26 |
| 下界岩 | 3 | 1.51 | 2.485 | 2.9625 | 31 |
| 下界岩 | 4 | 1.51 | 2.485 | 2.9625 | 31 |
| 下界岩 | 5 | 1.51 | 2.485 | 2.97 | 32 |
| 下界岩 | 6 | 1.52 | 2.495 | 2.98 | 33 |
| 末地石 | 2 | 0.2 | 0.65 | 0.77 | 12 |
| 末地石 | 3 | 0.3 | 1.05 | 1.38 | 21 |
| 末地石 | 4 | 0.3 | 1.21 | 1.54 | 24 |
| 末地石 | 5 | 0.3 | 1.21 | 1.6 | 25 |
| 末地石 | 6 | 0.31 | 1.22 | 1.61 | 26 |
| 末地石 | 7 | 0.31 | 1.22 | 1.615 | 27 |

## 石头

| 产物 ID | 等级 | 权重 | 进阶概率 | 混装直接概率 |
|---|---:|---:|---:|---:|
| `minecraft:cobblestone` | 0 | 100 | 100% | 23.256% |
| `minecraft:coal_ore` | 0 | 25 | 25% | 5.814% |
| `minecraft:copper_ore` | 0 | 22 | 22% | 5.116% |
| `minecraft:iron_ore` | 0 | 18 | 18% | 4.186% |
| `modern_industrialization:lignite_coal_ore` | 0 | 14 | 14% | 3.256% |
| `alltheores:aluminum_ore` | 0 | 12 | 12% | 2.791% |
| `alltheores:tin_ore` | 0 | 12 | 12% | 2.791% |
| `modern_industrialization:bauxite_ore` | 0 | 12 | 12% | 2.791% |
| `alltheores:zinc_ore` | 0 | 11 | 11% | 2.558% |
| `alltheores:salt_ore` | 0 | 10 | 10% | 2.326% |
| `mysticalagriculture:inferium_ore` | 0 | 10 | 10% | 2.326% |
| `alltheores:lead_ore` | 0 | 9 | 9% | 2.093% |
| `modern_industrialization:antimony_ore` | 0 | 9 | 9% | 2.093% |
| `minecraft:lapis_ore` | 0 | 8 | 8% | 1.860% |
| `modern_industrialization:quartz_ore` | 0 | 8 | 8% | 1.860% |
| `actuallyadditions:black_quartz_ore` | 0 | 7 | 7% | 1.628% |
| `alltheores:silver_ore` | 0 | 6 | 6% | 1.395% |
| `minecraft:amethyst_shard` | 0 | 6 | 6% | 1.395% |
| `railcraft:saltpeter_ore` | 0 | 6 | 6% | 1.395% |
| `modern_industrialization:titanium_ore` | 0 | 5 | 5% | 1.163% |
| `alltheores:peridot_ore` | 0 | 3 | 3% | 0.698% |
| `alltheores:ruby_ore` | 0 | 3 | 3% | 0.698% |
| `alltheores:sapphire_ore` | 0 | 3 | 3% | 0.698% |
| `modern_industrialization:tungsten_ore` | 0 | 3 | 3% | 0.698% |
| `excessive_utilities:moon_stone_ore` | 0 | 2 | 2% | 0.465% |
| `xycraft_world:xychorium_ore_stone_blue` | 0 | 2 | 2% | 0.465% |
| `xycraft_world:xychorium_ore_stone_dark` | 0 | 2 | 2% | 0.465% |
| `xycraft_world:xychorium_ore_stone_green` | 0 | 2 | 2% | 0.465% |
| `xycraft_world:xychorium_ore_stone_light` | 0 | 2 | 2% | 0.465% |
| `xycraft_world:xychorium_ore_stone_red` | 0 | 2 | 2% | 0.465% |
| `modern_industrialization:monazite_ore` | 0 | 1.5 | 1.5% | 0.349% |
| `draconicevolution:overworld_draconium_ore` | 0 | 1 | 1% | 0.233% |
| `alltheores:fluorite_ore` | 1 | 8 | 8% | 1.860% |
| `alltheores:nickel_ore` | 1 | 8 | 8% | 1.860% |
| `minecraft:redstone_ore` | 1 | 8 | 8% | 1.860% |
| `mysticalagriculture:prosperity_ore` | 1 | 8 | 8% | 1.860% |
| `ae2:certus_quartz_crystal` | 1 | 6 | 6% | 1.395% |
| `alltheores:cinnabar_ore` | 1 | 6 | 6% | 1.395% |
| `forcecraft:power_ore` | 1 | 6 | 6% | 1.395% |
| `minecraft:gold_ore` | 1 | 6 | 6% | 1.395% |
| `alltheores:sulfur_ore` | 1 | 4 | 4% | 0.930% |
| `alltheores:uranium_ore` | 1 | 4 | 4% | 0.930% |
| `powah:uraninite_ore` | 1 | 4 | 4% | 0.930% |
| `forbidden_arcanus:arcane_crystal_ore` | 1 | 2 | 2% | 0.465% |
| `minecraft:diamond_ore` | 1 | 2 | 2% | 0.465% |
| `minecraft:emerald_ore` | 1 | 2 | 2% | 0.465% |
| `rftoolsbase:dimensionalshard_overworld` | 1 | 2 | 2% | 0.465% |
| `silentgear:bort_ore` | 1 | 2 | 2% | 0.465% |
| `alltheores:osmium_ore` | 2 | 8 | 8% | 1.860% |
| `forbidden_arcanus:runic_stone` | 2 | 3 | 3% | 0.698% |
| `alltheores:platinum_ore` | 2 | 2 | 2% | 0.465% |
| `alltheores:iridium_ore` | 2 | 1 | 1% | 0.233% |
| `forbidden_arcanus:stella_arcanum` | 2 | 0.5 | 0.5% | 0.116% |
| `allthemodium:allthemodium_ore` | 3 | 1 | 1% | 0.233% |
| `immersiveengineering:ore_aluminum` | 0 | 12 | 12% | 去重 |
| `mekanism:tin_ore` | 0 | 12 | 12% | 去重 |
| `modern_industrialization:tin_ore` | 0 | 12 | 12% | 去重 |
| `railcraft:tin_ore` | 0 | 12 | 12% | 去重 |
| `xycraft_world:aluminum_ore_stone` | 0 | 12 | 12% | 去重 |
| `railcraft:zinc_ore` | 0 | 11 | 11% | 去重 |
| `modern_industrialization:salt_ore` | 0 | 10 | 10% | 去重 |
| `mekanism:lead_ore` | 0 | 9 | 9% | 去重 |
| `modern_industrialization:lead_ore` | 0 | 9 | 9% | 去重 |
| `railcraft:lead_ore` | 0 | 9 | 9% | 去重 |
| `railcraft:silver_ore` | 0 | 6 | 6% | 去重 |
| `create:zinc_ore` | 1 | 11 | 11% | 去重 |
| `immersiveengineering:ore_lead` | 1 | 9 | 9% | 去重 |
| `immersiveengineering:ore_nickel` | 1 | 8 | 8% | 去重 |
| `mekanism:fluorite_ore` | 1 | 8 | 8% | 去重 |
| `modern_industrialization:nickel_ore` | 1 | 8 | 8% | 去重 |
| `oritech:nickel_ore` | 1 | 8 | 8% | 去重 |
| `railcraft:nickel_ore` | 1 | 8 | 8% | 去重 |
| `immersiveengineering:ore_silver` | 1 | 6 | 6% | 去重 |
| `mekmm:silver_ore` | 1 | 6 | 6% | 去重 |
| `occultism:silver_ore` | 1 | 6 | 6% | 去重 |
| `powah:uraninite_ore_poor` | 1\* | 6 | 6% | 去重 |
| `bigreactors:yellorite_ore` | 1 | 4 | 4% | 去重 |
| `immersiveengineering:ore_uranium` | 1 | 4 | 4% | 去重 |
| `mekanism:uranium_ore` | 1 | 4 | 4% | 去重 |
| `modern_industrialization:uranium_ore` | 1 | 4 | 4% | 去重 |
| `railcraft:sulfur_ore` | 1 | 4 | 4% | 去重 |
| `powah:uraninite_ore_dense` | 1\* | 1 | 1% | 去重 |
| `mekanism:osmium_ore` | 2 | 8 | 8% | 去重 |
| `modern_industrialization:platinum_ore` | 2 | 2 | 2% | 去重 |
| `modern_industrialization:iridium_ore` | 2 | 1 | 1% | 去重 |
| `irons_spellbooks:mithril_ore` | 3\* | 2 | 2% | 未加载 |

## 深板岩

| 产物 ID | 等级 | 权重 | 进阶概率 | 混装直接概率 |
|---|---:|---:|---:|---:|
| `minecraft:cobbled_deepslate` | 1 | 100 | 100% | 23.557% |
| `minecraft:deepslate_iron_ore` | 1 | 20 | 20% | 4.711% |
| `minecraft:deepslate_copper_ore` | 1 | 12 | 12% | 2.827% |
| `minecraft:deepslate_lapis_ore` | 1 | 12 | 12% | 2.827% |
| `mysticalagriculture:deepslate_inferium_ore` | 1 | 12 | 12% | 2.827% |
| `alltheores:deepslate_lead_ore` | 1 | 11 | 11% | 2.591% |
| `alltheores:deepslate_aluminum_ore` | 1 | 10 | 10% | 2.356% |
| `alltheores:deepslate_tin_ore` | 1 | 10 | 10% | 2.356% |
| `minecraft:deepslate_coal_ore` | 1 | 10 | 10% | 2.356% |
| `modern_industrialization:deepslate_antimony_ore` | 1 | 10 | 10% | 2.356% |
| `modern_industrialization:deepslate_bauxite_ore` | 1 | 10 | 10% | 2.356% |
| `alltheores:deepslate_silver_ore` | 1 | 9 | 9% | 2.120% |
| `alltheores:deepslate_zinc_ore` | 1 | 8 | 8% | 1.885% |
| `minecraft:amethyst_shard` | 1 | 8 | 8% | 1.885% |
| `alltheores:deepslate_salt_ore` | 1 | 6 | 6% | 1.413% |
| `modern_industrialization:deepslate_lignite_coal_ore` | 1 | 6 | 6% | 1.413% |
| `modern_industrialization:deepslate_tungsten_ore` | 1 | 5 | 5% | 1.178% |
| `alltheores:deepslate_peridot_ore` | 1 | 4 | 4% | 0.942% |
| `alltheores:deepslate_ruby_ore` | 1 | 4 | 4% | 0.942% |
| `alltheores:deepslate_sapphire_ore` | 1 | 4 | 4% | 0.942% |
| `excessive_utilities:deepslate_moon_stone_ore` | 1 | 3 | 3% | 0.707% |
| `modern_industrialization:deepslate_monazite_ore` | 1 | 2.5 | 2.5% | 0.589% |
| `xycraft_world:xychorium_ore_deepslate_blue` | 1 | 2 | 2% | 0.471% |
| `xycraft_world:xychorium_ore_deepslate_dark` | 1 | 2 | 2% | 0.471% |
| `xycraft_world:xychorium_ore_deepslate_green` | 1 | 2 | 2% | 0.471% |
| `xycraft_world:xychorium_ore_deepslate_light` | 1 | 2 | 2% | 0.471% |
| `xycraft_world:xychorium_ore_deepslate_red` | 1 | 2 | 2% | 0.471% |
| `draconicevolution:deepslate_draconium_ore` | 1 | 1.5 | 1.5% | 0.353% |
| `minecraft:deepslate_redstone_ore` | 2 | 20 | 20% | 4.711% |
| `minecraft:deepslate_gold_ore` | 2 | 12 | 12% | 2.827% |
| `alltheores:deepslate_fluorite_ore` | 2 | 10 | 10% | 2.356% |
| `alltheores:deepslate_nickel_ore` | 2 | 10 | 10% | 2.356% |
| `alltheores:deepslate_cinnabar_ore` | 2 | 9 | 9% | 2.120% |
| `mysticalagriculture:deepslate_prosperity_ore` | 2 | 9 | 9% | 2.120% |
| `ae2:certus_quartz_crystal` | 2 | 8 | 8% | 1.885% |
| `alltheores:deepslate_uranium_ore` | 2 | 7 | 7% | 1.649% |
| `powah:deepslate_uraninite_ore` | 2 | 7 | 7% | 1.649% |
| `minecraft:deepslate_diamond_ore` | 2 | 6 | 6% | 1.413% |
| `alltheores:deepslate_sulfur_ore` | 2 | 4 | 4% | 0.942% |
| `forcecraft:deepslate_power_ore` | 2 | 4 | 4% | 0.942% |
| `forbidden_arcanus:deepslate_arcane_crystal_ore` | 2 | 3 | 3% | 0.707% |
| `silentgear:deepslate_bort_ore` | 2 | 3 | 3% | 0.707% |
| `minecraft:deepslate_emerald_ore` | 2 | 1 | 1% | 0.236% |
| `alltheores:deepslate_osmium_ore` | 3 | 10 | 10% | 2.356% |
| `forbidden_arcanus:runic_deepslate` | 3 | 5 | 5% | 1.178% |
| `alltheores:deepslate_platinum_ore` | 3 | 4 | 4% | 0.942% |
| `alltheores:deepslate_iridium_ore` | 3 | 2 | 2% | 0.471% |
| `forbidden_arcanus:stella_arcanum` | 3 | 1 | 1% | 0.236% |
| `allthemodium:allthemodium_slate_ore` | 4 | 1.5 | 1.5% | 0.353% |
| `mekanism:deepslate_lead_ore` | 1 | 11 | 11% | 去重 |
| `modern_industrialization:deepslate_lead_ore` | 1 | 11 | 11% | 去重 |
| `railcraft:deepslate_lead_ore` | 1 | 11 | 11% | 去重 |
| `immersiveengineering:deepslate_ore_aluminum` | 1 | 10 | 10% | 去重 |
| `mekanism:deepslate_tin_ore` | 1 | 10 | 10% | 去重 |
| `modern_industrialization:deepslate_tin_ore` | 1 | 10 | 10% | 去重 |
| `railcraft:deepslate_tin_ore` | 1 | 10 | 10% | 去重 |
| `xycraft_world:aluminum_ore_deepslate` | 1 | 10 | 10% | 去重 |
| `railcraft:deepslate_silver_ore` | 1 | 9 | 9% | 去重 |
| `railcraft:deepslate_zinc_ore` | 1 | 8 | 8% | 去重 |
| `modern_industrialization:deepslate_salt_ore` | 1 | 6 | 6% | 去重 |
| `immersiveengineering:deepslate_ore_lead` | 2 | 11 | 11% | 去重 |
| `immersiveengineering:deepslate_ore_nickel` | 2 | 10 | 10% | 去重 |
| `mekanism:deepslate_fluorite_ore` | 2 | 10 | 10% | 去重 |
| `modern_industrialization:deepslate_nickel_ore` | 2 | 10 | 10% | 去重 |
| `oritech:deepslate_nickel_ore` | 2 | 10 | 10% | 去重 |
| `railcraft:deepslate_nickel_ore` | 2 | 10 | 10% | 去重 |
| `immersiveengineering:deepslate_ore_silver` | 2 | 9 | 9% | 去重 |
| `mekmm:deepslate_silver_ore` | 2 | 9 | 9% | 去重 |
| `occultism:silver_ore_deepslate` | 2 | 9 | 9% | 去重 |
| `create:deepslate_zinc_ore` | 2 | 8 | 8% | 去重 |
| `bigreactors:deepslate_yellorite_ore` | 2 | 7 | 7% | 去重 |
| `immersiveengineering:deepslate_ore_uranium` | 2 | 7 | 7% | 去重 |
| `mekanism:deepslate_uranium_ore` | 2 | 7 | 7% | 去重 |
| `modern_industrialization:deepslate_uranium_ore` | 2 | 7 | 7% | 去重 |
| `oritech:deepslate_uranium_ore` | 2 | 7 | 7% | 去重 |
| `powah:deepslate_uraninite_ore_poor` | 2\* | 4 | 4% | 去重 |
| `railcraft:deepslate_sulfur_ore` | 2 | 4 | 4% | 去重 |
| `powah:deepslate_uraninite_ore_dense` | 2\* | 2 | 2% | 去重 |
| `mekanism:deepslate_osmium_ore` | 3 | 10 | 10% | 去重 |
| `oritech:deepslate_platinum_ore` | 3 | 4 | 4% | 去重 |
| `irons_spellbooks:deepslate_mithril_ore` | 4\* | 3 | 3% | 未加载 |

## 下界岩

| 产物 ID | 等级 | 权重 | 进阶概率 | 混装直接概率 |
|---|---:|---:|---:|---:|
| `minecraft:glowstone` | 1 | 50 | 50% | 16.779% |
| `minecraft:magma_block` | 1 | 50 | 50% | 16.779% |
| `minecraft:nether_quartz_ore` | 1 | 30 | 30% | 10.067% |
| `minecraft:nether_gold_ore` | 1 | 20 | 20% | 6.711% |
| `mysticalagradditions:nether_inferium_ore` | 1 | 9 | 9% | 3.020% |
| `alltheores:nether_aluminum_ore` | 1 | 8 | 8% | 2.685% |
| `alltheores:nether_lead_ore` | 1 | 7 | 7% | 2.349% |
| `alltheores:nether_zinc_ore` | 1 | 7 | 7% | 2.349% |
| `alltheores:nether_silver_ore` | 1 | 6 | 6% | 2.013% |
| `alltheores:nether_tin_ore` | 1 | 6 | 6% | 2.013% |
| `mysticalagriculture:soulium_ore` | 1 | 6 | 6% | 2.013% |
| `alltheores:nether_ruby_ore` | 1 | 5 | 5% | 1.678% |
| `alltheores:nether_salt_ore` | 1 | 4 | 4% | 1.342% |
| `alltheores:nether_peridot_ore` | 1 | 2 | 2% | 0.671% |
| `alltheores:nether_sapphire_ore` | 1 | 2 | 2% | 0.671% |
| `occultism:iesnium_ore` | 1 | 1 | 1% | 0.336% |
| `draconicevolution:nether_draconium_ore` | 1 | 0.75 | 0.75% | 0.252% |
| `alltheores:nether_sulfur_ore` | 2 | 12 | 12% | 4.027% |
| `silentgear:crimson_iron_ore` | 2 | 11 | 11% | 3.691% |
| `alltheores:nether_cinnabar_ore` | 2 | 10 | 10% | 3.356% |
| `alltheores:nether_nickel_ore` | 2 | 8 | 8% | 2.685% |
| `mysticalagradditions:nether_prosperity_ore` | 2 | 7 | 7% | 2.349% |
| `alltheores:nether_fluorite_ore` | 2 | 6 | 6% | 2.013% |
| `bigreactors:benitoite_ore` | 2 | 6 | 6% | 2.013% |
| `rftoolsbase:dimensionalshard_nether` | 2 | 5 | 5% | 1.678% |
| `alltheores:nether_uranium_ore` | 2 | 4 | 4% | 1.342% |
| `alltheores:nether_osmium_ore` | 3 | 6 | 6% | 2.013% |
| `alltheores:nether_platinum_ore` | 3 | 3 | 3% | 1.007% |
| `railcraft:firestone_ore` | 3 | 2 | 2% | 0.671% |
| `alltheores:nether_iridium_ore` | 3 | 1.5 | 1.5% | 0.503% |
| `minecraft:ancient_debris` | 3 | 1 | 1% | 0.336% |
| `allthemodium:vibranium_ore` | 5 | 0.75 | 0.75% | 0.252% |
| `minecraft:nether_star` | 6 | 1 | 1% | 0.336% |
| `irons_spellbooks:arcane_debris` | 3\* | 1 | 1% | 未加载 |

## 末地石

| 产物 ID | 等级 | 权重 | 进阶概率 | 混装直接概率 |
|---|---:|---:|---:|---:|
| `minecraft:obsidian` | 2 | 20 | 20% | 12.384% |
| `mysticalagradditions:end_inferium_ore` | 2 | 9 | 9% | 5.573% |
| `alltheores:end_silver_ore` | 2 | 8 | 8% | 4.954% |
| `alltheores:end_aluminum_ore` | 2 | 6 | 6% | 3.715% |
| `alltheores:end_lead_ore` | 2 | 6 | 6% | 3.715% |
| `alltheores:end_tin_ore` | 2 | 6 | 6% | 3.715% |
| `alltheores:end_sapphire_ore` | 2 | 5 | 5% | 3.096% |
| `alltheores:end_zinc_ore` | 2 | 5 | 5% | 3.096% |
| `alltheores:end_peridot_ore` | 2 | 3 | 3% | 1.858% |
| `alltheores:end_ruby_ore` | 2 | 3 | 3% | 1.858% |
| `alltheores:end_salt_ore` | 2 | 3 | 3% | 1.858% |
| `draconicevolution:end_draconium_ore` | 2 | 3 | 3% | 1.858% |
| `minecraft:chorus_flower` | 3 | 10 | 10% | 6.192% |
| `alltheores:end_fluorite_ore` | 3 | 8 | 8% | 4.954% |
| `alltheores:end_nickel_ore` | 3 | 8 | 8% | 4.954% |
| `rftoolsbase:dimensionalshard_end` | 3 | 8 | 8% | 4.954% |
| `mysticalagradditions:end_prosperity_ore` | 3 | 7 | 7% | 4.334% |
| `alltheores:end_uranium_ore` | 3 | 6 | 6% | 3.715% |
| `bigreactors:anglesite_ore` | 3 | 6 | 6% | 3.715% |
| `alltheores:end_cinnabar_ore` | 3 | 5 | 5% | 3.096% |
| `alltheores:end_sulfur_ore` | 3 | 3 | 3% | 1.858% |
| `alltheores:end_osmium_ore` | 4 | 8 | 8% | 4.954% |
| `alltheores:end_platinum_ore` | 4 | 5 | 5% | 3.096% |
| `alltheores:end_iridium_ore` | 4 | 3 | 3% | 1.858% |
| `silentgear:azure_silver_ore` | 5 | 6 | 6% | 3.715% |
| `minecraft:dragon_egg` | 6 | 1 | 1% | 0.619% |
| `allthemodium:unobtainium_ore` | 7 | 0.5 | 0.5% | 0.310% |
| `oritech:endstone_platinum_ore` | 4 | 5 | 5% | 去重 |
