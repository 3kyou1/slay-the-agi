package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 普通遗物 C02：C++（底层性能核心）。
 * 每场战斗开始获得 +1 力量。
 */
public class CppCoreRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("CppCore");
    private static final String IMG = AIMod.commonImagePath("relics/cpp_core.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/cpp_core.png");

    public CppCoreRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.SOLID);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new ApplyPowerAction(
                AbstractDungeon.player,
                AbstractDungeon.player,
                new StrengthPower(AbstractDungeon.player, 1),
                1
        ));
    }
}
