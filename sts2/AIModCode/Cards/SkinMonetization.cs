using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

/// <summary>罕见海军攻击：卖皮肤变现（14/18 伤 + 每层混元造物 +6/8 伤并赚 5 金，上限 25 金）。</summary>
public class SkinMonetization() : AIModCard(2, CardType.Attack, CardRarity.Uncommon, TargetType.AnyEnemy, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new DamageVar(14m, ValueProp.Move), new DynamicVar("PerConstruct", 6m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int stacks = Owner.Creature.GetPower<HunyuanConstructPower>()?.Amount ?? 0;
        decimal totalDmg = DynamicVars.Damage.BaseValue + stacks * DynamicVars["PerConstruct"].BaseValue;

        await DamageCmd.Attack(totalDmg)
            .FromCard(this, cardPlay)
            .Targeting(cardPlay.Target!)
            .WithHitFx("vfx/vfx_attack_blunt")
            .Execute(choiceContext);

        if (stacks > 0)
        {
            await PlayerCmd.GainGold(Math.Min(25, stacks * 5), Owner);
        }
    }

    protected override void OnUpgrade()
    {
        DynamicVars.Damage.UpgradeValueBy(4m);
        DynamicVars["PerConstruct"].UpgradeValueBy(2m);
    }
}
