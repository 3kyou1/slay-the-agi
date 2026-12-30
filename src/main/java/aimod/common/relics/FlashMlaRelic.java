package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R02：FlashMLA 稀疏内核。
 * 每回合打出的第 5 张牌，自动抽 1 牌并获得 1 能量（每回合限 1 次）。
 */
public class FlashMlaRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("FlashMla");
    private static final String IMG = AIMod.commonImagePath("relics/flash_mla.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/flash_mla.png");

    private boolean triggeredThisTurn = false;

    public FlashMlaRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void atTurnStart() {
        counter = 0;
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (triggeredThisTurn) {
            return;
        }
        counter += 1;
        if (counter >= 5) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
        grayscale = false;
    }
}
