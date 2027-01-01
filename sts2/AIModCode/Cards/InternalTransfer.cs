using MegaCrit.Sts2.Core.CardSelection;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models;

namespace AIMod.AIModCode.Cards;

/// <summary>普通统合技能：活水转岗（消耗 1 手牌；若为陆军，塞 1 张 0 费随机海军牌并 +1 能量）。</summary>
public class InternalTransfer() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Unified)
{
    protected override IEnumerable<DynamicVar> CanonicalVars => [new EnergyVar(1)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        var prefs = new CardSelectorPrefs(SelectionScreenPrompt, 1);
        var selected = await CardSelectCmd.FromHand(choiceContext, Owner, prefs, c => c != this, this);
        var target = selected.FirstOrDefault();
        if (target == null)
            return;

        bool isArmy = target is AIModCard { Division: HunyuanDivision.Army };
        await CardCmd.Exhaust(choiceContext, target);

        if (isArmy && Owner.Creature.CombatState != null)
        {
            CardModel[] pool =
            [
                Owner.Creature.CombatState.CreateCard<QingyunRisingStar>(Owner),
                Owner.Creature.CombatState.CreateCard<Hunyuan3dModeling>(Owner),
                Owner.Creature.CombatState.CreateCard<Hy41Flash>(Owner),
                Owner.Creature.CombatState.CreateCard<HunyuanVideoGen>(Owner)
            ];
            var reward = Owner.RunState.Rng.CombatCardGeneration.NextItem(pool)!;
            reward.SetToFreeThisTurn();
            await CardPileCmd.AddGeneratedCardToCombat(reward, PileType.Hand, Owner);
            await PlayerCmd.GainEnergy(DynamicVars.Energy.BaseValue, Owner);
        }
    }

    protected override void OnUpgrade() => EnergyCost.UpgradeBy(-1);
}
