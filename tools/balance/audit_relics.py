#!/usr/bin/env python3
"""
AI Evolution Mod - 50 件纯血 AI 共用遗物 EV（单场等效能量）价值预算审计器。
基于 6 回合标准战斗模型，对比各稀有度黄金带宽，自动揪出超模（OVERPOWERED）与弱鸡（UNDERPOWERED）遗物。
"""

from dataclasses import dataclass
from typing import List, Tuple

# 各稀有度健康区间 (min_ee, max_ee)
TIER_BANDS = {
    "BOSS": (4.20, 6.80),
    "RARE": (3.10, 5.20),
    "UNCOMMON": (1.85, 3.10),
    "COMMON": (1.00, 1.85),
    "SHOP": (2.00, 3.90),
}

@dataclass
class RelicModel:
    code: str
    name: str
    tier: str
    # 单场标准 6 回合战斗期望收益分量（单位均为 EE）
    energy_ee: float = 0.0
    draw_ee: float = 0.0
    offense_ee: float = 0.0
    defense_ee: float = 0.0
    sustain_meta_ee: float = 0.0  # 回血、删牌、升级、金币、药水槽、规则突破折算
    penalty_ee: float = 0.0       # 负面代价或苛刻条件扣分（负值）
    note: str = ""

    @property
    def net_ee(self) -> float:
        return round(
            self.energy_ee + self.draw_ee + self.offense_ee
            + self.defense_ee + self.sustain_meta_ee + self.penalty_ee,
            2,
        )

    @property
    def status(self) -> str:
        lo, hi = TIER_BANDS[self.tier]
        if self.net_ee > hi:
            return "OVERPOWERED"
        if self.net_ee < lo:
            return "UNDERPOWERED"
        return "BALANCED"


# 严格按当前 Java 代码真实数值建立的 50 件遗物原子期望模型（基准：6 回合标准战斗）
RELICS: List[RelicModel] = [
    # --- BOSS (4) ---
    RelicModel("B01", "华为昇腾 CloudMatrix 384", "BOSS", energy_ee=6.0, defense_ee=0.8, penalty_ee=-1.5,
               note="+1费/回合(6.0) + 免疫封锁(0.8) - 禁商店买遗物(-1.5)"),
    RelicModel("B02", "vLLM 分页核心", "BOSS", energy_ee=3.6, sustain_meta_ee=1.1,
               note="保留残余能量(约1.8EE) + 同类型首牌+1费(约1.8EE) + 爆发规划弹性(1.1)"),
    RelicModel("B03", "NVIDIA B200 卡王", "BOSS", energy_ee=6.0, draw_ee=0.6, penalty_ee=-1.3,
               note="+1费/回合(6.0) + 首回合+1抽(0.6) - 战斗金币-35%(-1.3)"),
    RelicModel("B04", "DeepEP 专家总线", "BOSS", energy_ee=5.0,
               note="约80%回合触发2牌型下回合+1费(4.0) + 约25%回合触发3牌型0费(1.0)"),

    # --- RARE (11) ---
    RelicModel("R01", "宇树人形机甲 G1", "RARE", defense_ee=1.7, offense_ee=2.2,
               note="开战12盾(1.7) + 6回合约触发1.5次回旋踢碎盾10伤(2.2)"),
    RelicModel("R02", "FlashMLA 稀疏内核", "RARE", energy_ee=2.4, draw_ee=1.2,
               note="6回合约触发2.4次第5牌(+1费+1抽)"),
    RelicModel("R03", "KTransformers 异构卸载", "RARE", energy_ee=2.4, penalty_ee=-0.6,
               note="6回合约触发1.2次2~3费变0费(2.4)，但需弃2牌且手牌条件苛刻(-0.6)"),
    RelicModel("R04", "verl · RLVR 顿悟仪", "RARE", draw_ee=1.8, offense_ee=1.8,
               note="约60%回合剩0费(3.6次)：+1抽(1.8) + 临时升级1牌(1.8)"),
    RelicModel("R05", "DeepSeek 3FS 极速存储", "RARE", draw_ee=1.65,
               note="前3回合各+1抽(3×0.55=1.65)，对比原版普通遗物准备背包明显偏弱！"),
    RelicModel("R06", "《Attention》创世原稿", "RARE", defense_ee=2.3, offense_ee=3.0,
               note="6回合平均触发~8次同类型连打：16盾(2.3) + 24伤(3.0) = 5.3 略偏强！"),
    RelicModel("R07", "A2A 跨厂协议呼叫器", "RARE", energy_ee=1.8, draw_ee=0.6, sustain_meta_ee=1.2,
               note="开战发现3选1并以0费打出(约1.8费+1牌+选牌弹性)"),
    RelicModel("R08", "MCP 万能总线", "RARE", defense_ee=2.0, draw_ee=0.55, sustain_meta_ee=1.4,
               note="开战平均14盾(2.0) + 1抽(0.55) + 计数遗物预充能(1.4)"),
    RelicModel("R09", "Genie 世界模型沙盒", "RARE", energy_ee=2.2, draw_ee=0.6, sustain_meta_ee=0.8,
               note="第3回合0费复刻第2回合最高费核心牌(约2.2费+强卡质量)"),
    RelicModel("R10", "Kubernetes（K8s 自愈）", "RARE", sustain_meta_ee=3.6,
               note="整局1次免死回30%血（对标原版稀有遗物蜥蜴尾巴50%回血略偏保守但达标）"),
    RelicModel("R11", "DeepSpeed ZeRO", "RARE", energy_ee=2.4, sustain_meta_ee=1.2,
               note="手牌上限+2(1.2) + 牌库全部能力牌-1费(平均2~3张能力牌=2.4)"),

    # --- UNCOMMON (15) ---
    RelicModel("U01", "Mooncake 缓存池", "UNCOMMON", energy_ee=4.5,
               note="几乎每回合都能打1张非基础牌返1费（6回合≈4.5~5.5EE！）作为罕见遗物严重超模！"),
    RelicModel("U02", "Rust（Borrow Checker）", "UNCOMMON", defense_ee=2.4,
               note="每场免疫首次掉血（平均省下12~18点掉血≈2.4EE）"),
    RelicModel("U03", "LLaMA-Factory 微调台", "UNCOMMON", sustain_meta_ee=2.4,
               note="整局3次营火额外赋予永久保留LoRA（强力构筑提升）"),
    RelicModel("U04", "Dify 三连工作流", "UNCOMMON", energy_ee=1.8, draw_ee=0.9,
               note="约30%回合凑齐技->攻->技(1.8次触发：+1费+1抽)"),
    RelicModel("U05", "可灵 · 物理推演镜", "UNCOMMON", defense_ee=2.2, offense_ee=1.1,
               note="抵消首次>15单段重击(约20伤=2.2EE) + 反弹10伤(1.1EE) 略超罕见上限！"),
    RelicModel("U06", "CosyVoice 零样本克隆", "UNCOMMON", offense_ee=1.2, defense_ee=1.0,
               note="约70%战斗敌人会上Buff：克隆1~2层强力Buff(约2.2EE)"),
    RelicModel("U07", "SwanLab 炼丹监控", "UNCOMMON", sustain_meta_ee=2.7,
               note="每局平均打5精英：+25最大生命 + 5次免费升级，后期滚雪球极强"),
    RelicModel("U08", "Milvus 向量数据库", "UNCOMMON", draw_ee=1.4, sustain_meta_ee=1.4,
               note="每场首回合精准Seek检索1张核心牌（大幅提升启动稳定性≈2.8EE）"),
    RelicModel("U09", "SGLang 前缀树", "UNCOMMON", offense_ee=1.7, defense_ee=0.9,
               note="同名牌每再打一次永久+2伤/盾（高频循环卡组极强，平均~2.6EE）"),
    RelicModel("U10", "Browser-Use 自动点击器", "UNCOMMON", draw_ee=1.0, defense_ee=1.2,
               note="克制状态/诅咒战神器（含Act1/2/3三大Boss！），普通小怪战触发少，均值~2.2EE"),
    RelicModel("U11", "Unsloth 零损微调器", "UNCOMMON", sustain_meta_ee=2.2,
               note="整局约4~5次营火额外升级1张普通/基础牌"),
    RelicModel("U12", "Pandas（df.dropna）", "UNCOMMON", sustain_meta_ee=2.5,
               note="营火删牌（对标原版稀有遗物和平烟斗，在罕见档偏香但合理）"),
    RelicModel("U13", "Git（版本回滚）", "UNCOMMON", draw_ee=0.5, sustain_meta_ee=1.7,
               note="拾取删1牌(1.7) + 首次洗牌+1抽(0.5)"),
    RelicModel("U14", "PyTorch（Autograd）", "UNCOMMON", offense_ee=2.3,
               note="每掉血+1力量（平均掉血1.5~2次≈2.3EE，偏自残/硬扛流）"),
    RelicModel("U15", "Triton 算子编译器", "UNCOMMON", energy_ee=2.6,
               note="每回合首次打2费+牌返1费（约2.6次/场≈2.6EE）"),

    # --- COMMON (14) ---
    RelicModel("C01", "Python（终极胶水）", "COMMON", defense_ee=1.0, draw_ee=0.85,
               note="约1.7回合打满3类型：每次4盾+1抽≈1.85EE（踩在普通上限）"),
    RelicModel("C02", "C++（底层核心）", "COMMON", offense_ee=1.35,
               note="开战+1力量（1:1 完美对标原版金刚杵！）"),
    RelicModel("C03", "uv（极速冷启动）", "COMMON", draw_ee=1.20,
               note="首回合+2抽（1:1 完美对标原版准备背包！）"),
    RelicModel("C04", "Linux Kernel", "COMMON", sustain_meta_ee=1.10,
               note="战后回6血（1:1 完美对标原版燃烧之血！）"),
    RelicModel("C05", "CUDA Toolkit", "COMMON", defense_ee=1.35,
               note="开战+1敏捷（对标原版奇数蘑菇/金刚杵，完美健康）"),
    RelicModel("C06", "Docker 容器腰带", "COMMON", sustain_meta_ee=1.35,
               note="+2药水槽 + 1随机药水（1:1 对标原版药水腰带！）"),
    RelicModel("C07", "Jupyter Notebook", "COMMON", sustain_meta_ee=2.40,
               note="每回合免费保留1张牌=自带0费固有《计划妥当》！放在Common明显超模！"),
    RelicModel("C08", "NumPy 矩阵广播", "COMMON", offense_ee=1.25,
               note="群攻额外+3全伤（多怪战爽，单Boss战较弱，均约1.25EE）"),
    RelicModel("C09", "Qwen-VL Bounding Box", "COMMON", offense_ee=1.6, defense_ee=0.7,
               note="首击+50%且直接碎盾（打高盾怪极恐怖≈2.3EE），在Common明显超模！"),
    RelicModel("C10", "魔搭社区徽章", "COMMON", sustain_meta_ee=1.45,
               note="拾取3选1已升级无色牌加入牌库"),
    RelicModel("C11", "通义万相 Diffusion", "COMMON", offense_ee=2.30,
               note="每场开局白送0费保留牌，第4回合25点免费群伤≈2.3EE，在Common明显超模！"),
    RelicModel("C12", "Ollama 本地便携罐", "COMMON", energy_ee=1.80,
               note="第1回合随机1张2费+牌变0费（约省1.8~2.0费，略贴上限）"),
    RelicModel("C13", "Cursor / Trae Tab 键", "COMMON", draw_ee=1.35,
               note="开战Scry 3 + 首Scry抽1（约1.35EE，手感极佳且健康）"),
    RelicModel("C14", "Whisper 实时转录", "COMMON", defense_ee=0.85, draw_ee=0.5,
               note="约80%战斗吃Debuff后给0费6盾+1抽（≈1.35EE，健康）"),

    # --- SHOP (6) ---
    RelicModel("S01", "老黄的黑皮衣", "SHOP", defense_ee=1.15, offense_ee=2.4,
               note="开战8盾(1.15) + 中后期平均累计+2~3力量(2.4)，越买越强"),
    RelicModel("S02", "One-API 聚合网关", "SHOP", sustain_meta_ee=3.6,
               note="商店8折 + 每场+15金币（顶级经济神器，接近上限）"),
    RelicModel("S03", "HuggingFace 抱抱脸", "SHOP", sustain_meta_ee=2.6,
               note="每删1牌回6血+升1牌（整局删3~5牌收益可观）"),
    RelicModel("S04", "LMDeploy INT4 剪刀", "SHOP", energy_ee=2.4, penalty_ee=-0.4,
               note="1张高费核心牌永久-1费，数值80%（极强流派组件，健康）"),
    RelicModel("S05", "Ray 分布式调度器", "SHOP", offense_ee=1.9, defense_ee=1.3,
               note="每回合打3攻触发10伤+6盾（约1.5次/场≈3.2EE，健康）"),
    RelicModel("S06", "Suno 副歌黑胶", "SHOP", offense_ee=2.8, defense_ee=1.7,
               note="第3/6回合+5临时力 + 每攻+5盾（单回合爆发约4.5EE，商店档偏超模！）"),
]


def main():
    counts = {"BALANCED": 0, "OVERPOWERED": 0, "UNDERPOWERED": 0}
    flagged: List[RelicModel] = []
    print("=" * 88)
    print(f"{'编号':<5} {'档位':<9} {'遗物名称':<26} {'Net EE':>7} {'标准区间':<13} {'状态'}")
    print("-" * 88)
    for r in RELICS:
        counts[r.status] += 1
        lo, hi = TIER_BANDS[r.tier]
        flag = "OK" if r.status == "BALANCED" else ("!!" if r.status == "OVERPOWERED" else "??")
        if r.status != "BALANCED":
            flagged.append(r)
        print(f"{r.code:<5} {r.tier:<9} {r.name:<24} {r.net_ee:>7.2f} [{lo:.2f}, {hi:.2f}]   {flag} {r.status}")
    print("=" * 88)
    print(f"总计 {len(RELICS)} 件 | 健康 BALANCED: {counts['BALANCED']} | 超模 OVERPOWERED: {counts['OVERPOWERED']} | 偏弱 UNDERPOWERED: {counts['UNDERPOWERED']}")
    print("\n--- 需要重点调优的异常遗物 ---")
    for r in flagged:
        lo, hi = TIER_BANDS[r.tier]
        print(f"  [{r.status}] {r.code} {r.name} ({r.tier}): {r.net_ee:.2f} EE (目标 [{lo:.2f}, {hi:.2f}]) -> {r.note}")


if __name__ == "__main__":
    main()
