package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.HashSet;
import java.util.Set;

/**
 * 罕见遗物 U09：SGLang 前缀树（RadixAttention）。
 * 打出本场已打出过的同名牌时，所有该同名牌的伤害或格挡在本场永久 +2。
 */
public class SglangRadixRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("SglangRadix");
    private static final String IMG = AIMod.commonImagePath("relics/sglang_radix.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/sglang_radix.png");

    private final Set<String> playedCardIds = new HashSet<>();

    public SglangRadixRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        playedCardIds.clear();
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (playedCardIds.contains(targetCard.cardID)) {
            flash();
            boostGroup(AbstractDungeon.player.hand.group, targetCard.cardID);
            boostGroup(AbstractDungeon.player.drawPile.group, targetCard.cardID);
            boostGroup(AbstractDungeon.player.discardPile.group, targetCard.cardID);
            boostCard(targetCard);
        } else {
            playedCardIds.add(targetCard.cardID);
        }
    }

    private void boostGroup(Iterable<AbstractCard> group, String cardId) {
        for (AbstractCard c : group) {
            if (c.cardID.equals(cardId)) {
                boostCard(c);
            }
        }
    }

    private void boostCard(AbstractCard c) {
        if (c.baseDamage > 0) {
            c.baseDamage += 2;
            c.applyPowers();
        }
        if (c.baseBlock > 0) {
            c.baseBlock += 2;
            c.applyPowers();
        }
    }
}
