# 阿里 · 通义千问（Qwen） 角色设计文档

> 阵营代号：`qwen`  
> 正面核心性质：**开源生态基石 · 全栈多面手**  
> **已确立战斗基调：VRAM 显存配装 × 全尺寸模型动物园（Model Zoo）**
> - 拥有专属 **显存条（VRAM）**，可在战斗中自由热插拔不同尺寸的开源 Qwen 模型：
>   - **端侧蜂群流（`0.5B~3B`）**：塞满 5~6 个小模型全员追击连发；
>   - **专精混编流（`7B~32B`）**：自由拼装 `Coder / VL / Audio / QwQ` 瑞士军刀；
>   - **旗舰巨舰流（`72B~2.4T`）**：卸载小模型腾显存拍下重装大炮，支持 **INT4 量化减半显存占用** 与 **稀疏 MoE 超模省显存红利**！

## 核心设计文档
- 里程碑与卡牌素材库：[大事件清单.md](大事件清单.md)

## 对应工程目录
- 代码包：`src/main/java/aimod/factions/qwen/`
- 美术素材：`src/main/resources/aimod/images/factions/qwen/`
- 音效素材：`src/main/resources/aimod/audio/factions/qwen/`
- 中文文案：`src/main/resources/aimod/localization/zhs/factions/qwen/`
- 英文文案：`src/main/resources/aimod/localization/eng/factions/qwen/`

## 待设计清单
- [ ] 模型演进阶段与专属升级触发机制
- [ ] 独门核心战斗机制与硬核平衡权衡
- [ ] 初始血量、能量、初始牌组与初始遗物
- [ ] 首批 MVP 25 张卡牌设计
