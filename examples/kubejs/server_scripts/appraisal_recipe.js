// 整合包演示脚本：覆盖一条配方，删除一条配方。
// 覆盖时不写 integrations 字段，联动就不会再往这份配方里补矿石。

ServerEvents.recipes(event => {
  /*
  // 顶掉地狱岩配方，追加骨块
  event.remove({ id: 'appraisal:netherrack' })
  event.custom({
    type: 'appraisal:appraisal',
    input: '#appraisal:hosts/netherrack',
    outputs: [
      { result: { type: 'block', id: 'minecraft:magma_block' }, probability: 50 },
      { result: { type: 'block', id: 'minecraft:glowstone' }, probability: 50 },
      { result: { type: 'block', id: 'minecraft:bone_block' }, probability: 25, min_level: 1 },
      { result: { type: 'block', id: 'minecraft:nether_quartz_ore' }, probability: 40, min_level: 2 },
      { result: { type: 'block', id: 'minecraft:nether_gold_ore' }, probability: 40, min_level: 2 },
      { result: { type: 'block', id: 'minecraft:ancient_debris' }, probability: 8, min_level: 5 },
      { result: { type: 'block', id: 'minecraft:nether_star' }, probability: 1, min_level: 6 }
    ],
    duration: 20,
    energy: 800,
    min_level: 1,
    modes: ['direct', 'advanced']
  }).id('appraisal:netherrack')

  // 删除末地石配方
  event.remove({ id: 'appraisal:end_stone' })
  */

  // 树叶筛选木棍，鉴定等级一
  event.custom({
    type: 'appraisal:appraisal',
    input: '#minecraft:leaves',
    outputs: [
      { result: { type: 'item', id: 'minecraft:stick' }, probability: 100, min_level: 1 }
    ],
    duration: 20,
    energy: 100,
    min_level: 1,
    modes: ['direct', 'advanced']
  }).id('appraisal:leaves_to_stick')

  // 原木分解：树叶、木棍、去皮橡木原木，水暂时用水桶占位
  event.custom({
    type: 'appraisal:appraisal',
    input: '#minecraft:logs',
    outputs: [
      { result: { type: 'block', id: 'minecraft:oak_leaves' }, probability: 100 },
      { result: { type: 'item', id: 'minecraft:stick' }, probability: 100 },
      { result: { type: 'block', id: 'minecraft:stripped_oak_log' }, probability: 100, min_level: 1 }
    ],
    duration: 20,
    energy: 100,
    min_level: 0,
    modes: ['direct', 'advanced']
  }).id('appraisal:log_to_resources')
})
