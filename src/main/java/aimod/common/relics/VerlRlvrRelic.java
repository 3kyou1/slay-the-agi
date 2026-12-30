package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.common.UpgradeRandomCardAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

/**
 * 稀有遗物 R04：verl · RLVR 顿悟仪。
 * 回合结束时若恰好剩余 0 能量，下回合额外抽 1 牌并随机临时升级 1 张手牌。
 */
public class VerlRlvrRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("VerlRlvr");
    private static final String IMG = AIMod.commonImagePath("relics/verl_rlvr.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/verl_rlvr.png");

    private boolean rewardPending = false;

    public VerlRlvrRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        rewardPending = false;
    }

    @Override
    public void onPlayerEndTurn() {
        rewardPending = (EnergyPanel.totalCount == 0);
    }

    @Override
    public void atTurnStartPostDraw() {
        if (rewardPending) {
            rewardPending = false;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
            addToBot(new UpgradeRandomCardAction());
        }
    }
}
