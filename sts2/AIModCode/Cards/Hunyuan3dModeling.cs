using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;

namespace AIMod.AIModCode.Cards;

/// <summary>普通海军技能：混元 3D 建模（获得 2/3 层【混元造物】）。</summary>
public class Hunyuan3dModeling() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<HunyuanConstructPower>(2m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<HunyuanConstructPower>(
            choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars["HunyuanConstructPower"].UpgradeValueBy(1m);
}
