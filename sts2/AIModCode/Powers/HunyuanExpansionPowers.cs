using AIMod.AIModCode.Cards;
using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Powers;

/// <summary>双轨赛马总动员：每回合同时打出过陆军与海军时，获得 Amount 力量与敏捷。</summary>
public class DoubleTrackPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
    private bool _triggeredThisTurn;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Side) _triggeredThisTurn = false;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_triggeredThisTurn || Owner.Player == null || cardPlay.Card.Owner != Owner.Player) return;
        if (ArmyNavySystemPower.PlayedArmyThisTurn && ArmyNavySystemPower.PlayedNavyThisTurn)
        {
            _triggeredThisTurn = true;
            Flash();
            await PowerCmd.Apply<StrengthPower>(choiceContext, Owner, Amount, Owner, null);
            await PowerCmd.Apply<DexterityPower>(choiceContext, Owner, Amount, Owner, null);
        }
    }
}

/// <summary>金铲铲连胜：每连续 2 回合未掉血，获得 12*Amount 金币与 Amount 力量。</summary>
public class JccStreakPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
    private int _streakTurns;
    private int _hpAtTurnStart;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Side)
        {
            if (_hpAtTurnStart > 0 && Owner.CurrentHp < _hpAtTurnStart)
            {
                _streakTurns = 0;
            }
            _hpAtTurnStart = Owner.CurrentHp;
        }
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side != Owner.Side || Owner.Player == null) return;
        if (Owner.CurrentHp >= _hpAtTurnStart)
        {
            _streakTurns++;
            if (_streakTurns >= 2)
            {
                _streakTurns = 0;
                Flash();
                await PlayerCmd.GainGold(12 * Amount, Owner.Player);
                await PowerCmd.Apply<StrengthPower>(choiceContext, Owner, Amount, Owner, null);
            }
        }
        else
        {
            _streakTurns = 0;
        }
    }
}

/// <summary>算力超频加速：自动代打每层额外造成 +Amount 点伤害。</summary>
public class OverclockPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
}

/// <summary>Hy4 多模态底座：每打出 2 张海军牌，自动获得 Amount 层【自动代打】。</summary>
public class Hy4MultimodalPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
    private int _navyCount;

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (Owner.Player == null || cardPlay.Card.Owner != Owner.Player) return;
        if (cardPlay.Card is AIModCard { Division: HunyuanDivision.Navy })
        {
            _navyCount++;
            if (_navyCount >= 2)
            {
                _navyCount = 0;
                Flash();
                await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner, Amount, Owner, null);
            }
        }
    }
}

/// <summary>腾讯超级生态域：自动代打回合末额外触发 Amount 次。</summary>
public class SuperEcosystemPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
}

/// <summary>全员降本增效：每当你消耗 1 张牌时，获得 3*Amount 格挡并对随机敌人造成 4*Amount 伤。</summary>
public class AllHandsCostCutPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task AfterCardExhausted(PlayerChoiceContext choiceContext, CardModel card, bool causedByEthereal)
    {
        if (Owner.Player == null || card.Owner != Owner.Player) return;
        Flash();
        await CreatureCmd.GainBlock(Owner, 3 * Amount, ValueProp.Unpowered, null);
        var enemies = Owner.CombatState?.HittableEnemies;
        if (enemies != null && enemies.Count > 0)
        {
            var target = Owner.Player.RunState.Rng.CombatTargets.NextItem(enemies);
            if (target != null)
            {
                await CreatureCmd.Damage(choiceContext, target, 4 * Amount, ValueProp.Unpowered, Owner);
            }
        }
    }
}

/// <summary>组织架构大变革：每回合开始消耗抽牌堆中 1 张基础牌（若有）并获得 Amount 点力量。</summary>
public class OrgRestructurePower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Side || Owner.Player == null) return;
        var drawPile = PileType.Draw.GetPile(Owner.Player);
        var basic = drawPile.Cards.FirstOrDefault(c => c.Rarity == CardRarity.Basic);
        if (basic != null)
        {
            Flash();
            await CardCmd.Exhaust(choiceContext, basic);
            await PowerCmd.Apply<StrengthPower>(choiceContext, Owner, Amount, Owner, null);
        }
    }
}

/// <summary>腾讯全家桶联动：每当你打出 0 费牌时，获得 3*Amount 格挡并对随机敌人造成 4*Amount 伤害。</summary>
public class TencentSuitePower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (Owner.Player == null || cardPlay.Card.Owner != Owner.Player) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) == 0)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner, 3 * Amount, ValueProp.Unpowered, null);
            var enemies = Owner.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                var target = Owner.Player.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null)
                {
                    await CreatureCmd.Damage(choiceContext, target, 4 * Amount, ValueProp.Unpowered, Owner);
                }
            }
        }
    }
}

/// <summary>微信免密支付：每回合开始自动花费 10 金币（带 V10 标减半，不足不扣）换取 +1E 与抽 1 牌。</summary>
public class WeChatAutoPayPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Side || Owner.Player == null) return;
        bool hasV10 = Owner.Player.Relics.OfType<Relics.HokVipTenRelic>().Any();
        int cost = hasV10 ? 5 : 10;
        for (int i = 0; i < Amount; i++)
        {
            if (Owner.Player.Gold >= cost)
            {
                Flash();
                await PlayerCmd.LoseGold(cost, Owner.Player);
                await PlayerCmd.GainEnergy(1, Owner.Player);
                await CardPileCmd.Draw(choiceContext, 1, Owner.Player);
                if (hasV10)
                {
                    await CreatureCmd.GainBlock(Owner, 5, ValueProp.Unpowered, null);
                }
            }
        }
    }
}
