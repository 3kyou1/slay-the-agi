using AIMod.AIModCode.Powers;
using AIMod.AIModCode.Relics;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

// ================= 扩展线 2：腾讯游戏 · 氪金金币流（10 张） =================

/// <summary>普通陆军：三角洲摸金（7/10 伤 + 6/9 金币）。</summary>
public class DeltaForceLoot() : AIModCard(1, CardType.Attack, CardRarity.Common, TargetType.AnyEnemy, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(7m, ValueProp.Move), new GoldVar(6)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "摸到大红，撤离！");
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
        await PlayerCmd.GainGold(DynamicVars.Gold.BaseValue, Owner);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Damage.UpgradeValueBy(3m);
        DynamicVars.Gold.UpgradeValueBy(3m);
    }
}

/// <summary>普通陆军：首充双倍（6/9 盾 + 8/12 金币）。</summary>
public class FirstTopUpDouble() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Army)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new BlockVar(6m, ValueProp.Move), new GoldVar(12)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "首充双倍，血赚！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        await PlayerCmd.GainGold(DynamicVars.Gold.BaseValue, Owner);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Block.UpgradeValueBy(3m);
        DynamicVars.Gold.UpgradeValueBy(6m);
    }
}

/// <summary>普通陆军：防沉迷护盾（12/16 盾；消耗 1 张手牌防止沉迷）。</summary>
public class AntiAddictionShield() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new BlockVar(12m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "健康系统已触发，请休息！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
    }

    protected override void OnUpgrade() => DynamicVars.Block.UpgradeValueBy(4m);
}

/// <summary>罕见陆军：和平精英空投（随机将 2 张 0 费海军攻击牌加入手牌，消耗）。</summary>
public class PubgAirdrop() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "空投已落地，舔包！");
        if (Owner.Creature.CombatState == null) return;
        for (int i = 0; i < 2; i++)
        {
            CardModel[] pool =
            [
                Owner.Creature.CombatState.CreateCard<NavyCharge>(Owner),
                Owner.Creature.CombatState.CreateCard<Hy41Flash>(Owner),
                Owner.Creature.CombatState.CreateCard<HunyuanVideoGen>(Owner),
                Owner.Creature.CombatState.CreateCard<GrayRelease>(Owner),
                Owner.Creature.CombatState.CreateCard<MultiAgentSynergy>(Owner)
            ];
            var drop = Owner.RunState.Rng.CombatCardGeneration.NextItem(pool)!;
            drop.SetToFreeThisTurn();
            CardCmd.ApplyKeyword(drop, CardKeyword.Exhaust);
            await CardPileCmd.AddGeneratedCardToCombat(drop, PileType.Hand, Owner);
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>罕见陆军能力：金铲铲连胜（连续 2 回合未掉血获得 12 金币与 1 力量）。</summary>
public class JccWinStreak() : AIModCard(1, CardType.Power, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<JccStreakPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<JccStreakPower>(choiceContext, Owner.Creature, DynamicVars["JccStreakPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}

/// <summary>罕见海军：王者五杀收割（15/20 伤；若击杀敌人得 25 金币 + 2E）。</summary>
public class HokPentakill() : AIModCard(2, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(15m, ValueProp.Move), new GoldVar(25), new EnergyVar(2)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var target = cardPlay.Target!;
        bool aliveBefore = target.IsAlive;
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).Targeting(target).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        if (aliveBefore && !target.IsAlive)
        {
            SayBubble(Owner.Creature, "Penta Kill！五连绝世！");
            await PlayerCmd.GainGold(DynamicVars.Gold.BaseValue, Owner);
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(5m);
}

/// <summary>罕见海军：英雄联盟团战（全场 7/10 伤，每命中 1 名敌人获得 4 金币）。</summary>
public class LolTeamfight() : AIModCard(1, CardType.Attack, CardRarity.Uncommon, TargetType.AllEnemies, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(7m, ValueProp.Move), new GoldVar(4)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int count = Owner.Creature.CombatState?.HittableEnemies.Count ?? 0;
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .FromCard(this, cardPlay).TargetingAllOpponents(Owner.Creature.CombatState!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
        if (count > 0)
        {
            await PlayerCmd.GainGold(DynamicVars.Gold.BaseValue * count, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(3m);
}

/// <summary>罕见陆军：氪金保底十连（花 15 金币，随机获得 1 张 0 费稀有牌，消耗）。</summary>
public class GachaPityPull() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Army)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new GoldVar(15), new CardsVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        bool hasV10 = Owner.Relics.OfType<HokVipTenRelic>().Any();
        int cost = hasV10 ? 7 : (int)DynamicVars.Gold.BaseValue;
        if (Owner.Gold >= cost && Owner.Creature.CombatState != null)
        {
            SayBubble(Owner.Creature, "出金了！保底十连！");
            await PlayerCmd.LoseGold(cost, Owner);
            if (hasV10) await CreatureCmd.GainBlock(Owner.Creature, 5, ValueProp.Unpowered, null);

            CardModel[] rares =
            [
                Owner.Creature.CombatState.CreateCard<PonyMaBreakWalls>(Owner),
                Owner.Creature.CombatState.CreateCard<Hy4Flagship>(Owner),
                Owner.Creature.CombatState.CreateCard<ZhangXiaolongWeChat>(Owner),
                Owner.Creature.CombatState.CreateCard<TopUp648Strike>(Owner),
                Owner.Creature.CombatState.CreateCard<PenguinEmpire>(Owner)
            ];
            var pull = Owner.RunState.Rng.CombatCardGeneration.NextItem(rares)!;
            pull.SetToFreeThisTurn();
            await CardPileCmd.AddGeneratedCardToCombat(pull, PileType.Hand, Owner);
            if (IsUpgraded)
            {
                await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
            }
        }
    }

    protected override void OnUpgrade() => DynamicVars.Gold.UpgradeValueBy(-5m);
}

/// <summary>稀有陆军：648 满命一击（花费最多 30 金币，造成 16/22 + 花费金币×1.5 的毁灭伤害）。</summary>
public class TopUp648Strike() : AIModCard(2, CardType.Attack, CardRarity.Rare, TargetType.AnyEnemy, HunyuanDivision.Army)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(16m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        bool hasV10 = Owner.Relics.OfType<HokVipTenRelic>().Any();
        int maxSpend = Math.Min(30, Owner.Gold);
        int actualGoldLost = hasV10 ? maxSpend / 2 : maxSpend;
        if (actualGoldLost > 0)
        {
            await PlayerCmd.LoseGold(actualGoldLost, Owner);
            if (hasV10) await CreatureCmd.GainBlock(Owner.Creature, 5, ValueProp.Unpowered, null);
        }
        SayBubble(Owner.Creature, "来一发 648 满命！");
        decimal totalDmg = DynamicVars.Damage.BaseValue + (decimal)(maxSpend * 1.5);
        await DamageCmd.Attack(totalDmg)
            .FromCard(this, cardPlay).Targeting(cardPlay.Target!).WithHitFx("vfx/vfx_attack_blunt").Execute(choiceContext);
    }

    protected override void OnUpgrade() => DynamicVars.Damage.UpgradeValueBy(6m);
}

/// <summary>稀有统合：金铲铲三星五费（全场 28/36 伤；若持有 >= 150 金币额外再打 1 次）。</summary>
public class JccThreeStarFive() : AIModCard(3, CardType.Attack, CardRarity.Rare, TargetType.AllEnemies, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new DamageVar(28m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int hits = Owner.Gold >= 150 ? 2 : 1;
        SayBubble(Owner.Creature, hits == 2 ? "三星五费成型，清屏！" : "五费卡登场！");
        await DamageCmd.Attack(DynamicVars.Damage.BaseValue)
            .WithHitCount(hits)
            .FromCard(this, cardPlay).TargetingAllOpponents(Owner.Creature.CombatState!).WithHitFx("vfx/vfx_attack_slash").Execute(choiceContext);
    }

    protected override void OnUpgrade()
    {
        EnergyCost.UpgradeBy(-1);
        DynamicVars.Damage.UpgradeValueBy(8m);
    }
}
