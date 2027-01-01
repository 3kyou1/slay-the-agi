using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Relics.Shared;

// ================= 稀有共用遗物（11 件，v2 灵魂重塑版） =================

/// <summary>R01 宇树人形机甲 G1：开战获得 12 格挡；每回合结束若未掉血对随机敌人造成 6 伤。</summary>
public class UnitreeG1Relic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private int _hpAtStart;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await CreatureCmd.GainBlock(Owner.Creature, 12, ValueProp.Unpowered, null);
    }

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _hpAtStart = Owner.Creature.CurrentHp;
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side != Owner.Creature.Side) return;
        if (Owner.Creature.CurrentHp >= _hpAtStart)
        {
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                Flash();
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 6, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>R02 FlashMLA 稀疏内核（v2）：手牌 >= 7 张时，最贵牌本回合 -1 费并抽 1 牌（每回合限 1 次）。</summary>
public class FlashMlaRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _triggered;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _triggered = false;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_triggered || cardPlay.Card.Owner != Owner) return;
        var hand = PileType.Hand.GetPile(Owner).Cards;
        if (hand.Count >= 7)
        {
            _triggered = true;
            Flash();
            var priciest = hand.OrderByDescending(c => c.EnergyCost.GetWithModifiers(CostModifiers.All)).FirstOrDefault();
            priciest?.EnergyCost.AddThisTurn(-1);
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
    }
}

/// <summary>R03 KTransformers 异构卸载：每回合首次打出 2+ 费牌时，抽 1 牌并令随机 1 张手牌本回合 -1 费。</summary>
public class KTransformersRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _triggered;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _triggered = false;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_triggered || cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2)
        {
            _triggered = true;
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
            var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c.EnergyCost.GetWithModifiers(CostModifiers.All) > 0).ToList();
            Owner.RunState.Rng.CombatCardSelection.NextItem(hand)?.EnergyCost.AddThisTurn(-1);
        }
    }
}

/// <summary>R04 verl · RLVR 顿悟仪：回合结束恰好剩 0 能量时，下回合多抽 1 牌并升级 1 张手牌。</summary>
public class VerlRlvrRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _procced;

    public override Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side == Owner.Creature.Side && Owner.PlayerCombatState?.Energy == 0) _procced = true;
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_procced) return;
        _procced = false;
        Flash();
        await CardPileCmd.Draw(choiceContext, 1, Owner);
        var upgradable = PileType.Hand.GetPile(Owner).Cards.Where(c => c.IsUpgradable).ToList();
        var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(upgradable);
        if (pick != null) CardCmd.Upgrade(pick);
    }
}

/// <summary>R05 DeepSeek 3FS 极速存储（v2）：每场前 3 回合开始额外多抽 1 牌并获得 4 格挡。</summary>
public class DeepSeek3fsRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private int _turns;

    public override Task BeforeCombatStart() { _turns = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turns++;
        if (_turns <= 3)
        {
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
            await CreatureCmd.GainBlock(Owner.Creature, 4, ValueProp.Unpowered, null);
        }
    }
}

/// <summary>R06 《Attention Is All You Need》原稿：每打出与上一张同类型的牌，+2 格挡并对随机敌人造成 2 伤。</summary>
public class AttentionPaperRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private CardType? _prevType;

    public override Task BeforeCombatStart() { _prevType = null; return Task.CompletedTask; }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (_prevType == cardPlay.Card.Type)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 2, ValueProp.Unpowered, null);
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 2, ValueProp.Unpowered, Owner.Creature);
            }
        }
        _prevType = cardPlay.Card.Type;
    }
}

/// <summary>R07 A2A 跨厂协议呼叫器（v2）：每当你打出 0 费牌或衍生牌，获得 1 点临时力量（本战首回合并抽 1）。</summary>
public class A2aProtocolRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private int _procsThisTurn;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _procsThisTurn = 0;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner || _procsThisTurn >= 2) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) == 0 || cardPlay.Card.Rarity == CardRarity.Token)
        {
            _procsThisTurn++;
            Flash();
            await PowerCmd.Apply<StrengthPower>(choiceContext, Owner.Creature, 1, Owner.Creature, null);
        }
    }
}

/// <summary>R08 MCP 万能总线（v2）：每场战斗第 1 回合开始获得 +1 能量并抽 2 张牌。</summary>
public class McpBusRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _firstTurn;

    public override Task BeforeCombatStart() { _firstTurn = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_firstTurn) return;
        _firstTurn = false;
        Flash();
        await PlayerCmd.GainEnergy(1, Owner);
        await CardPileCmd.Draw(choiceContext, 2, Owner);
    }
}

/// <summary>R09 Genie 世界模型沙盒：第 3 回合开始获得 15 格挡并抽 2 张牌。</summary>
public class GenieWorldModelRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turn++;
        if (_turn == 3)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 15, ValueProp.Unpowered, null);
            await CardPileCmd.Draw(choiceContext, 2, Owner);
        }
    }
}

/// <summary>R10 Kubernetes 故障自愈：每场战斗首次生命低于 35% 时，自动拉起新 Pod 回复 12 生命并获得 12 格挡。</summary>
public class KubernetesSelfHealRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _healed;

    public override Task BeforeCombatStart() { _healed = false; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || _healed) return;
        if (Owner.Creature.CurrentHp <= Owner.Creature.MaxHp * 0.35)
        {
            _healed = true;
            Flash();
            await CreatureCmd.Heal(Owner.Creature, 12);
            await CreatureCmd.GainBlock(Owner.Creature, 12, ValueProp.Unpowered, null);
        }
    }
}

/// <summary>R11 DeepSpeed ZeRO（v2）：每回合首次打出 2+ 费大牌时，返还 1 能量并抽 1 牌。</summary>
public class DeepSpeedZeroRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private bool _used;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _used = false;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_used || cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2)
        {
            _used = true;
            Flash();
            await PlayerCmd.GainEnergy(1, Owner);
        }
    }
}
