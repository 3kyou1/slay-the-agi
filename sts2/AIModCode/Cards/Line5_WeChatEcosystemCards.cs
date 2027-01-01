using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models.Powers;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

// ================= 扩展线 5：微信 & 腾讯全家桶生态线（10 张） =================

/// <summary>普通陆军：拍了拍敌人（0 费 3/5 伤 + 抽 1）。</summary>
public class WeChatNudge() : AIModCard(0, CardType.Attack, CardRarity.Common, TargetType.AnyEnemy, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(3m, ValueProp.Move), new CardsVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "你拍了拍对面！");
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(2m);
}

/// <summary>罕见陆军：企业微信已读不回（全体敌人 2/3 层虚弱 + 6/8 盾）。</summary>
public class WeComGhosting() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.AllEnemies, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new PowerVar<WeakPower>(2m), new BlockVar(6m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "企微已读不回！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        await PowerCmd.Apply<WeakPower>(choiceContext, Owner.Creature.CombatState!.HittableEnemies, DynamicVars.Weak.BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Weak.UpgradeValueBy(1m);
        DynamicVars.Block.UpgradeValueBy(2m);
    }
}

/// <summary>罕见统合：腾讯会议 45 分钟（获得 2/3 能量，消耗）。</summary>
public class TencentMeeting45() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new EnergyVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "免费会议 45 分钟倒计时！");
        await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
    }

    protected override void OnUpgrade() => DynamicVars.Energy.UpgradeValueBy(1m);
}

/// <summary>罕见陆军：朋友圈仅自己可见（16/22 盾，本回合所有手牌获得保留）。</summary>
public class MomentsPrivate() : AIModCard(2, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new BlockVar(16m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "已设为仅自己可见！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        foreach (var c in PileType.Hand.GetPile(Owner).Cards.Where(c => c != this))
        {
            CardCmd.ApplyKeyword(c, CardKeyword.Retain);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Block.UpgradeValueBy(6m);
}

/// <summary>罕见海军：腾讯云弹性扩容（抽 2/3 牌，使手牌最贵 1 张牌本回合耗能 -1）。</summary>
public class TencentCloudScale() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
        var priciest = PileType.Hand.GetPile(Owner).Cards
            .Where(c => c != this && c.EnergyCost.GetWithModifiers(CostModifiers.All) >= 2)
            .OrderByDescending(c => c.EnergyCost.GetWithModifiers(CostModifiers.All))
            .FirstOrDefault();
        priciest?.EnergyCost.AddThisTurn(-1);
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}

/// <summary>罕见陆军：QQ 空间黑历史（8/11 伤，给予 2 易伤与 2 虚弱）。</summary>
public class QzoneDarkHistory() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(8m, ValueProp.Move), new PowerVar<VulnerablePower>(2m), new PowerVar<WeakPower>(2m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "翻出你 2012 年的 QQ 空间！");
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
        await PowerCmd.Apply<VulnerablePower>(choiceContext, cardPlay.Target!, DynamicVars.Vulnerable.BaseValue, Owner.Creature, this);
        await PowerCmd.Apply<WeakPower>(choiceContext, cardPlay.Target!, DynamicVars.Weak.BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>罕见陆军：微信 60 秒语音（给予目标 2 层虚弱，获得 9/12 盾并抽 1 牌）。</summary>
public class WeChat60sVoice() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new BlockVar(9m, ValueProp.Move), new PowerVar<WeakPower>(2m), new CardsVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "连发三条 60 秒语音方阵！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        await PowerCmd.Apply<WeakPower>(choiceContext, cardPlay.Target!, DynamicVars.Weak.BaseValue, Owner.Creature, this);
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
    }

    protected override void OnUpgrade() => DynamicVars.Block.UpgradeValueBy(3m);
}

/// <summary>稀有统合能力：腾讯全家桶联动（每打出 0 费牌，+3/4 盾并随机 4/6 伤）。</summary>
public class TencentSuiteCard() : AIModCard(2, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<TencentSuitePower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<TencentSuitePower>(choiceContext, Owner.Creature, DynamicVars["TencentSuitePower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>稀有陆军能力：微信免密支付（每回合开始自动花 10 金币换 +1E 与抽 1 牌）。</summary>
public class WeChatAutoPayCard() : AIModCard(1, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<WeChatAutoPayPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "已开通微信免密支付！");
        await PowerCmd.Apply<WeChatAutoPayPower>(choiceContext, Owner.Creature, DynamicVars["WeChatAutoPayPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>稀有统合：企鹅帝国降临（全场 20/26 伤 + 牌库中每有 1 张陆军或海军牌额外 +1 伤）。</summary>
public class PenguinEmpire() : AIModCard(3, CardType.Attack, CardRarity.Rare, TargetType.AllEnemies, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(20m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int totalCards = Owner.PlayerCombatState?.AllCards.OfType<AIModCard>()
            .Count(c => c.Division != HunyuanDivision.Unified) ?? 0;
        SayBubble(Owner.Creature, "南山必胜客，全生态压制！", 2.4);
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue + totalCards)
            .FromCard(this, cardPlay).TargetingAllOpponents(Owner.Creature.CombatState!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(6m);
}
