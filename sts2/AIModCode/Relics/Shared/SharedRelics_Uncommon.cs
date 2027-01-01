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

// ================= 罕见共用遗物（15 件，v2 灵魂重塑版） =================

/// <summary>U01 Mooncake 缓存池（v2 PD 分离）：首回合打技能/能力额外抽 1（限 2 次）；第 2 回合起每回合首击附带 6 伤。</summary>
public class MooncakeCacheRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private int _turn;
    private int _prefillDraws;
    private bool _decodeHit;

    public override Task BeforeCombatStart() { _turn = 0; _prefillDraws = 0; return Task.CompletedTask; }

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) { _turn++; _decodeHit = false; }
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (_turn == 1 && _prefillDraws < 2 && cardPlay.Card.Type != CardType.Attack)
        {
            _prefillDraws++;
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
        else if (_turn >= 2 && !_decodeHit && cardPlay.Card.Type == CardType.Attack)
        {
            _decodeHit = true;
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

/// <summary>U02 Rust（Borrow Checker v2）：若本回合未触发消耗，回合结束自动获得 6 格挡。</summary>
public class RustBorrowCheckerRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private bool _exhaustedThisTurn;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _exhaustedThisTurn = false;
        return Task.CompletedTask;
    }

    public override Task AfterCardExhausted(PlayerChoiceContext choiceContext, CardModel card, bool causedByEthereal)
    {
        if (card.Owner == Owner) _exhaustedThisTurn = true;
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side == Owner.Creature.Side && !_exhaustedThisTurn)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 6, ValueProp.Unpowered, null);
        }
    }
}

/// <summary>U03 LLaMA-Factory 微调台：每场战斗开始随机临时升级 2 张抽牌堆中的牌。</summary>
public class LlamaFactoryRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    public override Task BeforeCombatStartLate()
    {
        var draw = PileType.Draw.GetPile(Owner).Cards.Where(c => c.IsUpgradable).ToList();
        for (int i = 0; i < 2 && draw.Count > 0; i++)
        {
            var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(draw);
            if (pick != null)
            {
                draw.Remove(pick);
                CardCmd.Upgrade(pick);
                Flash();
            }
        }
        return Task.CompletedTask;
    }
}

/// <summary>U04 Dify 三连工作流：每回合按「技能→攻击→技能」连出三牌，返还 1 能量并抽 1 牌。</summary>
public class DifyWorkflowRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private int _step;
    private bool _doneThisTurn;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) { _step = 0; _doneThisTurn = false; }
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_doneThisTurn || cardPlay.Card.Owner != Owner) return;
        if (_step == 0 && cardPlay.Card.Type == CardType.Skill) _step = 1;
        else if (_step == 1 && cardPlay.Card.Type == CardType.Attack) _step = 2;
        else if (_step == 2 && cardPlay.Card.Type == CardType.Skill)
        {
            _doneThisTurn = true;
            Flash();
            await PlayerCmd.GainEnergy(1, Owner);
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
        else _step = cardPlay.Card.Type == CardType.Skill ? 1 : 0;
    }
}

/// <summary>U05 可灵 · 物理推演镜：每场开战获得 10 格挡与 2 层荆棘反伤。</summary>
public class KlingPhysicsRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await CreatureCmd.GainBlock(Owner.Creature, 10, ValueProp.Unpowered, null);
        await PowerCmd.Apply<ThornsPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 2, Owner.Creature, null);
    }
}

/// <summary>U06 CosyVoice 零样本克隆：每场开战获得 1 点力量与 1 点敏捷。</summary>
public class CosyVoiceCloneRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await PowerCmd.Apply<StrengthPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 1, Owner.Creature, null);
        await PowerCmd.Apply<DexterityPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 1, Owner.Creature, null);
    }
}

/// <summary>U07 SwanLab 炼丹监控（v2）：每场战斗胜利回复 4 血并获得 10 金币。</summary>
public class SwanLabRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    public override async Task AfterCombatEnd(MegaCrit.Sts2.Core.Rooms.CombatRoom room)
    {
        Flash();
        await CreatureCmd.Heal(Owner.Creature, 4);
        await PlayerCmd.GainGold(10, Owner);
    }
}

/// <summary>U08 Milvus 向量数据库（v2）：第 1 回合开始额外抽 2 张牌。</summary>
public class MilvusVectorDbRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await CardPileCmd.Draw(choiceContext, 2, Owner);
    }
}

/// <summary>U09 SGLang 前缀树（RadixAttention）：打出本场已打过的同名牌时，获得 3 格挡并随机造成 3 伤。</summary>
public class SglangRadixRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private readonly HashSet<ModelId> _seenIds = [];

    public override Task BeforeCombatStart() { _seenIds.Clear(); return Task.CompletedTask; }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (!_seenIds.Add(cardPlay.Card.Id))
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 3, ValueProp.Unpowered, null);
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 3, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>U10 Browser-Use 自动点击器：每回合开始自动免费消耗手牌中 1 张状态/诅咒牌。</summary>
public class BrowserUseRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        var junk = PileType.Hand.GetPile(Owner).Cards.FirstOrDefault(c => c.Type == CardType.Status || c.Type == CardType.Curse);
        if (junk != null)
        {
            Flash();
            await CardCmd.Exhaust(choiceContext, junk);
        }
    }
}

/// <summary>U11 Unsloth 零损微调器：每场战斗第 2 回合开始随机升级 2 张手牌。</summary>
public class UnslothFinetuneRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return Task.CompletedTask;
        _turn++;
        if (_turn == 2)
        {
            var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c.IsUpgradable).ToList();
            for (int i = 0; i < 2 && hand.Count > 0; i++)
            {
                var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(hand);
                if (pick != null) { hand.Remove(pick); CardCmd.Upgrade(pick); Flash(); }
            }
        }
        return Task.CompletedTask;
    }
}

/// <summary>U12 Pandas（df.dropna()）：每场战斗首次消耗卡牌时抽 2 张牌。</summary>
public class PandasDropnaRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private bool _used;

    public override Task BeforeCombatStart() { _used = false; return Task.CompletedTask; }

    public override async Task AfterCardExhausted(PlayerChoiceContext choiceContext, CardModel card, bool causedByEthereal)
    {
        if (!_used && card.Owner == Owner)
        {
            _used = true;
            Flash();
            await CardPileCmd.Draw(choiceContext, 2, Owner);
        }
    }
}

/// <summary>U13 Git（git revert 回滚 v2）：每回合结束若手里有状态/诅咒牌，自动丢弃并下回合多抽 1 牌。</summary>
public class GitResetRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private bool _drawNext;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side && _drawNext)
        {
            _drawNext = false;
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
    }

    public override Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side == Owner.Creature.Side && PileType.Hand.GetPile(Owner).Cards.Any(c => c.Type == CardType.Status || c.Type == CardType.Curse))
        {
            _drawNext = true;
            Flash();
        }
        return Task.CompletedTask;
    }
}

/// <summary>U14 PyTorch（Autograd）：回合结束若本回合掉过血，反向传播获得 +1 力量。</summary>
public class PyTorchAutogradRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private int _hpStart;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _hpStart = Owner.Creature.CurrentHp;
        return Task.CompletedTask;
    }

    public override async Task BeforeSideTurnEnd(PlayerChoiceContext choiceContext, CombatSide side, IEnumerable<Creature> creatures)
    {
        if (side == Owner.Creature.Side && Owner.Creature.CurrentHp < _hpStart)
        {
            Flash();
            await PowerCmd.Apply<StrengthPower>(choiceContext, Owner.Creature, 1, Owner.Creature, null);
        }
    }
}

/// <summary>U15 Triton 算子编译器：每场战斗首次打出 2 费及以上卡牌时，返还 1 能量并获得 6 格挡。</summary>
public class TritonKernelRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;
    private bool _used;

    public override Task BeforeCombatStart() { _used = false; return Task.CompletedTask; }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_used || cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2)
        {
            _used = true;
            Flash();
            await PlayerCmd.GainEnergy(1, Owner);
            await CreatureCmd.GainBlock(Owner.Creature, 6, ValueProp.Unpowered, null);
        }
    }
}
