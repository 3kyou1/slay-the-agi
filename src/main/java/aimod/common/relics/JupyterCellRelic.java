package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.unique.RetainCardsAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C07：Jupyter Notebook。
 * 每回合结束时，可将 1 张手牌保留在当前 Cell 留至下回合。
 */
public class JupyterCellRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("JupyterCell");
    private static final String IMG = AIMod.commonImagePath("relics/jupyter_cell.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/jupyter_cell.png");

    public JupyterCellRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void onPlayerEndTurn() {
        if (!AbstractDungeon.player.hand.isEmpty()
                && !AbstractDungeon.player.hasRelic("Runic Pyramid")
                && !AbstractDungeon.player.hasPower("Equilibrium")) {
            flash();
            addToBot(new RetainCardsAction(AbstractDungeon.player, 1));
        }
    }
}
