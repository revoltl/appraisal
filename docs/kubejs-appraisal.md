# 用 KubeJS 新增、覆盖和删除鉴定配方

[整合包作者指南](README.md) / 鉴定配方

以下示例适用于 Minecraft 1.21.1、NeoForge、Appraisal 0.1.6 和 KubeJS 2101。每个代码块都能单独保存到 `kubejs/server_scripts/` 下的一个 UTF-8 编码的 `.js` 文件。文件名可以自定，配方 ID 要保持唯一。

## 先做一条能看出效果的配方

新建 `appraisal_leaves.js`。这里的 `mypack` 是自定义命名空间，可以替换成整合包自己的小写 ID。

```js
ServerEvents.recipes(event => {
  event.custom({
    type: 'appraisal:appraisal',
    input: '#minecraft:leaves',
    outputs: [
      { result: { type: 'item', id: 'minecraft:stick' }, probability: 100 }
    ],
    min_level: 1,
    duration: 20,
    energy: 100,
    modes: ['direct', 'advanced']
  }).id('mypack:leaves_to_stick')
})
```

执行 `/reload` 后，用有效鉴定等级至少为 1 的工具对橡树树叶右键。树叶应消失并掉落木棍。把一块树叶放入同等级的鉴定机，供足电且不装插件时，20 刻后应得到一根木棍，共消耗 100 FE。两种方式都能用，说明输入、等级和模式都正确。

## 让工具与机器产生不同收益

新建 `appraisal_logs.js`。这个示例接受所有原木，产物固定为橡树系列。想保留木种时，按木种分别写配方，并将输入改成具体方块 ID。

```js
ServerEvents.recipes(event => {
  event.custom({
    type: 'appraisal:appraisal',
    input: '#minecraft:logs',
    outputs: [
      { result: { type: 'block', id: 'minecraft:oak_leaves' }, probability: 100 },
      { result: { type: 'item', id: 'minecraft:stick' }, probability: 100 },
      { result: { type: 'block', id: 'minecraft:stripped_oak_log' },
        probability: 100, min_level: 1 }
    ],
    duration: 20,
    energy: 100
  }).id('mypack:log_to_resources')
})
```

在没有模型和概率加成时，先按等级筛选产物，再按模式结算。

| 有效等级 | 直接鉴定（放大镜、电动扫描仪） | 进阶鉴定（鉴定机） |
| --- | --- | --- |
| 0 | 树叶和木棍各有 50% 机会，抽中一种 | 树叶和木棍各一份 |
| 1 及以上 | 三种产物各占 1/3，只抽一种 | 三种产物各一份 |

直接鉴定时，`block` 会把目标替换成对应方块，`item` 会移除目标并掉落物品。鉴定机把两者都存成物品。直接鉴定用 `probability` 作相对权重，进阶鉴定对每一项独立结算。例如 `250` 在进阶鉴定中保底两份，另有 50% 概率再得一份。

## 覆盖下界岩，并删除末地石

下例是一次完整的配方替换。它添加骨块，把远古残骸的值改为 8，并关闭这份配方的自动补矿。下界岩的默认输入标签还包含玄武岩和黑石。只想改下界岩本身时，可以用[方块标签拆分输入](tags.md)。

```js
ServerEvents.recipes(event => {
  event.remove({ id: 'appraisal:netherrack' })
  event.custom({
    type: 'appraisal:appraisal',
    input: '#appraisal:hosts/netherrack',
    outputs: [
      { result: { type: 'block', id: 'minecraft:magma_block' }, probability: 50 },
      { result: { type: 'block', id: 'minecraft:glowstone' }, probability: 50 },
      { result: { type: 'block', id: 'minecraft:bone_block' }, probability: 25 },
      { result: { type: 'block', id: 'minecraft:nether_quartz_ore' },
        probability: 40, min_level: 2 },
      { result: { type: 'block', id: 'minecraft:nether_gold_ore' },
        probability: 40, min_level: 2 },
      { result: { type: 'block', id: 'minecraft:ancient_debris' },
        probability: 8, min_level: 5 },
      { result: { type: 'item', id: 'minecraft:nether_star' },
        probability: 1, min_level: 6 }
    ],
    duration: 20,
    energy: 800,
    min_level: 1,
    integrations: []
  }).id('appraisal:netherrack')

  event.remove({ id: 'appraisal:end_stone' })
})
```

检查 JEI 中下界岩的产物列表，应有骨块且没有额外的联动矿石。末地石的默认鉴定配方应消失。只想删除末地石时，保留最后一条 `event.remove` 和外层事件即可。不要同时启用[末地石联动示例](ore-integrations.md)，两段代码会修改同一个 ID。

## 字段速查

| 字段 | 缺省值 | 写法和作用 |
| --- | --- | --- |
| `type` | 必填 | 固定为 `appraisal:appraisal`。`.id(...)` 单独指定这条配方的 ID |
| `input` | 必填 | 方块 ID 或带 `#` 的方块标签，例如 `minecraft:stone` |
| `outputs` | 必填 | 至少一项，每项都要有 `result` 和非负的 `probability` |
| `result.type`、`result.id` | 必填 | `item` 或 `block`，ID 必须是已注册物品。`block` 使用有物品形式的方块 |
| 配方 `min_level` | 0 | 非负整数，决定输入的最低鉴定等级 |
| 产物 `min_level` | 继承配方等级 | 手填的是绝对等级。配方要求 2 级、某项再加 1 级时，该项填 3 |
| `duration` | 20 | 基础加工刻数，建议至少为 1。正常速度下 20 刻约 1 秒 |
| `energy` | 0 | 单次基础总耗能，单位 FE。扫描仪也读取此值。放大镜消耗耐久 |
| `modes` | 两种都开 | 只允许机器时写 `['advanced']`，只允许手持工具时写 `['direct']`。数组不能为空 |
| `integrations` | `[]` | 允许追加产物的内置联动 ID。见[矿石联动表](ore-integrations.md) |

同一输入在同一模式下只采用第一条匹配的配方。用独立 ID 新增一条石头配方，无法保证它会覆盖默认配方。请先按 ID 删除旧配方，或把输入标签拆开。

[查看四份默认配方所在目录](../src/main/resources/data/appraisal/recipe/)
