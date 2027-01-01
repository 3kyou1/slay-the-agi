using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;

namespace AIMod.AIModCode.Cards;

/// <summary>罕见统合技能：向海军论文开炮（主动各踢 1 张陆军与海军；每成功踢出 1 张得 +1E 并抽 1/2 牌）。</summary>
public class FireAtNavyPapers() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars =>
        [new EnergyVar(1), new CardsVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        int count = 0;
        if (await ArmyNavySystemPower.TriggerOust(choiceContext, Owner, HunyuanDivision.Navy, this))
            count++;
        if (await ArmyNavySystemPower.TriggerOust(choiceContext, Owner, HunyuanDivision.Army, this))
            count++;

        if (count > 0)
        {
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue * count, Owner);
            await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue * count, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}
