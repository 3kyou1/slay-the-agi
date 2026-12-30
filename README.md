# AI Evolution Mod（杀戮尖塔 Mod）

一款以 **AI 大模型演进历程** 为主题的《杀戮尖塔》（Slay the Spire 1）独立角色 Mod。

从早期的不稳定模型起步，通过积累算力、演进架构、组合上下文窗口与知识蒸馏，一路迭代至多模态、深度思维链（CoT）、智能体（Agent）乃至终极形态。

## 目录结构

```text
ai mod/
├── doc/                                # 策划案、设计文档、美术规范与环境指南
│   ├── 00-项目概览与环境配置.md          # Mac 环境搭建与打包运行指南
│   ├── 01-核心玩法与架构演进设计.md       # 核心玩法与模型进化机制设计案（GDD）
│   ├── 02-卡池与机制清单.md              # 卡牌、遗物、能力（Power）设计总表
│   ├── 03-美术与资源规范.md              # 图片尺寸、命名规范与素材清单
│   ├── 04-Boss设计-Anthropic吐槽三层.md  # 一/二/三层反派 Boss 吐槽设计定稿
│   ├── 05-角色总纲-八大AI阵营.md         # 八大可玩公司角色正面定位与生态 NPC 总纲
│   └── 06-世界观与AI-Native生态.md       # vLLM/VLM/Diffusion/RLVR/A2A 等纯血 AI Native 生态库
├── src/
│   ├── main/java/aimod/                # Java 源代码（Java 8 + BaseMod + StSLib）
│   │   ├── AIMod.java                  # Mod 主入口与注册逻辑
│   │   ├── character/                  # 自定义角色类
│   │   ├── cards/                      # 卡牌基类与具体卡牌
│   │   ├── relics/                     # 遗物基类与模型核心遗物
│   │   ├── powers/                     # Buff / Debuff（能力）
│   │   ├── evolution/                  # 模型世代定义与架构跃迁系统
│   │   ├── context/                    # 上下文窗口（Context Window）核心机制
│   │   ├── patches/                    # ModTheSpire 字节码补丁（SpirePatch）
│   │   └── util/                       # 通用工具类
│   └── main/resources/
│       ├── ModTheSpire.json            # ModTheSpire 元数据配置
│       └── aimod/
│           ├── images/                 # 卡面、遗物、角色、UI 等美术资源
│           ├── localization/           # 本地化文本（zhs 中文 / eng 英文）
│           └── audio/                  # 自定义音效
├── pom.xml                             # Maven 构建与依赖配置（支持 Mac / Win）
└── .gitignore
```

## 快速开始

详细环境搭建步骤请阅读 [doc/00-项目概览与环境配置.md](doc/00-项目概览与环境配置.md)。

配置好 JDK 8、Maven 与 Steam 版《杀戮尖塔》依赖后，在项目根目录执行：

```bash
mvn clean package
```

打包完成后，Maven 会自动把 `AIMod.jar` 复制到游戏本体的 `mods/` 目录，在 Steam 中通过 **ModTheSpire** 启动勾选即可。
