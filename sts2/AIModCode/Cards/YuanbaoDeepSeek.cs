using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Localization.DynamicVars;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Cards;

/// <summary>普通陆军技能：元宝接入 DeepSeek（7/10 盾 + 借调 1 张 0 费外援强攻牌，消耗）。</summary>
public class YuanbaoDeepSeek() : AIModCard(1, CardType.Skill, CardRarity.Common, TargetType.Self, HunyuanDivision.Army)
{
    public override IEnumerable<CardKeyword> CanonicalKeywords => [CardKeyword.Exhaust];
    protected override IEnumerable<DynamicVar> CanonicalVars => [new BlockVar(7m, ValueProp.Move)];

    protected override async Task OnPlay(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        SayBubble(Owner.Creature, "打不过就先接入 DeepSeek！");
        await CreatureCmd.GainBlock(Owner.Creature, DynamicVars.Block, cardPlay);
        if (Owner.Creature.CombatState != null)
        {
            CardModel[] guestPool =
            [
                Owner.Creature.CombatState.CreateCard<Hy4Flagship>(Owner),
                Owner.Creature.CombatState.CreateCard<HunyuanVideoGen>(Owner),
                Owner.Creature.CombatState.CreateCard<SkinMonetization>(Owner)
            ];
            var guest = Owner.RunState.Rng.CombatCardGeneration.NextItem(guestPool)!;
            guest.SetToFreeThisTurn();
            CardCmd.ApplyKeyword(guest, CardKeyword.Exhaust);
            await CardPileCmd.AddGeneratedCardToCombat(guest, PileType.Hand, Owner);
        }
    }

    protected override void OnUpgrade() => DynamicVars.Block.UpgradeValueBy(3m);
}
