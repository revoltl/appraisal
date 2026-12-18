# 调整机器、工具和分享塔参数

[整合包作者指南](README.md) / 通用配置

首次启动后，在实例根目录打开 `config/appraisal-common.toml`。这是 NeoForge 的 COMMON 配置。发布整合包时让客户端和服务端使用相同的文件。修改前先停止游戏或服务端，备份原文件，编辑已有键并重启。`/reload` 用于重载数据包，不能代替这里的重启验证。

## 如何为四条并行配方设置输入功率

假设每条配方耗能 800 FE、时长 20 刻，平均基础需求为 40 FE/t。四条一起运行时，未计插件的基础需求就是 160 FE/t。并行插件还会增加能耗，速度插件会缩短时长。请用机器界面显示的合计需求选择传输上限，同时检查上游供电与管道。

下面是一组调试值。将对应的行改成这些值即可，不要把同名键重复追加到文件末尾。

```toml
machineEnergyCapacity = 40000
machineEnergyTransfer = 1024
modelTrainerEnergyTransfer = 512
modelTrainerTrainingTime = 1200
maxSharingTowersPerChunk = 1
```

重启后，新放一台不带插件、没有区块分享加成的鉴定机。检查容量是否为 40000 FE、基础传输是否为 1024 FE/t。训练机的基础时长应变为 1200 刻，正常速度下约 60 秒。

- 增大储量只能延长缓冲时间。持续缺电时要提高实际供电和传输能力，或降低配方 `energy`。
- 若只想调整某一种方块的加工成本，在[鉴定配方](kubejs-appraisal.md)中修改 `energy` 和 `duration`。两者分别是每次加工的总 FE 和基础刻数。
- 升级模组通常会保留已有配置。例如旧包里写入的 `machineEnergyTransfer = 200` 仍是有效值。要采用新版默认值，请直接改为 `256`。

## 全部 21 个配置键

除布尔值外均为整数，取值范围含两端。FE 是能量，FE/t 是每刻的速率，mB 是流体体积。以下均为插件加成前的值。

### 工具

| 键 | 默认值 | 取值范围 | 作用 |
| --- | ---: | --- | --- |
| `durabilityCost` | 1 | 0–64 | 放大镜成功鉴定一次的耐久消耗，0 为不消耗 |
| `scannerCapacity` | 100000 | 1000–10000000 | 电动扫描仪基础电容，FE |
| `allowBlockEntities` | false | `true` 或 `false` | 是否允许手持工具鉴定带方块实体的目标。开启前请测试容器内容的处理 |

### 鉴定机和模型训练机

| 键 | 默认值 | 范围 | 作用 |
| --- | ---: | --- | --- |
| `machineLevel` | 2 | 0–1024 | 新鉴定机的基础等级 |
| `machineEnergyCapacity` | 10000 | 1000–10000000 | 鉴定机电容，FE |
| `machineEnergyTransfer` | 256 | 10–1000000 | 鉴定机传输，FE/t |
| `modelTrainerLevel` | 2 | 0–1024 | 模型训练机基础等级 |
| `modelTrainerEnergyCapacity` | 10000 | 1000–10000000 | 训练机电容，FE |
| `modelTrainerEnergyTransfer` | 256 | 10–1000000 | 训练机传输，FE/t |
| `modelTrainerTrainingTime` | 6000 | 20–1000000 | 每次训练的基础时长，刻 |

**修改等级后，旧鉴定机可能仍显示原值。** 鉴定机把 `machineLevel` 保存在方块实体中。请用新放置的机器验证。模型训练机则直接读取 `modelTrainerLevel`。两者还会叠加已学习的等级和生效的插件等级。

### 插件盒、分享塔与冷却液

| 键 | 默认值 | 范围 | 作用 |
| --- | ---: | --- | --- |
| `pluginBoxCapacity` | 100000 | 1000–10000000 | 插件盒电容，FE |
| `pluginBoxTransfer` | 256 | 10–1000000 | 插件盒传输，FE/t |
| `maxSharingTowersPerChunk` | 1 | -1–2147483647 | 同一区块允许工作的分享塔数量 |
| `coolantInterval` | 20 | 1–1200 | 冷却液消耗间隔，刻 |

分享塔上限为 `0` 时禁用分享，`-1` 表示不限数量。正数上限被超过时，该区块的分享塔全部停机。只想限制某一类插件时，使用[分享黑名单](tags.md)。

### 发电机

| 键 | 默认值 | 范围 | 作用 |
| --- | ---: | --- | --- |
| `decayGeneratorCapacity` | 100000 | 1000–10000000 | 衰变发电机电容，FE |
| `decayGeneratorTransfer` | 256 | 10–1000000 | 衰变发电机传输，FE/t |
| `decayGeneratorGeneration` | 128 | 0–1000000 | 衰变基础发电量，FE/t |
| `lavaGeneratorCapacity` | 100000 | 1000–10000000 | 熔岩发电机电容，FE |
| `lavaGeneratorTransfer` | 256 | 10–1000000 | 熔岩发电机传输，FE/t |
| `lavaGeneratorGeneration` | 128 | 0–1000000 | 熔岩基础发电量，FE/t |
| `lavaGeneratorStoneMb` | 200 | 1–10000 | 每块石头对应的基础冷却液用量，mB |

发电量受发电机效率加成影响，传输速度限制能量流动。熔岩发电机按实际消耗的冷却液累积造石进度，造石门槛还会除以[冷却液效率](kubejs-machines.md)并向上取整。

[核对当前版本的配置定义](../src/main/java/com/ruivo/appraisal/AppraisalConfig.java)
