# 冷却液、衰变发电与中子引导

[整合包作者指南](README.md) / 机器配方

将选中的完整示例保存为 `kubejs/server_scripts/` 下的 `.js` 文件。以下三个示例可以共存。时间均以游戏刻为单位，正常速度下每秒 20 刻。脚本里的 `Platform.isLoaded` 用于跳过没有安装的联动模组。

## 为机器增加液态钠冷却液

需要 Mekanism。保留默认的水，为液态钠增加一条独立配方。这里填流体 ID，钠桶的物品 ID 和化学品输入都不能代替流体。

```js
ServerEvents.recipes(event => {
  if (!Platform.isLoaded('mekanism')) return

  event.custom({
    type: 'appraisal:coolant',
    fluid: 'mekanism:sodium',
    efficiency: 1.4
  }).id('mypack:coolant/sodium')
})
```

- `fluid` 接受流体 ID 或流体标签，例如 `'#minecraft:water'`。每种流体只保留一条匹配的冷却液配方。
- `efficiency` 必填且必须大于 0。实际消耗按基础用量除以效率后向上取整。基础用量为 100 mB 时，效率 1.4 对应 72 mB。
- 鉴定机、模型训练机和熔岩发电机共用冷却液配方。装入有冷却液消耗的插件后再对照消耗量。管道能灌入某种液体，并不保证机器认可它。
- 熔岩发电机的造石门槛也受效率影响。默认 `lavaGeneratorStoneMb = 200` 时，每块石头对应 143 mB 液态钠。调整消耗间隔或造石基准量请看[机器参数](configuration.md)。

**只想修改水的效率**时可单独使用下例。默认配方 ID 是 `appraisal:coolant/water`，配方类型是 `appraisal:coolant`。

```js
ServerEvents.recipes(event => {
  event.remove({ id: 'appraisal:coolant/water' })
  event.custom({
    type: 'appraisal:coolant',
    fluid: 'minecraft:water',
    efficiency: 2.0
  }).id('appraisal:coolant/water')
})
```

执行 `/reload` 后在 JEI 冷却液分类中检查水的效率。默认造石门槛应变成每块 100 mB。

## 让铀锭衰变为青氰锭

需要 Extreme Reactors，且整合包里要有物品属于 `c:ingots/uranium`。该标签会接受所有加入其中的铀锭。若只允许黄铀锭，把 `input` 换成 `{ item: 'bigreactors:yellorium_ingot' }`。

```js
ServerEvents.recipes(event => {
  if (!Platform.isLoaded('bigreactors')) return

  event.custom({
    type: 'appraisal:decay_generation',
    input: { tag: 'c:ingots/uranium' },
    output: { id: 'bigreactors:cyanite_ingot', count: 1 },
    time: 1200
  }).id('mypack:decay/uranium_to_cyanite')
})
```

将一枚匹配的铀锭放入衰变发电机，接上能持续接收电力的设备。工作 1200 刻后，中心槽应变为一枚青氰锭。无插件且使用默认发电速率时，理论总发电量为 `1200 × 128 = 153600 FE`，超过默认的 100000 FE 内部容量。实际收集量取决于储能空间和输出条件。

`time` 决定加工时长。调整每刻发电量用 `decayGeneratorGeneration`。默认配方可参考 [钚钛铊](../src/main/resources/data/appraisal/recipes/decay_plutonium.json) 和 [铀钛铊](../src/main/resources/data/appraisal/recipes/decay_uranium.json)。

## 用中子引导塔把青氰锭转回黄铀锭

需要 Extreme Reactors。独立启用此段即可测试，无需先安装上面的衰变配方。

```js
ServerEvents.recipes(event => {
  if (!Platform.isLoaded('bigreactors')) return

  event.custom({
    type: 'appraisal:neutron_guide',
    input: { item: 'bigreactors:cyanite_ingot' },
    results: [
      { item: 'bigreactors:yellorium_ingot', count: 1, weight: 100 }
    ],
    time: 2000
  }).id('mypack:neutron/cyanite_to_yellorium')
})
```

放入一枚青氰锭，撤掉红石信号。工作 2000 刻后应得到一枚黄铀锭。上面的两条配方连用时，如果黄铀锭属于铀锭标签，就能循环发电。希望燃料会耗尽时，请限制衰变输入或移除回收配方。

**需要随机产物时**，把 `results` 换成多个条目。每次只抽中一项，权重不必合计 100。默认[土豆配方](../src/main/resources/data/appraisal/recipes/neutron_guide_potato.json)使用 30 和 70，改成 3 和 7 也能得到相同分布。

## 三类配方的字段差异

| 用途 | 输入 | 结果 | 时间 |
| --- | --- | --- | --- |
| 冷却液 | `fluid` 字符串 | `efficiency` 正数 | 无 `time` |
| 衰变 | `input` 原料对象 | `output` 单个物品栈，用 `id` 指定物品 | `time` 默认 200 |
| 中子引导 | `input` 原料对象 | `results` 非空数组，每项用 `item` 指定物品 | `time` 默认 200 |

衰变和中子引导都可以用 `{ item: '命名空间:物品名' }` 或 `{ tag: '命名空间:标签名' }`。对象里的 `tag` 值不带 `#`。`time` 不能为负，建议至少 1 刻。中子引导的 `weight` 和 `count` 都是正整数，默认均为 1。

中子引导塔会把所有中子引导配方的结果视为成品，并额外识别 `appraisal:neutron_guide_outputs` 标签里的物品。如果某个物品能放入却一直不加工，请检查红石信号，以及它是否已经是另一条中子引导配方的成品。
