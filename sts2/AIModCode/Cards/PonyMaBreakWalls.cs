using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;

namespace AIMod.AIModCode.Cards;

/// <summary>稀有统合能力：马化腾：拆墙整编（老板拍板合并基础模型部：陆海排挤不再弃牌，仍触发反击并 +3 格挡）。</summary>
public class PonyMaBreakWalls() : AIModCard(2, CardType.Power, CardRarity.Rare, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new PowerVar<BreakWallsPower>(3m)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "合并基础模型部，陆海合一！", 2.4);
        await PowerCmd.Apply<BreakWallsPower>(
            choiceContext, Owner.Creature, DynamicVars["BreakWallsPower"].BaseValue, Owner.Creature, this);
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}
