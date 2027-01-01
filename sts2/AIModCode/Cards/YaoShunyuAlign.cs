using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;

namespace AIMod.AIModCode.Cards;

/// <summary>罕见统合技能：姚顺雨：架构拉通（抽 3/4 牌；若手牌同时有陆军与海军，下一次打牌不触发排挤）。</summary>
public class YaoShunyuAlign() : AIModCard(1, CardType.Skill, CardRarity.Uncommon, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new CardsVar(3)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "先拉通底层架构，别内耗了！");
        await CardPileCmd.Draw(choiceContext, DynamicVars.Cards.BaseValue, Owner);
        var hand = PileType.Hand.GetPile(Owner).Cards.OfType<AIModCard>().ToList();
        bool hasArmy = hand.Any(c => c.Division == HunyuanDivision.Army);
        bool hasNavy = hand.Any(c => c.Division == HunyuanDivision.Navy);
        if (hasArmy && hasNavy)
        {
            await PowerCmd.Apply<AlignMeetingPower>(choiceContext, Owner.Creature, 1, Owner.Creature, this);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Cards.UpgradeValueBy(1m);
}
