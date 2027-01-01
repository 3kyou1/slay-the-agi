using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;

namespace AIMod.AIModCode.Cards;

/// <summary>罕见海军能力：混元 3D 世界（立刻 1/2 层混元造物，每回合开始自动 +1 层）。</summary>
public class Hunyuan3dWorld() : AIModCard(2, CardType.Power, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Navy)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<HunyuanConstructPower>(1m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        await PowerCmd.Apply<HunyuanConstructPower>(
            choiceContext, Owner.Creature, DynamicVars["HunyuanConstructPower"].BaseValue, Owner.Creature, this);
        await PowerCmd.Apply<HunyuanWorldPower>(
            choiceContext, Owner.Creature, 1m, Owner.Creature, this);
    }

    protected override void OnUpgrade() => DynamicVars["HunyuanConstructPower"].UpgradeValueBy(1m);
}
