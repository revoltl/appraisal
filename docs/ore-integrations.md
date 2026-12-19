# 矿石联动与整合包覆盖

[整合包作者指南](README.md) / 矿石联动

默认鉴定配方只有四条。每条配方的 `integrations` 数组单独控制哪些内置联动可以追加产物。只装联动模组不会额外生成配方。直接鉴定、进阶鉴定、模型训练和 JEI 共用增补后的产物表。

| 配方 ID | 输入 | 默认等级 | Allthemodium 产物 | 所需鉴定等级 |
| --- | --- | ---: | --- | ---: |
| `appraisal:stone` | `#appraisal:hosts/stone` | 0 | `allthemodium_ore` | 3 |
| `appraisal:deepslate` | `#appraisal:hosts/deepslate` | 1 | `allthemodium_slate_ore` | 4 |
| `appraisal:netherrack` | `#appraisal:hosts/netherrack` | 1 | `vibranium_ore` | 5 |
| `appraisal:end_stone` | `minecraft:end_stone` | 2 | `unobtainium_ore` | 7 |

[查看各母岩的产物等级、权重与混装示例](ore-balance.md)

## 覆盖方式

- 删除一条配方时，联动不会补回它。重写配方时省略 `integrations` 或写 `[]`，就只会出现手写产物。
- 保留某些联动时，把对应的模组 ID 写入数组。原有联动详见[默认配方目录](../src/main/resources/data/appraisal/recipe)。未安装的模组和未注册的物品会跳过。
- 去重只作用于自动追加的候选。即使 `alltheores:tin_ore` 和 `mekanism:tin_ore` 共享 `forge:ores/tin`，在同一份 `outputs` 中显式写入两者也会各自保留等级和概率。之后联动不会再补入同标签的锡矿。手写产物优先，其次按代码注册顺序选择，All The Ores 优先于其余内置联动。数组的排列不改变优先级。Extreme Reactors 的黄铀矿也带有 `forge:ores/uranium`，与 ATO 同时安装时通常只看到 ATO 铀矿。
- 联动矿石的等级为配方 `min_level` 加实际镐等级差。木、石、铁、钻石、下界合金分别加 0、0、1、2、3。振金矿和难得素矿分别加 4、5。常规矿石读取加载后的方块工具标签，多个要求同时生效时取最高值。手写产物的 `min_level` 是绝对等级，省略时与配方同级。
- `probability` 在直接鉴定中是相对权重，在进阶鉴定中是独立百分比。石头和深板岩中的全钛合金矿分别为 1 和 1.5，振金矿为 0.75，难得素矿为 0.5。可以手写同 ID 产物覆盖等级和概率。

将以下 KubeJS 示例保存为 `kubejs/server_scripts/appraisal_end.js`。需要安装 Allthemodium，另装龙之进化才会补入末地龙尘矿。不要同时启用[删除末地石的示例](kubejs-appraisal.md)。它重写末地石配方，手动指定难得素的等级与概率，同时保留龙之进化的末地矿石。未列出的默认产物也会一起被移除。

```js
ServerEvents.recipes(event => {
  event.remove({ id: 'appraisal:end_stone' })
  event.custom({
    type: 'appraisal:appraisal',
    input: 'minecraft:end_stone',
    min_level: 2,
    duration: 20,
    energy: 800,
    integrations: ['allthemodium', 'draconicevolution'],
    outputs: [
      { result: { type: 'block', id: 'minecraft:obsidian' }, probability: 20 },
      { result: { type: 'block', id: 'allthemodium:unobtainium_ore' }, probability: 0.25, min_level: 8 }
    ]
  }).id('appraisal:end_stone')
})
```

执行 `/reload` 后检查 JEI。两种模组都在时，应只有黑曜石、8 级难得素矿和末地龙尘矿三项。

## 新增联动表

| 联动 ID | 石头 | 深板岩 | 下界岩 | 末地石 |
| --- | --- | --- | --- | --- |
| [`allthemodium`](../src/main/java/com/ruivo/appraisal/compat/allthemodium/AllTheModiumIntegration.java) | Allthemodium | Allthemodium | Vibranium | Unobtainium |
| [`biggerreactors`](../src/main/java/com/ruivo/appraisal/compat/biggerreactors/BiggerReactorsIntegration.java) | Uranium | Uranium | — | — |
| [`thermal`](../src/main/java/com/ruivo/appraisal/compat/thermal/ThermalIntegration.java) | 磷灰石、朱砂、硝石、硫等 | 对应深层矿石 | — | — |
| [`bigreactors`](../src/main/java/com/ruivo/appraisal/compat/bigreactors/BigReactorsIntegration.java) | Yellorite | Yellorite | Benitoite | Anglesite |
| [`draconicevolution`](../src/main/java/com/ruivo/appraisal/compat/draconicevolution/DraconicEvolutionIntegration.java) | Draconium | Draconium | Draconium | Draconium |
| [`oritech`](../src/main/java/com/ruivo/appraisal/compat/oritech/OritechIntegration.java) | 镍 | 镍、铂、铀 | — | 铂 |
| [`railcraft`](../src/main/java/com/ruivo/appraisal/compat/railcraft/RailcraftIntegration.java) | 铅、镍、银、硫、锡、锌、硝石 | 铅、镍、银、硫、锡、锌 | Firestone | — |
| [`mekmm`](../src/main/java/com/ruivo/appraisal/compat/mekmm/MekMMIntegration.java) | 银 | 银 | — | — |
| [`xycraft_world`](../src/main/java/com/ruivo/appraisal/compat/xycraftworld/XyCraftWorldIntegration.java) | 铝、五色 Xychorium | 铝、五色 Xychorium | — | — |
| [`silentgear`](../src/main/java/com/ruivo/appraisal/compat/silentgear/SilentGearIntegration.java) | Bort | Bort | Crimson Iron | Azure Silver |
| [`forcecraft`](../src/main/java/com/ruivo/appraisal/compat/forcecraft/ForceCraftIntegration.java) | Power | Power | — | — |
| [`excessive_utilities`](../src/main/java/com/ruivo/appraisal/compat/excessiveutilities/ExcessiveUtilitiesIntegration.java) | 月石 | 月石 | — | — |
| [`forbidden_arcanus`](../src/main/java/com/ruivo/appraisal/compat/forbiddenarcanus/ForbiddenArcanusIntegration.java) | 奥术水晶、符文石、Stella Arcanum | 奥术水晶、符文深板岩、Stella Arcanum | — | — |
| [`occultism`](../src/main/java/com/ruivo/appraisal/compat/occultism/OccultismIntegration.java) | 银 | 银 | Iesnium | — |

点击表中联动 ID 可查看该模组的矿石 ID、默认概率和备用等级。[注册顺序](../src/main/java/com/ruivo/appraisal/compat/Integrations.java)决定同矿优先级。只选择对应母岩的矿石。Xychorium 的蓝、绿、红、亮、暗五种矿石分别掉落不同晶石，因此共享的 `forge:ores/xychorium` 标签不参与同矿去重。每色的默认权重均为 2，进阶鉴定时每色独立判定 2%。Silent Gems、其他维度专属母岩、晶芽和加工中间产物不参与默认联动。
