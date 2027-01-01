using AIMod.AIModCode.Cards;
using AIMod.AIModCode.Powers;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Potions;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;

namespace AIMod.AIModCode.Potions;

/// <summary>普通专属药水：静音免打扰药水（本回合所有排挤不弃牌，并抽 2 张牌）。</summary>
public class MuteDndPotion : AIModPotion
{
    public override PotionRarity Rarity => PotionRarity.Common;
    public override PotionUsage Usage => PotionUsage.CombatOnly;
    public override TargetType TargetType => TargetType.Self;

    protected override async Task OnUse(PlayerChoiceContext choiceContext, Creature? target)
    {
        ArmyNavySystemPower.TempNoDiscardThisTurn = true;
        await CardPileCmd.Draw(choiceContext, 2, Owner);
    }
}

/// <summary>罕见专属药水：自动代打外挂液（获得 3 层【自动代打】并立即触发 1 次回合末齐射）。</summary>
public class AutoPlayBoostPotion : AIModPotion
{
    public override PotionRarity Rarity => PotionRarity.Uncommon;
    public override PotionUsage Usage => PotionUsage.CombatOnly;
    public override TargetType TargetType => TargetType.Self;

    protected override async Task OnUse(PlayerChoiceContext choiceContext, Creature? target)
    {
        await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner.Creature, 3, Owner.Creature, null);
        await HunyuanConstructPower.TriggerOnce(choiceContext, Owner.Creature);
    }
}

/// <summary>稀有专属药水：648 救急金库（立刻获得 50 金币，并随机将 1 张 0 费稀有【海军】牌加入手牌）。</summary>
public class TopUpVaultPotion : AIModPotion
{
    public override PotionRarity Rarity => PotionRarity.Rare;
    public override PotionUsage Usage => PotionUsage.CombatOnly;
    public override TargetType TargetType => TargetType.Self;

    protected override async Task OnUse(PlayerChoiceContext choiceContext, Creature? target)
    {
        await PlayerCmd.GainGold(50, Owner);
        if (Owner.Creature.CombatState != null)
        {
            CardModel[] rareNavy =
            [
                Owner.Creature.CombatState.CreateCard<Hy4Flagship>(Owner),
                Owner.Creature.CombatState.CreateCard<Hy4MultimodalCard>(Owner),
                Owner.Creature.CombatState.CreateCard<SuperEcosystemCard>(Owner),
                Owner.Creature.CombatState.CreateCard<HighPayPoach>(Owner)
            ];
            var reward = Owner.RunState.Rng.CombatCardGeneration.NextItem(rareNavy)!;
            reward.SetToFreeThisTurn();
            await CardPileCmd.AddGeneratedCardToCombat(reward, PileType.Hand, Owner);
        }
    }
}
