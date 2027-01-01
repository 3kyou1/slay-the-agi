using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Relics;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models.Powers;

namespace AIMod.AIModCode.Relics;

/// <summary>Boss 遗物：企鹅全生态中枢（每回合 +1E；每次陆海排挤额外失去 2 格挡，无盾不扣血）。</summary>
public class PenguinEcosystemHubRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;

    public override async Task BeforeSideTurnStart(PlayerChoiceContext choiceContext, CombatSide side, IReadOnlyList<Creature> creatures, ICombatState combatState)
    {
        if (side != Owner.Creature.Side) return;
        Flash();
        await PlayerCmd.GainEnergy(1, Owner);
    }
}

/// <summary>稀有遗物：腾讯总部工牌（每场战斗首次排挤不弃牌且令该牌本回合耗能 -1，由 ArmyNavySystemPower 处理）。</summary>
public class TencentBadgeRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Rare;
}

/// <summary>普通遗物：QQ 会员年费徽章（每场开战获得 15 金币；若持有 >= 200 金币额外获得 1 点力量）。</summary>
public class QqVipMedalRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Common;

    public override async Task BeforeCombatStartLate()
    {
        Flash();
        await PlayerCmd.GainGold(15, Owner);
        if (Owner.Gold >= 200)
        {
            await PowerCmd.Apply<StrengthPower>(new BlockingPlayerChoiceContext(), Owner.Creature, 1, Owner.Creature, null);
        }
    }
}

/// <summary>商店遗物：王者贵族 V10 标（战斗中花费金币的卡牌耗金减半，且额外获得 5 点格挡）。</summary>
public class HokVipTenRelic : AIModRelic
{
    public override RelicRarity Rarity => RelicRarity.Shop;
}
