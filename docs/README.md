# Appraisal 整合包作者指南

适用于 Minecraft 1.20.1、Forge、Appraisal 0.1.6。脚本示例使用 KubeJS 2001。改机器基础值只需要通用配置文件。改配方或标签可以选择 KubeJS，也可以使用原生数据包。

## 按目标查找

| 想做的事 | 先看这里 | 修改位置 |
| --- | --- | --- |
| 新增方块鉴定，区分手持和机器概率，覆盖或删除默认配方 | [鉴定配方](kubejs-appraisal.md) | `kubejs/server_scripts/*.js` |
| 选择哪些模组补矿，单独调整某种矿石的概率和等级 | [矿石联动表](ore-integrations.md) | 鉴定配方的 `integrations` 和 `outputs` |
| 添加冷却液、调整水的效率、让铀锭衰变并回收 | [机器配方](kubejs-machines.md) | `kubejs/server_scripts/*.js` |
| 让额外方块复用石头产物，限制无限可能或插件分享 | [标签与黑名单](tags.md) | KubeJS 标签事件或数据包 |
| 调整基础等级、能耗相关参数、发电、传输、训练时间和分享塔上限 | [通用配置的 21 个键](configuration.md) | `config/appraisal-common.toml` |

## 第一次改配方

1. 在测试实例中安装 KubeJS 及其依赖并启动一次。多人服请在服务端实例操作。
2. 打开[树叶变木棍的示例](kubejs-appraisal.md)，只复制第一个代码块的内容到 `kubejs/server_scripts/appraisal_leaves.js`。不要复制 Markdown 围栏，也不要把文件保存成 `.js.txt`。
3. 在有权限的游戏中执行 `/reload`，或在服务端控制台执行 `reload`。先看 `logs/kubejs/server.log` 是否加载了文件，再在 `logs/latest.log` 搜索配方 ID 和解析错误。
4. 用至少 1 级的工具鉴定一块树叶，再用鉴定机加工一块。确认结果后再加入其余脚本。要撤销示例，把对应脚本移出 `server_scripts` 目录并再次重载。

示例可按需选取。两个示例会修改 `appraisal:end_stone`，请在[删除末地石配方](kubejs-appraisal.md)和[重写末地石联动](ore-integrations.md)之间选择一种。需要保留内置内容时，先从原始 JSON 复制要保留的字段。

## 只使用数据包

在 Minecraft 1.20.1 中，配方路径为 `data/<命名空间>/recipes/<名称>.json`。例如，在现有数据包中保存下面的文件为 `data/mypack/recipes/leaves_to_stick.json`，就能得到与第一个 KubeJS 示例相同的配方。两种方式只需使用一种。

```json
{
  "type": "appraisal:appraisal",
  "input": "#minecraft:leaves",
  "outputs": [
    { "result": { "type": "item", "id": "minecraft:stick" }, "probability": 100 }
  ],
  "min_level": 1,
  "duration": 20,
  "energy": 100,
  "modes": ["direct", "advanced"]
}
```

覆盖默认配方时，在优先级更高的数据包中使用与原文件完全相同的命名空间和相对路径。例如 `data/appraisal/recipes/stone.json` 对应 `appraisal:stone`。JSON 需要双引号，不能带 JavaScript 注释、尾逗号或 `ServerEvents.recipes` 外壳。

## 出现问题时

| 现象 | 优先检查 |
| --- | --- |
| 脚本已加载，JEI 里仍找不到配方 | 查看游戏日志里的配方解析错误。核对物品 ID、模组是否安装、标签是否为空，以及是否有其他脚本再次删除该 ID |
| JEI 能看到，机器不收输入 | 确认输入是有物品形式的方块，`modes` 包含 `advanced`。检查相同方块是否命中多条配方 |
| 鉴定结果缺少某种矿 | 核对有效等级、`integrations`、同矿标签去重和模型抑制设置 |
| 配置改了但数值没变化 | 检查实例路径、是否重启、旧机器保存的等级、本机插件和区块分享 |
| 老整合包迁移后配方重复 | 检查原来复制到实例的 `appraisal_recipe.js`、`appraisal_coolant.js`、`appraisal_decay.js` 和 `appraisal_neutron_guide.js`。先合并规则再启用新脚本 |

[默认配方](../src/main/resources/data/appraisal/recipes/)　[默认标签](../src/main/resources/data/appraisal/tags/)　[返回项目首页](../README.zh_cn.md)
