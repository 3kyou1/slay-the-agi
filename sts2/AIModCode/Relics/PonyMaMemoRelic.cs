using AIMod.AIModCode.Cards;
using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Relics;

/// <summary>
/// 稀有/Boss 遗物：28 周年司庆内部信。
/// 每回合同时打出过陆军与海军牌时，获得 8 格挡、1 能量，且下回合多抽 1 张牌。
/// </summary>
public class PonyMaMemoRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;

    private bool _playedArmyThisTurn;
    private bool _playedNavyThisTurn;
    private bool _triggeredThisTurn;
    private bool _drawNextTurn;

    public override async Task BeforeSideTurnStart(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IReadOnlyList<Creature> creatures,
        ICombatState combatState)
    {
        if (side != Owner.Creature.Side)
            return;

        _playedArmyThisTurn = false;
        _playedNavyThisTurn = false;
        _triggeredThisTurn = false;

        if (_drawNextTurn)
        {
            _drawNextTurn = false;
            Flash();
            await CardPileCmd.Draw(choiceContext, 1, Owner);
        }
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (cardPlay.Card.Owner != Owner || cardPlay.Card is not AIModCard card)
            return;

        if (card.Division == HunyuanDivision.Army) _playedArmyThisTurn = true;
        if (card.Division == HunyuanDivision.Navy) _playedNavyThisTurn = true;

        if (!_triggeredThisTurn && _playedArmyThisTurn && _playedNavyThisTurn)
        {
            _triggeredThisTurn = true;
            _drawNextTurn = true;
            Flash();
            await CreatureCmd.GainBlock(Owner.Creature, 8, ValueProp.Unpowered, null);
            await PlayerCmd.GainEnergy(1, Owner);
        }
    }
}
