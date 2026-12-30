package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U10：Browser-Use 自动点击器。
 * 每回合自动免费消耗抽到的第 1 张状态牌或诅咒牌（专克 Claude Code KYC 与道德说教牌）。
 */
public class BrowserUseRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("BrowserUse");
    private static final String IMG = AIMod.commonImagePath("relics/browser_use.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/browser_use.png");

    private boolean triggeredThisTurn = false;

    public BrowserUseRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.FLAT);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onCardDraw(AbstractCard drawnCard) {
        if (!triggeredThisTurn
                && (drawnCard.type == AbstractCard.CardType.STATUS || drawnCard.type == AbstractCard.CardType.CURSE)) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new ExhaustSpecificCardAction(drawnCard, AbstractDungeon.player.hand));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
