package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R09：Genie 世界模型沙盒。
 * 每场战斗记录你在第 2 回合打出的最高耗能牌，在第 3 回合开始时将其 0 费复刻 1 张加入手牌（附带消耗）。
 */
public class GenieWorldModelRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("GenieWorldModel");
    private static final String IMG = AIMod.commonImagePath("relics/genie_world_model.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/genie_world_model.png");

    private int turnCount = 0;
    private AbstractCard highestTurn2Card = null;

    public GenieWorldModelRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        turnCount = 0;
        highestTurn2Card = null;
        counter = 0;
        grayscale = false;
    }

    @Override
    public void atTurnStartPostDraw() {
        turnCount += 1;
        counter = turnCount;
        if (turnCount == 3 && highestTurn2Card != null) {
            AbstractCard copy = highestTurn2Card.makeStatEquivalentCopy();
            copy.setCostForTurn(0);
            copy.exhaust = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new MakeTempCardInHandAction(copy, 1));
            grayscale = true;
        }
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (turnCount == 2 && targetCard.type != AbstractCard.CardType.STATUS && targetCard.type != AbstractCard.CardType.CURSE) {
            if (highestTurn2Card == null || targetCard.costForTurn >= highestTurn2Card.costForTurn) {
                highestTurn2Card = targetCard.makeStatEquivalentCopy();
            }
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
        grayscale = false;
    }
}
