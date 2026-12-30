# 原始美术素材库（`assets_raw/`）

> **重要工程规范**：本目录专用于存放**未裁剪的原始参考素材**（官方 Logo、创始人公开肖像参考、历史科技场景图、原创梗图/表情包），**不会被 Maven 打包进 `AIMod.jar`**，避免安装包体积暴涨。  
> 真正进入游戏的成品 PNG（如 `250×190` 卡面、`128×128` 遗物图标），裁剪或重绘后请放进 `src/main/resources/aimod/images/` 对应镜像目录（详见 [doc/05-美术与资源规范.md](../doc/05-美术与资源规范.md)）。

---

## 目录结构（与工程完全镜像）

- `assets_raw/factions/<faction>/`：八大主角阵营各自的官方 Logo、创始人/科学家参考照、历史场景图与原创梗图。
  - `openai/`、`deepseek/`、`qwen/`、`gemini/`、`zhipu_kimi/`、`doubao/`、`hunyuan/`、`grok/`
- `assets_raw/bosses/anthropic/`：反派三层 Boss（Anthropic Logo、达里奥参考照、Claude Code 吐槽梗图）。
- `assets_raw/common/`：中外 AI Native 生态官方 Logo（NVIDIA、HuggingFace、魔搭 ModelScope、华为昇腾、vLLM、SGLang、KTransformers/Mooncake、LLaMA-Factory、verl、Dify、宇树机器人、Cursor、Ollama、Unsloth、ComfyUI、Browser-Use）、黄仁勋参考照、皮衣显卡地精商人概念图与宇树机器人场景图。

---

## 素材来源与合规提示

1. **官方 Logo**：主要来源于各组织公开 GitHub 官方账号头像与 Wikimedia 公开资源，供开发期占位与风格化图标绘制参考。
2. **创始人与科学家照片**：主要来源于 Wikipedia / Wikimedia Commons 公开授权肖像及公开技术账号头像。
   - **上架提示**：真人肖像与商业商标在内部开发/测试期间可用于参考和占位；**未来公开发布至 Steam 创意工坊前，建议统一重绘为手绘/二次元/卡通风格化插画**，既统一尖塔美术风格，又规避肖像权与商标风险。
3. **原创灵魂梗图 / 表情包（`meme_*.png`）**：专为本 Mod 原创绘制的尖塔卡面风格梗图（无水印、零版权纠纷），可直接裁剪后进游戏使用或继续批量扩展：
   - `factions/deepseek/meme_whale_girl_dual.png`（温度双态：二次元鲸鱼娘 `Temp 1.5` ⇄ 极客理工男 `Temp 0.0`）
   - `bosses/anthropic/meme_claude_code_kyc.png`（Claude Code 烧钱删库 + KYC 风控弹窗 + `You're absolutely right!`）
   - `factions/hunyuan/meme_army_vs_navy.png`（腾讯陆军企鹅 vs 海军企鹅举放大镜查论文对打）
   - `common/meme_gpu_merchant.png`（黑皮衣显卡地精商人）
