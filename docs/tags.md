# 用标签调整输入和插件权限

[整合包作者指南](README.md) / 标签

以下代码放在 `kubejs/server_scripts/appraisal_tags.js` 中。方块鉴定的输入使用方块标签，插件和无限可能黑名单使用物品标签。即使两个标签的文字相同，游戏也会按注册表区分它们。

## 把黑石从下界岩中拆出来

默认下界岩配方的输入包括下界岩、玄武岩和黑石。以下示例只改变黑石，让它在鉴定机里产出燧石。其余两种方块仍然走原配方。这里也把滴水石块加入石头组，演示如何复用完整的石头产物池。

```js
ServerEvents.tags('block', event => {
  event.remove('appraisal:hosts/netherrack', 'minecraft:blackstone')
  event.add('appraisal:hosts/stone', 'minecraft:dripstone_block')
})

ServerEvents.recipes(event => {
  event.custom({
    type: 'appraisal:appraisal',
    input: 'minecraft:blackstone',
    outputs: [
      { result: { type: 'item', id: 'minecraft:flint' }, probability: 100 }
    ],
    min_level: 1,
    energy: 200,
    duration: 20,
    modes: ['advanced']
  }).id('mypack:blackstone_to_flint')
})
```

执行 `/reload` 后，1 级以上的鉴定机应能把黑石变成燧石，直接鉴定工具则不能使用这条机器专属配方。滴水石块沿用石头配方，包括已启用的矿物联动。

| 默认鉴定配方 | 方块标签 | 原有成员 |
| --- | --- | --- |
| 石头 | `appraisal:hosts/stone` | 石头、花岗岩、闪长岩、安山岩、凝灰岩、方解石 |
| 深板岩 | `appraisal:hosts/deepslate` | 深板岩 |
| 下界岩 | `appraisal:hosts/netherrack` | 下界岩、玄武岩、黑石 |
| 末地石 | 无 | 默认直接匹配 `minecraft:end_stone` |

若把某组的代表方块也从标签中移除，依赖它识别母岩的联动可能不会追加矿石。需要完全独立的产物池时，建议直接写[自定义鉴定配方](kubejs-appraisal.md)。

## 限制无限可能和区块分享

下面三行分别限制配方外产物、插件分享和默认中子引导原料。只保留需要的行即可。

```js
ServerEvents.tags('item', event => {
  event.add('appraisal:infinite_blacklist', 'minecraft:nether_star')
  event.add('appraisal:sharing_blacklist', 'appraisal:parallel_plugin')
  event.add('appraisal:neutron_guide_inputs', 'minecraft:carrot')
})
```

| 标签 | 改动后如何验证 |
| --- | --- |
| `appraisal:infinite_blacklist` | 在 JEI 的「无限插件黑名单」中查找下界之星。石头配方不能通过无限可能额外训练或生成它。下界岩配方明列的下界之星仍按原门槛解锁 |
| `appraisal:sharing_blacklist` | 在带分享塔的插件盒中装入并行插件。同区块鉴定机不能通过分享获得该线程，直接装入鉴定机仍然有效 |
| `appraisal:neutron_guide_inputs` | 胡萝卜和土豆共用默认中子引导配方。若已覆盖那条配方，检查其 `input` 是否仍引用这个标签 |

物品标签的限制范围不同。要彻底移除某个鉴定产物，还需要从显式配方和矿物联动中排除它。要禁止玩家制作某个插件，需另行删除其合成配方。鉴定模型插件本身不参与分享，电动扫描仪也不接收区块分享。

## 不安装 KubeJS 时

例如只想禁用并行插件分享，在数据包内新建 `data/appraisal/tags/items/sharing_blacklist.json`，内容如下。这个示例与前一段中的对应规则等效，选一种方式即可。

```json
{
  "replace": false,
  "values": ["appraisal:parallel_plugin"]
}
```

`replace: false` 会保留其他数据包追加的条目。1.20.1 的路径使用复数 `tags/items/` 和 `tags/blocks/`。[查看内置标签](../src/main/resources/data/appraisal/tags/)。
