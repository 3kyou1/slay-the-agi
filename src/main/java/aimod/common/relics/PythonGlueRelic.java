package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.EnumSet;

/**
 * 普通遗物 C01：Python（终极胶水语言）。
 * 每回合打出 3 种不同类型牌时，抽 1 牌并获得 4 点格挡（每回合限 1 次）。
 */
public class PythonGlueRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("PythonGlue");
    private static final String IMG = AIMod.commonImagePath("relics/python_glue.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/python_glue.png");

    private final EnumSet<AbstractCard.CardType> playedTypes = EnumSet.noneOf(AbstractCard.CardType.class);
    private boolean triggeredThisTurn = false;

    public PythonGlueRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void atTurnStart() {
        playedTypes.clear();
        triggeredThisTurn = false;
        counter = 0;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (triggeredThisTurn) {
            return;
        }
        playedTypes.add(targetCard.type);
        counter = playedTypes.size();
        if (playedTypes.size() >= 3) {
            triggeredThisTurn = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainBlockAction(AbstractDungeon.player, 4));
            addToBot(new DrawCardAction(1));
        }
    }

    @Override
    public void onVictory() {
        playedTypes.clear();
        counter = -1;
    }
}
