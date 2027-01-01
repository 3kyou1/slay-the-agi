using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Relics.Shared;

// ================= Boss 共用遗物（4 件，STS2 归入 Rare/Boss 池） =================

/// <summary>B01 华为昇腾 CloudMatrix 384：每回合 +1 能量，开战获得 1 层人工制品。</summary>
public class AscendCloudMatrixRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;

    public override async Task BeforeCombatStartLate()
    {
        await PowerCmd.Apply<ArtifactPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 1, Owner.Creature, null);
    }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        Flash();
        await PlayerCmd.GainEnergy(1, Owner);
    }
}

/// <summary>B02 vLLM 分页核心（PagedAttention）：残余能量下回合返还；每回合首牌与上回合末牌同类型额外 +1E。</summary>
public class VllmPagedAttentionRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private CardType? _lastTurnLastType;
    private CardType? _thisTurnLastType;
    private bool _firstCardThisTurn = true;
    private int _savedEnergy;

    public override Task BeforeCombatStart()
    {
        _lastTurnLastType = null;
        _thisTurnLastType = null;
        _firstCardThisTurn = true;
        _savedEnergy = 0;
        return Task.CompletedTask;
    }

    public override Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side == Owner.Creature.Side && Owner.PlayerCombatState != null)
        {
            _savedEnergy = Math.Min(2, Owner.PlayerCombatState.Energy);
            _lastTurnLastType = _thisTurnLastType;
        }
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _firstCardThisTurn = true;
        if (_savedEnergy > 0)
        {
            Flash();
            await PlayerCmd.GainEnergy(_savedEnergy, Owner);
            _savedEnergy = 0;
        }
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (_firstCardThisTurn)
        {
            _firstCardThisTurn = false;
            if (_lastTurnLastType == cardPlay.Card.Type)
            {
                Flash();
                await PlayerCmd.GainEnergy(1, Owner);
            }
        }
        _thisTurnLastType = cardPlay.Card.Type;
    }
}

/// <summary>B03 NVIDIA B200 卡王（v2 灵魂版）：每回合 +1E，打出 2+ 费牌获得 4 格挡并对随机敌人造成 5 伤。</summary>
public class NvidiaB200Relic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        Flash();
        await PlayerCmd.GainEnergy(1, Owner);
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 4, ValueProp.Unpowered, null);
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 5, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>B04 DeepEP 专家总线：单回合打出 2 种类型下回合 +1E；打满 3 种类型随机 1 张手牌变 0 费。</summary>
public class DeepEpBusRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
    private readonly HashSet<CardType> _typesThisTurn = [];
    private bool _grantEnergyNextTurn;
    private bool _zeroedThisTurn;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _typesThisTurn.Clear();
        _zeroedThisTurn = false;
        if (_grantEnergyNextTurn)
        {
            _grantEnergyNextTurn = false;
            Flash();
            await PlayerCmd.GainEnergy(1, Owner);
        }
    }

    public override Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return Task.CompletedTask;
        _typesThisTurn.Add(cardPlay.Card.Type);
        if (_typesThisTurn.Count >= 2) _grantEnergyNextTurn = true;
        if (_typesThisTurn.Count >= 3 && !_zeroedThisTurn)
        {
            _zeroedThisTurn = true;
            var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c.EnergyCost.GetWithModifiers(CostModifiers.All) > 0).ToList();
            var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(hand);
            if (pick != null)
            {
                Flash();
                pick.SetToFreeThisTurn();
            }
        }
        return Task.CompletedTask;
    }
}
