using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.CardSelection;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

// ================= 扩展线 4：活水转岗 · 消耗精简线（10 张） =================

/// <summary>普通统合：离职交接文档（抽 1/2 牌；本牌被消耗时抽 3/4 张牌）。</summary>
public class HandoverDoc() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new CardsVar(1), new DynamicVar("ExhaustDraw", 3m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
    }

    public override async Task AfterCardExhausted(PlayerChoiceContext choiceContext, CardModel card, bool causedByEthereal)
    {
        if (card == this)
        {
            SayBubble(Owner.Creature, "交接文档写好了，拿去用！");
            await CardPileCmd.Draw(choiceContext, DynamicVars["ExhaustDraw"].BaseValue, Owner);
        }
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Cards.UpgradeValueBy(1m);
        DynamicVars["ExhaustDraw"].UpgradeValueBy(1m);
    }
}

/// <summary>罕见统合：社招空降专家（消耗 1 手牌，随机获得 1 张 0 费稀有海军牌，消耗）。</summary>
public class ExternalHireExpert() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this, this)).FirstOrDefault();
        if (chosen != null)
        {
            await CardCmd.Exhaust(choiceContext, chosen);
            if (Owner.Creature.CombatState != null)
            {
                CardModel[] pool =
                [
                    Owner.Creature.CombatState.CreateCard<Hy4Flagship>(Owner),
                    Owner.Creature.CombatState.CreateCard<Hy4MultimodalCard>(Owner),
                    Owner.Creature.CombatState.CreateCard<SuperEcosystemCard>(Owner),
                    Owner.Creature.CombatState.CreateCard<HighPayPoach>(Owner)
                ];
                var reward = Owner.RunState.Rng.CombatCardGeneration.NextItem(pool)!;
                reward.SetToFreeThisTurn();
                await CardPileCmd.AddGeneratedCardToCombat(reward, PileType.Hand, Owner);
            }
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>罕见统合：返聘老架构师（从消耗堆选 1 张牌放回手牌，消耗）。</summary>
public class RehireArchitect() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var exhaust = PileType.Exhaust.GetPile(Owner);
        if (exhaust.Cards.Count == 0) return;
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromSimpleGrid(choiceContext, exhaust.Cards, Owner, prefs)).FirstOrDefault();
        if (chosen != null)
        {
            SayBubble(Owner.Creature, "老架构师返聘救火！");
            await CardPileCmd.Add(chosen, PileType.Hand);
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>罕见统合能力：全员降本增效（每消耗 1 牌，+3 盾并随机造成 4 伤）。</summary>
public class AllHandsCostCut() : AIModCard(2, CardType.Power, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<AllHandsCostCutPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<AllHandsCostCutPower>(choiceContext, Owner.Creature, DynamicVars["AllHandsCostCutPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>罕见陆军：期权行权（消耗手牌中所有基础牌，每张得 10/14 金币与 5 盾，消耗）。</summary>
public class StockVesting() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new GoldVar(10), new BlockVar(5m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var basics = PileType.Hand.GetPile(Owner).Cards
            .Where(c => c != this && (c.Rarity == CardRarity.Basic || c.Type == CardType.Status)).ToList();
        if (basics.Count > 0) SayBubble(Owner.Creature, "股票解禁，行权套现！");
        foreach (var c in basics)
        {
            await CardCmd.Exhaust(choiceContext, c);
            await PlayerCmd.GainGold(DynamicVars.Gold.BaseValue, Owner);
            await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Gold.UpgradeValueBy(4m);
}

/// <summary>罕见海军：末位淘汰（10/14 伤，随机消耗手牌 1 张非稀有牌）。</summary>
public class BottomElimination() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(10m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        var pool = PileType.Hand.GetPile(Owner).Cards.Where(c => c != this && c.Rarity != CardRarity.Rare).ToList();
        if (pool.Count > 0)
        {
            var victim = Owner.RunState.Rng.CombatCardSelection.NextItem(pool);
            if (victim != null) await CardCmd.Exhaust(choiceContext, victim);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(4m);
}

/// <summary>罕见统合：内部竞聘（消耗 1 手牌，获得 2/3 能量，消耗）。</summary>
public class InternalPitch() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new EnergyVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this, this)).FirstOrDefault();
        if (chosen != null)
        {
            await CardCmd.Exhaust(choiceContext, chosen);
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Energy.UpgradeValueBy(1m);
}

/// <summary>稀有统合能力：组织架构大变革（每回合开始自动消耗抽牌堆 1 张基础牌并 +1 力量）。</summary>
public class OrgRestructureCard() : AIModCard(2, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<OrgRestructurePower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<OrgRestructurePower>(choiceContext, Owner.Creature, DynamicVars["OrgRestructurePower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>稀有统合：降本增效终极版（消耗手牌任意张牌，每张 +1E 与 1 层自动代打，消耗）。</summary>
public class UltimateCostCut() : AIModCard(1, CardType.Skill, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var hand = PileType.Hand.GetPile(Owner).Cards.Where(c => c != this).ToList();
        if (hand.Count == 0) return;
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 0, hand.Count);
        var selected = (await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this, this)).ToList();
        foreach (var c in selected)
        {
            await CardCmd.Exhaust(choiceContext, c);
        }
        if (selected.Count > 0)
        {
            await PlayerCmd.GainEnergy(selected.Count, Owner);
            await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, selected.Count, Owner.Creature, this);
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>稀有海军：高薪挖角天团（消耗 1 手牌，将 2/3 张 0 费【青云新星】加入手牌，消耗）。</summary>
public class HighPayPoach() : AIModCard(2, CardType.Skill, CardRarity.Rare, TargetType.Self, HunyuanDivision.Navy)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this, this)).FirstOrDefault();
        if (chosen != null)
        {
            await CardCmd.Exhaust(choiceContext, chosen);
        }
        if (Owner.Creature.CombatState != null)
        {
            SayBubble(Owner.Creature, "顶薪挖角天团到岗！");
            for (int i = 0; i < (int)DynamicVars.Cards.BaseValue; i++)
            {
                var star = Owner.Creature.CombatState.CreateCard<QingyunRisingStar>(Owner);
                star.SetToFreeThisTurn();
                await CardPileCmd.AddGeneratedCardToCombat(star, PileType.Hand, Owner);
            }
        }
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}
