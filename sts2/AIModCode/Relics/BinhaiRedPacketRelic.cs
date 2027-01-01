using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Relics;

/// <summary>
/// 罕见遗物：滨海大厦开工利是。
/// 每当你消耗（活水/优化）1 张牌时，获得 5 点格挡与 8 金币（每场战斗最多 32 金币）。
/// </summary>
public class BinhaiRedPacketRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Uncommon;

    private int _goldThisCombat;

    public override Task BeforeCombatStart()
    {
        _goldThisCombat = 0;
        return Task.CompletedTask;
    }

    public override async Task AfterCardExhausted(PlayerChoiceContext choiceContext, CardModel card, bool causedByEthereal)
    {
        if (card.Owner != Owner)
            return;

        Flash();
        await CreatureCmd.GainBlock(Owner.Creature, 5, ValueProp.Unpowered, null);
        if (_goldThisCombat < 32)
        {
            int gain = Math.Min(8, 32 - _goldThisCombat);
            _goldThisCombat += gain;
            await PlayerCmd.GainGold(gain, Owner);
        }
    }
}
