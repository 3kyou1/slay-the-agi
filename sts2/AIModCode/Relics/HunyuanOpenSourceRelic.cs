using AIMod.AIModCode.Cards;
using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;

namespace AIMod.AIModCode.Relics;

/// <summary>
/// 稀有遗物：混元开源仓。
/// 每累计打出 4 张【海军】牌，自动生成 1 层【混元造物】并抽 1 张牌。
/// </summary>
public class HunyuanOpenSourceRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;

    private int _navyCounter;

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner || cardPlay.Card is not AIModCard card)
            return;

        if (card.Division != HunyuanDivision.Navy)
            return;

        _navyCounter += 1;
        if (_navyCounter >= 4)
        {
            _navyCounter = 0;
            Flash();
            await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, 1, Owner.Creature, null);
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
    }
}
