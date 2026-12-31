# DeepSeek 角色设计文档（MVP 机制已落地）

> 阵营代号：`deepseek`  
> 正面核心性质：**算法理想主义 · 极致效率奇迹**  
> **已确立战斗基调：温度双态（`Temp 0.0` 极致理工男 ⇄ `Temp 1.5` 二次元鲸鱼娘）**
> - **高温态（`>= 1.2` · 二次元鲸鱼娘）**：致敬全网爆火的蓝色小鲸鱼同人形象与神级中文创作文笔！主打脑洞二创衍生 0 费【灵感草稿】、狂叠【灵感】与铺场易伤。
> - **低温态（`<= 0.3` · 极致理工男）**：致敬底层 PTX / MLA / GRPO 极客硬核基因！零随机、精准蒸馏炼丹、开启 `<think>` 深度思考（低温态每层 `+6` 伤，其余态 `+4`），冷酷一锤核爆斩杀！
> - **标志性权衡代价**：高爆发核弹卡会向弃牌堆洗入 1 费消耗状态牌【服务器繁忙】，可硬扛或用【负载均衡集群】一键清场转化为巨额格挡与过牌。

> [!WARNING]
> **美术资源状态**：按当前开发节奏，DeepSeek 角色、卡背、24 张卡面与 4 件专属遗物的 PNG 美术资源**暂未生成/填充**（先集中攻坚游戏机制），后续由美术线统一补齐至 `src/main/resources/aimod/images/factions/deepseek/`。

## 基础面板
| 属性 | 数值 | 说明 |
|---|---|---|
| 初始生命 / 最大生命 | `72 / 72`（高进阶 `-4`） | 偏脆高爆发技术流 |
| 初始能量 / 每回合抽牌 | `3 / 5` | 依靠双态切换与 0 费衍生实现高周转 |
| 初始牌组（10 张） | `4×基础推理` + `4×本地部署防御` + `1×调高温度` + `1×调低温度` | 开局即可体验升温产草稿 + 降温叠 `<think>` |
| 初始遗物 | `TemperatureCoreRelic`（温度旋钮核心） | 初始 Temp `0.7`；每战首次入理工男态 `+1E`，首次入鲸鱼娘态抽 `2` |

## 核心能力（6 个）
| 能力类 | ID | 机制说明 |
|---|---|---|
| `TemperaturePower` | `aimod:Temperature` | 内部整数 `0..15` 映射真实 API `0.0..1.5`；`<=3` 理工男态，`>=12` 鲸鱼娘态 |
| `ThinkChainPower` | `aimod:ThinkChain` | 下一张攻击牌额外增伤（常温 `+4`/层，理工男态 `+6`/层），打出后清空 |
| `InspirationPower` | `aimod:Inspiration` | 鲸鱼娘高温资源，加成【深夜 OC 扮演】格挡，或经【灵感蒸馏炉】转 `<think>` |
| `OpenSourceFivePower` | `aimod:OpenSourceFive` | 每回合前 5 张不同卡名牌打出时，获得 `2(3)` 格挡 + `1` 层 `<think>` |
| `V4MillionContextPower` | `aimod:V4MillionContext` | 回合开始：鲸鱼娘态产 1 张【灵感草稿】+`2(3)` 灵感；理工男态获得 `2(3)` `<think>` |
| `RecursiveSelfImprovePower` | `aimod:RecursiveSelfImprove` | 回合结束：随机升级手牌 `1` 张牌，并将温度翻转至另一极值（`0.0 ⇄ 1.5`） |

## 专属遗物（4 件）
| 稀有度 | 类名 | 中文名 | 效果 |
|---|---|---|---|
| Starter | `TemperatureCoreRelic` | 温度旋钮核心 | 初始 Temp `0.7`；每战首次进理工男态 `+1E`，首次进鲸鱼娘态抽 `2` |
| Boss | `HighFlyerReserveRelic` | 幻方万卡囤货仓 | 替换初始遗物；**每回合**首次进理工男态 `+1E`，首次进鲸鱼娘态抽 `1` |
| Rare | `AhaMomentRelic` | 顿悟时刻 | 每打出 1 张 0 费牌获得 `1` 层 `<think>`（每回合最多 3 次） |
| Uncommon | `OpenSourceWeekRelic` | 开源周徽章 | 每回合首次消耗卡牌时获得 `5` 格挡并抽 `1` 张牌 |

## 24 张 MVP 卡池清单
| 稀有度 | 类名 | 中文名 | 费 | 类型 | 核心机制 |
|---|---|---|---:|---|---|
| Basic | `DeepSeekStrike` | 基础推理 | 1 | 攻击 | `6(9)` 伤 |
| Basic | `DeepSeekDefend` | 本地部署防御 | 1 | 技能 | `5(8)` 格挡 |
| Basic | `TempUpWhaleCard` | 调高温度 | 1 | 技能 | `5(8)` 格挡，Temp `+0.5`；鲸鱼娘态产 1 张【灵感草稿】 |
| Basic | `TempDownGeekCard` | 调低温度 | 1 | 攻击 | `7(10)` 伤，Temp `-0.5`；理工男态获得 `2` 层 `<think>` |
| Special | `InspirationDraftCard` | 灵感草稿 | 0 | 技能 | 抽 1，获得 `1(2)` 灵感；鲸鱼娘态随机 `4(6)` 伤；消耗 |
| Special | `ServerBusyCard` | 服务器繁忙 | 1 | 状态 | 标志性代价牌；花 1 费消耗，或用【负载均衡集群】反哺 |
| Common | `MlaCompressionCard` | MLA 压缩 | 1 | 技能 | `7(10)` 格挡，抽 1，Temp `-0.3` |
| Common | `PtxAssemblyCard` | PTX 汇编手写 | 1 | 攻击 | `8(11)` 伤；理工男态先碎目标一半格挡并额外 `+4` 伤 |
| Common | `WhaleFanficCard` | 鲸鱼娘写同人 | 1 | 技能 | Temp `+0.6`，获得 `2(3)` 灵感，产 1 张【灵感草稿】 |
| Common | `DeepSeekCoderCard` | DeepSeek-Coder | 1 | 攻击 | `5(7)×2` 伤；本回合打过技能牌则 Temp `-0.2` |
| Common | `Fp8QuantizeCard` | FP8 混合精度 | 0 | 技能 | `4(6)` 格挡；理工男态抽 1 |
| Common | `DualModeSwitchCard` | 人格一键切换 | 0 | 技能 | `Temp>=0.8` 则直降 `0.0` 并 `+1E`；否则拉满 `1.5` 并抽 2（升级取消消耗） |
| Common | `DistillStrikeCard` | 知识蒸馏打击 | 1 | 攻击 | `9(12)` 伤，消耗手牌 1 张；若为 0 费则抽 1 并 `+1E` |
| Common | `OcRoleplayCard` | 深夜 OC 扮演 | 1 | 技能 | `8(11)` 格挡 + 当前【灵感】层数格挡，Temp `+0.4` |
| Common | `MoeRoutingCard` | 细粒度 MoE 路由 | 1 | 攻击 | 全场 `7(10)` 伤，Temp `-0.2` |
| Common | `LoadBalancerCard` | 负载均衡集群 | 1 | 技能 | 消耗手牌全部【服务器繁忙】，每张 `8(11)` 格挡+抽 1（无则 `6(8)` 格挡+抽 1） |
| Uncommon | `ThinkChainCard` | `<think>` 深度思考 | 1 | 技能 | `3(4)` 层 `<think>`，Temp `-0.4`，洗 1 张【服务器繁忙】入弃牌堆 |
| Uncommon | `InspirationDistillCard` | 灵感蒸馏炉 | 1 | 技能 | 移除全部灵感，每层转 `2` 层 `<think>` + `2(3)` 格挡，Temp 设 `0.0` |
| Uncommon | `OpenSourceFiveCard` | 开源周五连发 | 2 | 能力 | 每回合前 5 张不同卡名牌给 `2(3)` 格挡 + `1` 层 `<think>` |
| Uncommon | `V4MillionContextCard` | V4 百万上下文 | 1 | 能力 | 回合开始按当前双态自动产灵感草稿/灵感或 `<think>` |
| Uncommon | `BeautifulParallelismCard` | 双流美学并行 | 2 | 攻击 | `6(8)×3` 伤，Temp `+0.5`；鲸鱼娘态挂 `2` 层易伤 |
| Rare | `R1AhaMomentCard` | DeepSeek-R1：顿悟 | 2 | 攻击 | `18(24)` 伤；理工男态 `<think>` 增伤翻倍！洗 2 张【服务器繁忙】入弃牌堆 |
| Rare | `BlackMondayCard` | 黑色星期一 | 3 | 攻击 | `24(32)` 伤 + 目标格挡 + 目标正力量×4 毁灭伤；洗 1 张【服务器繁忙】入弃牌堆 |
| Rare | `RecursiveSelfImproveCard` | 递归自我改进 | 2(1) | 能力 | 回合结束随机升级手牌 1 张，并将温度翻转至另一极值（`0.0 ⇄ 1.5`） |

## 相关文档与工程目录
- 里程碑与卡牌素材库：[大事件清单.md](大事件清单.md)
- 代码包：`src/main/java/aimod/factions/deepseek/`
- 中文文案：`src/main/resources/aimod/localization/zhs/factions/deepseek/`
- 英文文案：`src/main/resources/aimod/localization/eng/factions/deepseek/`
