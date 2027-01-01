using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.CardSelection;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

// ================= 扩展线 3：AI 智能体 · 自动代打线（10 张，去 3D 化） =================

/// <summary>普通海军：多端同步登录（场上每有 1 名敌人获得 1/2 层【自动代打】）。</summary>
public class MultiDeviceLogin() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<HunyuanConstructPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int count = Math.Max(1, Owner.Creature.CombatState?.HittableEnemies.Count ?? 1);
        await PowerCmd.Apply<HunyuanConstructPower>(
            choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue * count, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars["HunyuanConstructPower"].UpgradeValueBy(1m);
}

/// <summary>普通海军：HunyuanOCR 扫描（0 费给予目标 1/2 层虚弱与 1 层易伤）。</summary>
public class HunyuanOcrScan() : AIModCard(0, CardType.Skill, CardRarity.Common, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new PowerVar<WeakPower>(1m), new PowerVar<VulnerablePower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<WeakPower>(choiceContext, cardPlay.Target!, DynamicVars.Weak.BaseValue, Owner.Creature, this);
        await PowerCmd.Apply<VulnerablePower>(choiceContext, cardPlay.Target!, DynamicVars.Vulnerable.BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars.Weak.UpgradeValueBy(1m);
}

/// <summary>罕见海军：自动挂机刷本（立即触发 1/2 次全部【自动代打】效果）。</summary>
public class AutoFarmGrind() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DynamicVar("Times", 1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "AI 挂机刷本中……");
        int times = (int)DynamicVars["Times"].BaseValue;
        for (int i = 0; i < times; i++)
        {
            await HunyuanConstructPower.TriggerOnce(choiceContext, Owner.Creature);
        }
    }

    protected override void OnUpgrade() => DynamicVars["Times"].UpgradeValueBy(1m);
}

/// <summary>罕见海军能力：算力超频加速（自动代打每层额外 +2/3 伤）。</summary>
public class ComputeOverclock() : AIModCard(1, CardType.Power, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<OverclockPower>(2m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<OverclockPower>(choiceContext, Owner.Creature, DynamicVars["OverclockPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars["OverclockPower"].UpgradeValueBy(1m);
}

/// <summary>罕见海军：混元音画同步（7/10 伤；若拥有自动代打则抽 1 并 +1E）。</summary>
public class AudioVisualSync() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(7m, ValueProp.Move), new CardsVar(1), new EnergyVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        if ((Owner.Creature.GetPower<HunyuanConstructPower>()?.Amount ?? 0) > 0)
        {
            await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>罕见海军：多模态对齐（得 1/2 层自动代打，并临时升级 1 张手牌）。</summary>
public class MultimodalAlign() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<HunyuanConstructPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue, Owner.Creature, this);
        var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c != this && c.IsUpgradable).ToList();
        if (hand.Count > 0)
        {
            var chosen = Owner.RunState.Rng.CombatCardSelection.NextItem(hand);
            if (chosen != null) CardCmd.Upgrade(chosen);
        }
    }

    protected override void OnUpgrade() => DynamicVars["HunyuanConstructPower"].UpgradeValueBy(1m);
}

/// <summary>罕见海军：多 Agent 协同（6/9 伤 ×2，获得 1 层自动代打）。</summary>
public class MultiAgentSynergy() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(6m, ValueProp.Move), new PowerVar<HunyuanConstructPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .WithHitCount(2)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>罕见海军：全量灰度上线（移除全部自动代打，每层对所有敌人造成 9/12 伤）。</summary>
public class FullRolloutLaunch() : AIModCard(2, CardType.Attack, CardRarity.Uncommon, TargetType.AllEnemies, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(9m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var power = Owner.Creature.GetPower<HunyuanConstructPower>();
        int stacks = power?.Amount ?? 0;
        if (power != null && stacks > 0)
        {
            SayBubble(Owner.Creature, "全量上线，火力全开！");
            await PowerCmd.Remove(power);
            await DamageCmd.Attack(DynamicVars.Damage.BaseValue * stacks)
                .FromCard(this, cardPlay).TargetingAllOpponents(Owner.Creature.CombatState!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>稀有海军能力：Hy4 多模态底座（每打出 2 张海军牌，自动获得 1 层自动代打）。</summary>
public class Hy4MultimodalCard() : AIModCard(2, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<Hy4MultimodalPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<Hy4MultimodalPower>(choiceContext, Owner.Creature, DynamicVars["Hy4MultimodalPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>稀有海军能力：腾讯超级生态域（获得 3/4 层自动代打，且回合末额外触发 1 次）。</summary>
public class SuperEcosystemCard() : AIModCard(3, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new PowerVar<HunyuanConstructPower>(3m), new PowerVar<SuperEcosystemPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue, Owner.Creature, this);
        await PowerCmd.Apply<SuperEcosystemPower>(choiceContext, Owner.Creature, DynamicVars["SuperEcosystemPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars["HunyuanConstructPower"].UpgradeValueBy(1m);
}
