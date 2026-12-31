package aimod.factions.deepseek.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * DeepSeek 专属罕见遗物：开源周徽章（Open Source Week）。
 * 每回合首次消耗（含蒸馏/清理服务器繁忙）一张牌时，获得 5 点格挡并抽 1 张牌。
 */
public class OpenSourceWeekRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("OpenSourceWeek");
    private static final String IMG = AIMod.factionImagePath("deepseek", "relics/open_source_week.png");
    private static final String OUTLINE = AIMod.factionImagePath("deepseek", "relics/outline/open_source_week.png");

    private boolean triggeredThisTurn = false;

    public OpenSourceWeekRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onExhaust(AbstractCard card) {
        if (!triggeredThisTurn) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 5));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
