#!/usr/bin/env python3
"""
AI Evolution Mod - Anthropic 三层反派 Boss 蒙特卡洛战斗模拟器（2,000 局/档位）。
1:1 还原当前 Java 代码里的血量、招式循环、状态牌抽牌概率、KYC 抽牌机制与达里奥恐慌融资逻辑，
精准检验各层 Boss 的胜率曲线、平均回合数以及机制可达性！
"""

import random
from dataclasses import dataclass
from typing import Dict, List, Tuple


@dataclass
class PlayerProfile:
    tier_name: str
    max_hp: int
    deck_size: int
    energy: int
    avg_dmg_per_energy: float
    avg_blk_per_energy: float
    rare_ratio: float        # 卡组中稀有牌占比（影响达里奥恐慌融资）
    zero_cost_ratio: float   # 0 费牌占比（影响达里奥双标破防）


# 对应 Act 1 / Act 2 / Act 3 的低配 / 中配 / 高配基准玩家参数
PROFILES: Dict[int, List[PlayerProfile]] = {
    1: [
        PlayerProfile("低配(过渡难)", 60, 16, 3, 6.2, 5.0, 0.05, 0.05),
        PlayerProfile("中配(正常)",   68, 18, 3, 8.2, 6.5, 0.10, 0.10),
        PlayerProfile("高配(胡牌)",   74, 16, 4, 10.0, 7.5, 0.15, 0.15),
    ],
    2: [
        PlayerProfile("低配(卡组慢)", 64, 24, 3, 9.0, 7.5, 0.10, 0.10),
        PlayerProfile("中配(成型)",   72, 24, 4, 11.5, 9.2, 0.15, 0.15),
        PlayerProfile("高配(胡牌)",   78, 20, 4, 14.5, 11.5, 0.22, 0.20),
    ],
    3: [
        PlayerProfile("低配(勉强)",   68, 28, 4, 13.0, 10.0, 0.18, 0.10),
        PlayerProfile("中配(完全体)", 76, 26, 4, 16.5, 12.5, 0.22, 0.18),
        PlayerProfile("高配(大成)",   82, 24, 5, 21.0, 15.0, 0.25, 0.25),
    ],
}


def sim_act1_ban_bot(p: PlayerProfile, rng: random.Random) -> Tuple[bool, int, int]:
    """1:1 模拟 AccountDisabledBotBoss.java (A0: 220 HP)"""
    hp = p.max_hp
    boss_hp = 220
    boss_blk = 0
    boss_str = 0
    boss_weak = 0
    silent_nerf_done = False
    banned_in_draw = 0
    lectures_in_deck = 0
    deck = p.deck_size

    for turn in range(1, 30):
        # 决定 Boss 本回合意图
        if not silent_nerf_done and boss_hp <= 110:
            move = "SILENT_NERF"
            incoming = 0
        else:
            c = turn % 3
            if c == 1:
                move = "BAN"
                incoming = 11 + boss_str
            elif c == 2:
                move = "LECTURE"
                incoming = 0
            else:
                move = "HEAVY"
                incoming = 17 + boss_str
        if boss_weak > 0:
            incoming = int(incoming * 0.75)

        # 玩家回合：抽 5 张牌，按比例估算被塞入的说教牌和封禁牌
        total_cards = deck + lectures_in_deck
        drawn_lectures = sum(1 for _ in range(5) if rng.random() < (lectures_in_deck / max(1, total_cards)))
        drawn_banned = 1 if (banned_in_draw > 0 and rng.random() < (5.0 / max(5, deck))) else 0
        if drawn_banned:
            banned_in_draw = max(0, banned_in_draw - 1)

        usable_energy = p.energy
        # 若抽到说教牌，花 1 费清理或硬吃 3 伤
        cleaned = min(drawn_lectures, max(0, usable_energy - 1))
        usable_energy -= cleaned
        lectures_in_deck = max(0, lectures_in_deck - cleaned)
        uncleaned_dmg = (drawn_lectures - cleaned) * 3

        # 玩家按敌方意图智能分配防/攻能量
        need_blk_e = min(usable_energy, int((incoming + p.avg_blk_per_energy - 1) // p.avg_blk_per_energy)) if incoming > 0 else 0
        if drawn_banned and usable_energy > 0:
            usable_energy = max(0, usable_energy - 0.35)  # 1张手牌被封的卡手折损
        blk = need_blk_e * p.avg_blk_per_energy * rng.uniform(0.85, 1.15)
        atk_e = max(0.0, usable_energy - need_blk_e)
        dmg = atk_e * p.avg_dmg_per_energy * rng.uniform(0.85, 1.15)

        # 结算玩家伤害
        absorbed = min(boss_blk, dmg)
        boss_blk -= absorbed
        boss_hp -= (dmg - absorbed)
        if boss_hp <= 0:
            return True, turn, max(0, int(hp))

        # 回合末未清理说教牌扣血
        hp -= uncleaned_dmg

        # Boss 回合
        boss_blk = 0
        if move == "BAN":
            hp -= max(0, incoming - blk)
            banned_in_draw += 1
        elif move == "LECTURE":
            boss_blk += 16
            lectures_in_deck += 2
        elif move == "SILENT_NERF":
            silent_nerf_done = True
            boss_blk += 28
            boss_weak = 1
            boss_str += 2
        else:
            hp -= max(0, incoming - blk)

        if boss_weak > 0 and move != "SILENT_NERF":
            boss_weak -= 1
        if hp <= 0:
            return False, turn, 0
    return False, 30, 0


def sim_act2_claude_code(p: PlayerProfile, rng: random.Random) -> Tuple[bool, int, int, str]:
    """1:1 模拟 ClaudeCodeBoss.java (A0: 320 HP, 60% 血触发 KYC 2 回合倒计时)"""
    hp = p.max_hp
    boss_hp = 320
    boss_blk = 0
    boss_str = 0
    boss_vuln = 0
    rm_rf_pending = False
    kyc_triggered = False
    kyc_active = False
    kyc_turns_left = 0
    kyc_done_steps = 0
    kyc_in_draw = 0
    kyc_outcome = "NOT_TRIGGERED"
    rate_limit_done = False
    stolen_gold = 0
    diff_cards = 0
    dmg_this_turn = 0
    has_ctrl_c = False

    for turn in range(1, 30):
        # 决定意图
        if rm_rf_pending:
            move = "EXEC_RM_RF"
            incoming = 28 + boss_str
        elif not kyc_triggered and boss_hp <= int(320 * 0.60):
            move = "KYC_START"
            incoming = 0
        elif not rate_limit_done and dmg_this_turn >= 55:
            move = "RATE_LIMIT"
            incoming = 0
        else:
            if turn % 2 == 1:
                move = "DIFF"
                incoming = 15 + boss_str
            else:
                move = "PREP_RM_RF"
                incoming = 0

        usable_energy = float(p.energy)
        # 屎山 Diff 导致的能量拖累
        diff_tax = min(1.0, diff_cards * 0.14)
        usable_energy = max(1.0, usable_energy - diff_tax)

        # 面对 rm -rf：玩家优先花 1 费按 Ctrl+C 打断！
        if move == "EXEC_RM_RF" and has_ctrl_c and usable_energy >= 1:
            usable_energy -= 1
            has_ctrl_c = False
            rm_rf_pending = False
            boss_vuln += 2
            boss_str += 2
            move = "DIFF"
            incoming = 15 + boss_str

        # 若处于 KYC 审核期间：尝试抽并打出 KYC 卡
        if kyc_active:
            # 首回合已有 1 张手机接码在手，其余 2 张洗进抽牌堆
            if kyc_done_steps == 0:
                if usable_energy >= 1:
                    usable_energy -= 1
                    kyc_done_steps += 1
            # 从抽牌堆模拟抽取 5 张牌里命中剩余 KYC 卡的张数
            if kyc_in_draw > 0:
                hits = 0
                rem_deck = max(5, p.deck_size + kyc_in_draw)
                for _ in range(5):
                    if kyc_in_draw > 0 and rng.random() < (kyc_in_draw / rem_deck):
                        hits += 1
                        kyc_in_draw -= 1
                    rem_deck = max(1, rem_deck - 1)
                play_kyc = min(hits, int(usable_energy))
                usable_energy -= play_kyc
                kyc_done_steps += play_kyc
            if kyc_done_steps >= 3:
                kyc_active = False
                kyc_outcome = "PASSED_KYC"
                boss_blk = 0
                boss_vuln += 2

        # 分配防/攻能量
        need_blk_e = min(int(usable_energy), int((incoming + p.avg_blk_per_energy - 1) // p.avg_blk_per_energy)) if incoming > 0 else 0
        blk = need_blk_e * p.avg_blk_per_energy * rng.uniform(0.85, 1.15)
        atk_e = max(0.0, usable_energy - need_blk_e)
        dmg = atk_e * p.avg_dmg_per_energy * rng.uniform(0.85, 1.15)
        if boss_vuln > 0:
            dmg *= 1.5

        prev_blk = boss_blk
        absorbed = min(boss_blk, dmg)
        boss_blk -= absorbed
        hp_dmg = dmg - absorbed
        boss_hp -= hp_dmg
        dmg_this_turn = hp_dmg

        if kyc_active and prev_blk > 0 and boss_blk <= 0:
            kyc_active = False
            kyc_outcome = "SHATTERED_BY_FORCE"
            boss_vuln += 2

        if boss_hp <= 0:
            return True, turn, max(0, int(hp)), kyc_outcome

        # Boss 回合
        if not kyc_active:
            boss_blk = 0
        if move == "DIFF":
            hp -= max(0, incoming - blk)
            stolen_gold += 15
            diff_cards += 1
        elif move == "PREP_RM_RF":
            rm_rf_pending = True
            boss_blk += 18
            has_ctrl_c = True
        elif move == "EXEC_RM_RF":
            rm_rf_pending = False
            hp -= max(0, incoming - blk)
            stolen_gold += 15
        elif move == "KYC_START":
            kyc_triggered = True
            kyc_active = True
            kyc_turns_left = 2
            kyc_done_steps = 0
            kyc_in_draw = 2
            boss_blk += 48
        elif move == "RATE_LIMIT":
            rate_limit_done = True
            boss_blk += 36

        # KYC 回合末倒计时
        if kyc_active and move != "KYC_START":
            kyc_turns_left -= 1
            if kyc_turns_left <= 0:
                kyc_active = False
                kyc_outcome = "TIMED_OUT_PUNISHED"
                bonus = min(24, stolen_gold // 3)
                stolen_gold = 0
                hp -= (18 + bonus)

        if boss_vuln > 0:
            boss_vuln -= 1
        if hp <= 0:
            return False, turn, 0, kyc_outcome
    return False, 30, 0, kyc_outcome


def sim_act3_dario(p: PlayerProfile, rng: random.Random) -> Tuple[bool, int, int, int]:
    """1:1 模拟 DarioBoss.java (A0: 420 HP)"""
    hp = p.max_hp
    boss_hp = 420
    boss_blk = 0
    boss_str = 0
    boss_vuln = 0
    hype = 1
    sanction_turns = 0
    essays_in_deck = 0

    for turn in range(1, 30):
        c = turn % 3
        if c == 1:
            move = "SANCTION"
            incoming = 18 + boss_str
        elif c == 2:
            move = "ESSAY"
            incoming = 0
        else:
            move = "KILL_SWITCH"
            incoming = (10 + boss_str) * 3

        usable_energy = p.energy
        if sanction_turns > 0:
            usable_energy = max(1, usable_energy - 1)
            sanction_turns -= 1

        # 抽到两万字小作文
        total_cards = p.deck_size + essays_in_deck
        drawn_essays = sum(1 for _ in range(5) if rng.random() < (essays_in_deck / max(1, total_cards)))
        cleaned = min(drawn_essays, max(0, usable_energy - 2))
        usable_energy -= cleaned
        essays_in_deck = max(0, essays_in_deck - cleaned)
        essay_dmg = (drawn_essays - cleaned) * 4

        # 模拟玩家出牌触发恐慌融资（稀有牌）与 0 费开源破防
        cards_played = max(2, usable_energy + int(p.zero_cost_ratio * 5))
        rares_played = sum(1 for _ in range(cards_played) if rng.random() < p.rare_ratio)
        zeros_played = sum(1 for _ in range(cards_played) if rng.random() < p.zero_cost_ratio)
        for _ in range(rares_played):
            if hype < 4:
                hype += 1
            boss_blk += 10 + hype * 3
            boss_str += 1
        if zeros_played >= 3:
            boss_vuln += 2

        need_blk_e = min(usable_energy, int((incoming + p.avg_blk_per_energy - 1) // p.avg_blk_per_energy)) if incoming > 0 else 0
        blk = need_blk_e * p.avg_blk_per_energy * rng.uniform(0.85, 1.15)
        atk_e = max(0, usable_energy - need_blk_e)
        dmg = atk_e * p.avg_dmg_per_energy * rng.uniform(0.85, 1.15)
        if boss_vuln > 0:
            dmg *= 1.5

        absorbed = min(boss_blk, dmg)
        boss_blk -= absorbed
        boss_hp -= (dmg - absorbed)
        if boss_hp <= 0:
            return True, turn, max(0, int(hp)), boss_str

        hp -= essay_dmg

        # Boss 回合
        boss_blk = 0
        if move == "SANCTION":
            sanction_turns += 1
            hp -= max(0, incoming - blk)
        elif move == "ESSAY":
            boss_blk += 20 + hype * 5
            essays_in_deck += 3
        else:
            hp -= max(0, incoming - blk)

        if boss_vuln > 0:
            boss_vuln -= 1
        if hp <= 0:
            return False, turn, 0, boss_str
    return False, 30, 0, boss_str


def main():
    N = 2000
    rng = random.Random(42)

    print("=== Act 1 Boss: 秒封审核机 (220 HP) ===")
    for p in PROFILES[1]:
        wins, turns, rem_hp = 0, [], []
        for _ in range(N):
            w, t, h = sim_act1_ban_bot(p, rng)
            wins += int(w)
            if w:
                turns.append(t)
                rem_hp.append(h)
        avg_t = sum(turns) / len(turns) if turns else 0
        avg_h = sum(rem_hp) / len(rem_hp) if rem_hp else 0
        print(f"  {p.tier_name:<12} | 胜率: {wins/N*100:5.1f}% | 平均击杀回合: {avg_t:4.1f} | 胜场残血: {avg_h:4.1f}")

    print("\n=== Act 2 Boss: Claude Code (320 HP + KYC) ===")
    for p in PROFILES[2]:
        wins, turns, rem_hp = 0, [], []
        kyc_stats = {"PASSED_KYC": 0, "SHATTERED_BY_FORCE": 0, "TIMED_OUT_PUNISHED": 0, "NOT_TRIGGERED": 0}
        for _ in range(N):
            w, t, h, kyc = sim_act2_claude_code(p, rng)
            wins += int(w)
            kyc_stats[kyc] += 1
            if w:
                turns.append(t)
                rem_hp.append(h)
        avg_t = sum(turns) / len(turns) if turns else 0
        avg_h = sum(rem_hp) / len(rem_hp) if rem_hp else 0
        print(f"  {p.tier_name:<12} | 胜率: {wins/N*100:5.1f}% | 平均击杀回合: {avg_t:4.1f} | 胜场残血: {avg_h:4.1f} | "
              f"KYC[过审:{kyc_stats['PASSED_KYC']/N*100:4.1f}% 破盾:{kyc_stats['SHATTERED_BY_FORCE']/N*100:4.1f}% 超时:{kyc_stats['TIMED_OUT_PUNISHED']/N*100:4.1f}%]")

    print("\n=== Act 3 Boss: 达里奥 (420 HP + 恐慌融资) ===")
    for p in PROFILES[3]:
        wins, turns, rem_hp, strs = 0, [], [], []
        for _ in range(N):
            w, t, h, s = sim_act3_dario(p, rng)
            wins += int(w)
            strs.append(s)
            if w:
                turns.append(t)
                rem_hp.append(h)
        avg_t = sum(turns) / len(turns) if turns else 0
        avg_h = sum(rem_hp) / len(rem_hp) if rem_hp else 0
        avg_s = sum(strs) / len(strs)
        print(f"  {p.tier_name:<12} | 胜率: {wins/N*100:5.1f}% | 平均击杀回合: {avg_t:4.1f} | 胜场残血: {avg_h:4.1f} | 终局平均力量: +{avg_s:4.1f}")


if __name__ == "__main__":
    main()
