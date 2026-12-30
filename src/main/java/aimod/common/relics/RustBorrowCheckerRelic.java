package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U02：Rust（Borrow Checker）。
 * 绝对内存安全！每场战斗免疫第一次生命值损失。
 */
public class RustBorrowCheckerRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("RustBorrowChecker");
    private static final String IMG = AIMod.commonImagePath("relics/rust_borrow_checker.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/rust_borrow_checker.png");

    private boolean triggeredThisCombat = false;

    public RustBorrowCheckerRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        triggeredThisCombat = false;
        grayscale = false;
    }

    @Override
    public int onLoseHpLast(int damageAmount) {
        if (!triggeredThisCombat && damageAmount > 0) {
            triggeredThisCombat = true;
            grayscale = true;
            flash();
            addToTop(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            return 0;
        }
        return damageAmount;
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
