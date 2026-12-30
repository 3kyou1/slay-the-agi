package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C13：Cursor / Trae Tab 键。
 * 开战预见（Scry）3 张牌；每场战斗首次预见时额外抽 1 张牌。
 */
public class CursorTabRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("CursorTab");
    private static final String IMG = AIMod.commonImagePath("relics/cursor_tab.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/cursor_tab.png");

    private boolean drewOnScry = false;

    public CursorTabRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void atBattleStart() {
        drewOnScry = false;
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new ScryAction(3));
    }

    @Override
    public void onScry() {
        if (!drewOnScry) {
            drewOnScry = true;
            flash();
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }
}
