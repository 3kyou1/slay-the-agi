using AIMod.AIModCode.Cards;
using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 微信十亿入口（Automatic Mode）：每回合开始自动将 Amount 张 0 费【微信小程序】加入手牌。
/// </summary>
public class WeChatAutoModePower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task BeforeSideTurnStart(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IReadOnlyList<Creature> creatures,
        ICombatState combatState)
    {
        if (side != Owner.Side || Owner.Player == null || Amount <= 0)
            return;

        Flash();
        for (int i = 0; i < Amount; i++)
        {
            var card = combatState.CreateCard<MiniProgram>(Owner.Player);
            await CardPileCmd.AddGeneratedCardToCombat(card, PileType.Hand, Owner.Player);
        }
    }
}
