using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

/// <summary>稀有海军攻击：Hy4 百万上下文（18/24 伤 + 本战每次排挤或消耗额外 +4/5 伤）。</summary>
public class Hy4Flagship() : AIModCard(2, CardType.Attack, CardRarity.Rare, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(18m, ValueProp.Move), new DynamicVar("Bonus", 4m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int exhausted = PileType.Exhaust.GetPile(Owner).Cards.Count;
        int totalEvents = ArmyNavySystemPower.OustedCountThisCombat + exhausted;
        decimal totalDmg = DynamicVars.Damage.BaseValue + totalEvents * DynamicVars["Bonus"].BaseValue;

        await DamageCmd.Attack(totalDmg)
            .FromCard(this, cardPlay)
            .Targeting(cardPlay.Target!)
            .WithHitFx("vfx/vfx_attack_slash")
            .Execute(choiceContext);
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Damage.UpgradeValueBy(6m);
        DynamicVars["Bonus"].UpgradeValueBy(1m);
    }
}
