using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Relics.Shared;

// ================= 普通共用遗物（14 件）+ 老黄商店专属遗物（6 件） =================

/// <summary>C01 Python 万能胶水（v2）：每场首次打出 0 费或衍生牌时，抽 1 牌并使随机 1 手牌 -1 费。</summary>
public class PythonGlueRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _used;

    public override Task BeforeCombatStart() { _used = false; return Task.CompletedTask; }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (_used || cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) == 0 || cardPlay.Card.Rarity == CardRarity.Token)
        {
            _used = true;
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
            var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c.EnergyCost.GetWithModifiers(CostModifiers.All) > 0).ToList();
            Owner.RunState.Rng.CombatCardSelection.NextItem(hand)?.EnergyCost.AddThisTurn(-1);
        }
    }
}

/// <summary>C02 C++ 零开销抽象（v2）：你打出的每张 0 费牌额外对随机敌人造成 3 点伤害。</summary>
public class CppCoreRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.EnergyCost.GetWithModifiers(CostModifiers.All) == 0)
        {
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                Flash();
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 3, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>C03 uv 极速冷启动（v2）：每场首回合抽到能力牌时额外抽 1 并降 1 费（首回合保底抽 1）。</summary>
public class UvFastStartRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await CardPileCmd.Draw(choiceContext, 1, Owner);
        var power = PileType.Hand.GetPile(Owner).Cards.FirstOrDefault(c => c.Type == CardType.Power);
        power?.EnergyCost.AddThisTurn(-1);
    }
}

/// <summary>C04 Linux Kernel（sudo 底座 v2）：开战获得 1 层人工制品；每场战斗结束回复 3 血。</summary>
public class LinuxKernelRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task BeforeCombatStartLate()
    {
        await PowerCmd.Apply<ArtifactPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 1, Owner.Creature, null);
    }

    public override async Task AfterCombatEnd(MegaCrit.Sts2.Core.Rooms.CombatRoom room)
    {
        Flash();
        await CreatureCmd.Heal(Owner.Creature, 3);
    }
}

/// <summary>C05 CUDA Toolkit（Warp 并行 v2）：每当你打出群体攻击牌时，额外对所有敌人造成 3 点并行核伤害。</summary>
public class CudaToolkitRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner) return;
        if (cardPlay.Card.Type == CardType.Attack && cardPlay.Card.TargetType == TargetType.AllEnemies)
        {
            Flash();
            foreach (var e in Owner.Creature.CombatState!.HittableEnemies.ToList())
            {
                await CreatureCmd.Damage(choiceContext, e, 3, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>C06 Docker 容器隔离（v2）：开战获得 8 格挡并赋予 1 张随机手牌保留。</summary>
public class DockerBeltRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await CreatureCmd.GainBlock(Owner.Creature, 8, ValueProp.Unpowered, null);
        var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(PileType.Hand.GetPile(Owner).Cards);
        if (pick != null) CardCmd.ApplyKeyword(pick, CardKeyword.Retain);
    }
}

/// <summary>C07 Jupyter Notebook（Run Cell v2）：每场首回合打出的第 1 张牌，下回合开始获得 6 格挡并抽 1 牌。</summary>
public class JupyterCellRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turn++;
        if (_turn == 2)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 6, ValueProp.Unpowered, null);
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
    }
}

/// <summary>C08 NumPy 矩阵广播：每场战斗开始对所有敌人造成 5 点广播伤害。</summary>
public class NumpyBroadcastRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        foreach (var e in Owner.Creature.CombatState!.HittableEnemies.ToList())
        {
            await CreatureCmd.Damage(new BlockingPlayerChoiceContext(), e, 5, ValueProp.Unpowered, Owner.Creature);
        }
    }
}

/// <summary>C09 Qwen-VL Bounding Box：开战给所有敌人挂 1 层易伤。</summary>
public class QwenVlBboxRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await PowerCmd.Apply<VulnerablePower>(
            new BlockingPlayerChoiceContext(), Owner.Creature.CombatState!.HittableEnemies, 1, Owner.Creature, null);
    }
}

/// <summary>C10 魔搭社区徽章（ModelScope v2）：每场战斗第 1 回合使随机 1 张罕见牌本回合变为 0 费。</summary>
public class ModelScopeBadgeRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return Task.CompletedTask;
        _first = false;
        var unc = PileType.Hand.GetPile(Owner).Cards.Where(c => c.Rarity == CardRarity.Uncommon).ToList();
        var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(unc) ?? Owner.RunState.Rng.CombatCardSelection.NextItem(PileType.Hand.GetPile(Owner).Cards);
        if (pick != null) { Flash(); pick.SetToFreeThisTurn(); }
        return Task.CompletedTask;
    }
}

/// <summary>C11 通义万相 Diffusion 噪点：第 3 回合开始完成去噪，对所有敌人造成 16 点群伤。</summary>
public class WanDiffusionRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turn++;
        if (_turn == 3)
        {
            Flash();
            foreach (var e in Owner.Creature.CombatState!.HittableEnemies.ToList())
            {
                await CreatureCmd.Damage(choiceContext, e, 16, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>C12 Ollama 本地便携罐（v2）：每场首回合使手牌中 1 张 2+ 费牌耗能临时 -1。</summary>
public class OllamaLocalRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return Task.CompletedTask;
        _first = false;
        var big = PileType.Hand.GetPile(Owner).Cards.FirstOrDefault(c => c.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2);
        if (big != null) { Flash(); big.EnergyCost.AddThisTurn(-1); }
        return Task.CompletedTask;
    }
}

/// <summary>C13 Cursor / Trae Tab 键：每场首回合开始自动抽 1 张牌并获得 4 格挡。</summary>
public class CursorTabRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await CardPileCmd.Draw(choiceContext, 1, Owner);
        await CreatureCmd.GainBlock(Owner.Creature, 4, ValueProp.Unpowered, null);
    }
}

/// <summary>C14 Whisper 实时转录（v2）：每场前 2 回合开始获得 5 格挡。</summary>
public class WhisperAsrRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turn++;
        if (_turn <= 2)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 5, ValueProp.Unpowered, null);
        }
    }
}

// ================= 老黄商店专属遗物（6 件） =================

/// <summary>S01 老黄的黑皮衣：开战获 8 格挡；你每持有 100 金币，开战额外 +1 力量（上限 +3）。</summary>
public class JensenLeatherJacketRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await CreatureCmd.GainBlock(Owner.Creature, 8, ValueProp.Unpowered, null);
        int str = Math.Min(3, Owner.Gold / 100);
        if (str > 0)
        {
            await PowerCmd.Apply<StrengthPower>(new BlockingPlayerChoiceContext(), Owner.Creature, str, Owner.Creature, null);
        }
    }
}

/// <summary>S02 One-API 聚合网关（v2）：每场战斗胜利额外获得 18 金币，首回合抽 1 牌。</summary>
public class OneApiGatewayRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await CardPileCmd.Draw(choiceContext, 1, Owner);
    }

    public override async Task AfterCombatEnd(MegaCrit.Sts2.Core.Rooms.CombatRoom room)
    {
        Flash();
        await PlayerCmd.GainGold(18, Owner);
    }
}

/// <summary>S03 HuggingFace 抱抱脸玩偶（v2）：每场战斗开始随机升级手牌中 1 张牌并获得 1 能量。</summary>
public class HuggingFacePlushRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;
    private bool _first;

    public override Task BeforeCombatStart() { _first = true; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side || !_first) return;
        _first = false;
        Flash();
        await PlayerCmd.GainEnergy(1, Owner);
        var up = PileType.Hand.GetPile(Owner).Cards.Where(c => c.IsUpgradable).ToList();
        var pick = Owner.RunState.Rng.CombatCardSelection.NextItem(up);
        if (pick != null) CardCmd.Upgrade(pick);
    }
}

/// <summary>S04 LMDeploy INT4 量化剪刀：每回合首张 2+ 费牌本回合耗能 -1（首回合起手生效）。</summary>
public class LmdeployInt4Relic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return Task.CompletedTask;
        var big = PileType.Hand.GetPile(Owner).Cards.FirstOrDefault(c => c.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2);
        if (big != null) { Flash(); big.EnergyCost.AddThisTurn(-1); }
        return Task.CompletedTask;
    }
}

/// <summary>S05 Ray 分布式调度器（v2）：每回合打出第 3 张攻击牌时，对随机敌人造成 8 伤并获 5 格挡。</summary>
public class RayDistributedRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;
    private int _attacks;

    public override Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side == Owner.Creature.Side) _attacks = 0;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner || cardPlay.Card.Type != CardType.Attack) return;
        _attacks++;
        if (_attacks == 3)
        {
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 5, ValueProp.Unpowered, null);
            var enemies = Owner.Creature.CombatState?.HittableEnemies;
            if (enemies != null && enemies.Count > 0)
            {
                var target = Owner.RunState.Rng.CombatTargets.NextItem(enemies);
                if (target != null) await CreatureCmd.Damage(choiceContext, target, 8, ValueProp.Unpowered, Owner.Creature);
            }
        }
    }
}

/// <summary>S06 Suno 副歌黑胶：第 3、6、9 回合进入副歌高潮：获得 3 力量与 8 格挡。</summary>
public class SunoChorusVinylRelic : SharedAiRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;
    private int _turn;

    public override Task BeforeCombatStart() { _turn = 0; return Task.CompletedTask; }

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        _turn++;
        if (_turn % 3 == 0)
        {
            Flash();
            await PowerCmd.Apply<StrengthPower>(choiceContext, Owner.Creature, 3, Owner.Creature, null);
            await CreatureCmd.GainBlock(Owner.Creature, 8, ValueProp.Unpowered, null);
        }
    }
}
