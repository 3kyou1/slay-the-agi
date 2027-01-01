package aimod.factions.hunyuan.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 混元初始遗物：陆海赛马令。
 * 每回合首次触发陆海排挤时，获得 4 点格挡并抽 1 张牌。
 */
public class ArmyNavyRivalryRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("ArmyNavyRivalry");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "relics/army_navy_rivalry.png");
    private static final String OUTLINE = AIMod.factionImagePath("hunyuan", "relics/outline/army_navy_rivalry.png");

    private boolean triggeredThisTurn = false;

    public ArmyNavyRivalryRelic() {
        super(ID, IMG, OUTLINE, RelicTier.STARTER, LandingSound.CLINK);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    public void onCardOusted() {
        if (!triggeredThisTurn) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 4));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
