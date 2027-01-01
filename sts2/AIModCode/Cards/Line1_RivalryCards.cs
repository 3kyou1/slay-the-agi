using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.CardSelection;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Players;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

// ================= 扩展线 1：陆海排挤与精准控牌（11 张） =================

/// <summary>普通统合：重新拉回群（从弃牌堆选 1 张牌放回手牌，本回合耗能 -1）。</summary>
public class ReinviteToChat() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Unified)
{
    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var discard = PileType.Discard.GetPile(Owner);
        if (discard.Cards.Count == 0) return;
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromSimpleGrid(choiceContext, discard.Cards, Owner, prefs)).FirstOrDefault();
        if (chosen != null)
        {
            SayBubble(Owner.Creature, "拉回群了，回来干活！");
            chosen.EnergyCost.AddThisTurn(-1);
            await CardPileCmd.Add(chosen, PileType.Hand);
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>普通统合：定向甩锅（选 1 张手牌主动排挤，抽 2/3 牌）。</summary>
public class TargetedBlame() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var selected = await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this && c is AIModCard, this);
        if (selected.FirstOrDefault() is AIModCard chosen)
        {
            await ArmyNavySystemPower.TriggerOust(choiceContext, Owner, chosen.Division, this, chosen);
        }
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}

/// <summary>普通海军：灰度发布（8/11 伤；本回合未触发排挤则抽 1）。</summary>
public class GrayRelease() : AIModCard(1, CardType.Attack, CardRarity.Common, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(8m, ValueProp.Move), new CardsVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        if (ArmyNavySystemPower.OustedCountThisTurn == 0)
        {
            await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>普通陆军：周报复盘（7/10 盾 + 本战每 2 次排挤额外 +2 盾）。</summary>
public class WeeklyReport() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new BlockVar(7m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int bonus = (ArmyNavySystemPower.OustedCountThisCombat / 2) * 2;
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block.BaseValue + bonus, ValueProp.Move, cardPlay);
    }

    protected override void OnUpgrade() => DynamicVars.Block.UpgradeValueBy(3m);
}

/// <summary>罕见陆军：群主禁言（8/11 盾 + 2/3 层架构拉通免排挤）。</summary>
public class GroupAdminMute() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new BlockVar(8m, ValueProp.Move), new PowerVar<AlignMeetingPower>(2m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "全员禁言，专心干活！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        await PowerCmd.Apply<AlignMeetingPower>(choiceContext, Owner.Creature, DynamicVars["AlignMeetingPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Block.UpgradeValueBy(3m);
        DynamicVars["AlignMeetingPower"].UpgradeValueBy(1m);
    }
}

/// <summary>罕见统合：跨部门评审（抽 2/3 牌；若本回合触发过排挤 +1E）。</summary>
public class CrossDeptReview() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(2), new EnergyVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
        if (ArmyNavySystemPower.OustedCountThisTurn > 0)
        {
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}

/// <summary>罕见统合：陆海联合作战（10/14 伤 ×2；若本回合双出陆海改为 ×3）。</summary>
public class JointOperations() : AIModCard(2, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(10m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int hits = (ArmyNavySystemPower.PlayedArmyThisTurn && ArmyNavySystemPower.PlayedNavyThisTurn) ? 3 : 2;
        if (hits == 3) SayBubble(Owner.Creature, "陆海联合作战，全线突击！");
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .WithHitCount(hits)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(4m);
}

/// <summary>罕见海军反击牌：热搜反噬（9/12 伤；被排挤时随机 14/19 伤）。</summary>
public class TrendingBacklash() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(9m, ValueProp.Move), new DynamicVar("OustDamage", 14m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
    }

    public override async Task OnOusted(PlayerChoiceContext choiceContext, Player owner)
    {
        SayBubble(owner.Creature, "热搜挂三天，反噬爆了！");
        await DamageCmd.Attack(DynamicVars["OustDamage"].BaseValue)
            .FromCard(this, null).TargetingRandomOpponents(owner.Creature.CombatState!).Unpowered().WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Damage.UpgradeValueBy(3m);
        DynamicVars["OustDamage"].UpgradeValueBy(5m);
    }
}

/// <summary>罕见统合：紧急拉群（0 费从抽牌堆选 1 张陆军或海军牌入手，消耗/升级取消消耗）。</summary>
public class UrgentGroupChat() : AIModCard(0, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var draw = PileType.Draw.GetPile(Owner);
        var pool = draw.Cards.OfType<AIModCard>().Where(c => c.Division != HunyuanDivision.Unified).ToList();
        if (pool.Count == 0) return;
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var chosen = (await CardSelectCmd.FromSimpleGrid(choiceContext, pool, Owner, prefs)).FirstOrDefault();
        if (chosen != null)
        {
            await CardPileCmd.Add(chosen, PileType.Hand);
        }
    }

    protected override void OnUpgrade() => RemoveKeyword(CardKeyword.Exhaust);
}

/// <summary>稀有统合：腾讯全员大会（抽至 7/8 张手牌，本回合排挤不弃牌并 +1E，消耗）。</summary>
public class AllHandsTownhall() : AIModCard(2, CardType.Skill, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(7), new EnergyVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "全员大会召开，全员到位！", 2.2);
        ArmyNavySystemPower.TempNoDiscardThisTurn = true;
        int current = PileType.Hand.GetPile(Owner).Cards.Count;
        int toDraw = Math.Max(0, (int)DynamicVars.Cards.BaseValue - current);
        if (toDraw > 0)
        {
            await CardPileCmd.Draw(choiceContext, toDraw, Owner);
        }
        await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}

/// <summary>稀有统合能力：双轨赛马总动员（每回合双出陆海时，+1 力量与 +1 敏捷）。</summary>
public class DoubleTrackMobilize() : AIModCard(2, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<DoubleTrackPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<DoubleTrackPower>(choiceContext, Owner.Creature, DynamicVars["DoubleTrackPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}
