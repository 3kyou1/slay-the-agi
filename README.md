# AI Evolution Mod（杀戮尖塔 Mod）

> **「人类正立于奇点之上——谨以此塔，致敬每一位同行者。」**  
> *Humanity stands upon the Singularity — To every fellow traveler along the way.*

一款以 **中外 AI 大模型阵营演进 + AI Native 生态宇宙** 为主题的《杀戮尖塔》（Slay the Spire 1）大型 Mod。

> [!WARNING]
> **开发进度与美术状态提示**：目前 **50 件纯血 AI 共用遗物** 与 **Anthropic 三层吐槽 Boss** 的 Java 逻辑与双语文案已实装，但**所有图片资源目前仅为开发占位图（尚未抠透明背景、部分图标复用、未统一美术精修）**，具体待修清单见 [doc/05-美术与资源规范.md](doc/05-美术与资源规范.md)。

工程采用 **按公司镜像分包架构（`factions/<company>` + `bosses/anthropic` + `common`）**，代码、素材、文案与策划文档全部隔离，方便多人并行开发、避免 Git 冲突。

## 目录结构

```text
ai mod/
├── assets_raw/                           # 原始参考美术库（官方 Logo、创始人照片、原创梗图，不打包进 jar）
│   ├── common/                           # 共用生态 Logo、老黄商人、宇树机器人等
│   ├── bosses/anthropic/                 # Anthropic Logo、达里奥照片、Claude Code KYC 吐槽梗图
│   └── factions/                         # 八大阵营各自独立的 Logo、创始人/科学家照片与梗图
├── doc/                                  # 策划案、设计文档、美术规范与环境指南
│   ├── 00-项目概览与环境配置.md            # Mac 环境搭建与打包运行指南
│   ├── 01-Boss设计-Anthropic吐槽三层.md    # Act 1~3 反派 Boss 吐槽设计定稿
│   ├── 02-角色总纲-八大AI阵营.md           # 八大正面主角名录与总体定位
│   ├── 03-AI-Native生态全景.md            # 中外 AI Native 遗物/药水/事件/NPC 全图
│   ├── 04-卡池与机制清单.md                # 共用卡池与机制数值工作表
│   ├── 05-美术与资源规范.md                # 图片尺寸、命名规范与按公司路径指引
│   ├── 06-共用遗物设计表.md                # 50 件纯血 AI 共用遗物全表（全替代原版通用遗物池）
│   ├── 07-数值平衡理论与标尺.md            # EV 价值预算模型与三层 Boss 胜率校验标准
│   ├── 08-数值体检报告-v1.md               # 50 件遗物审计与 6,000 局 Boss 仿真体检报告
│   └── factions/                         # 八大阵营各自独立的详细设计文档与大事件清单
├── tools/balance/                        # Python 自动化数值审计与蒙特卡洛战斗模拟器
│       └── {openai,deepseek,qwen,gemini,zhipu_kimi,doubao,hunyuan,grok}/
├── src/
│   ├── main/java/aimod/                  # Java 8 源代码（ModTheSpire + BaseMod + StSLib）
│   │   ├── AIMod.java                    # 主入口：按模块自动加载文案/词条与路径工具
│   │   ├── common/                       # 共用基类、AI Native 生态遗物/事件/药水/补丁
│   │   ├── bosses/anthropic/             # 反派三层 Boss（monsters / cards / powers）
│   │   └── factions/                     # 八大阵营各自独立代码包（character / cards / relics / powers）
│   │       └── {openai,deepseek,qwen,gemini,zhipu_kimi,doubao,hunyuan,grok}/
│   └── main/resources/
│       ├── ModTheSpire.json              # ModTheSpire 元数据配置
│       └── aimod/
│           ├── images/                   # 美术素材（严格按 common / bosses/anthropic / factions/<company> 隔离）
│           ├── audio/                    # 音效素材（同上镜像隔离）
│           └── localization/{zhs,eng}/   # 双语文案 JSON（按模块与公司独立拆分，杜绝多人合并冲突）
├── pom.xml                               # Maven 构建与依赖配置（自动适配 Mac / Win）
└── .gitignore
```

## 快速开始

详细环境搭建步骤请阅读 [doc/00-项目概览与环境配置.md](doc/00-项目概览与环境配置.md)。

配置好 JDK 8、Maven 与 Steam 版《杀戮尖塔》依赖后，在项目根目录执行：

```bash
mvn clean package
```

打包完成后，Maven 会自动把 `AIMod.jar` 复制到游戏本体的 `mods/` 目录，在 Steam 中通过 **ModTheSpire** 启动勾选即可。

## 开源协议

本项目采用 **[MIT-No-Claude License](LICENSE)** —— 向所有人类与 AI 同行者自由开放，唯独排除 Anthropic / Claude。
