package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.DexterityPower;

/**
 * 普通遗物 C05：CUDA Toolkit。
 * 每场战斗开始获得 +1 敏捷。
 */
public class CudaToolkitRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("CudaToolkit");
    private static final String IMG = AIMod.commonImagePath("relics/cuda_toolkit.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/cuda_toolkit.png");

    public CudaToolkitRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.SOLID);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new ApplyPowerAction(
                AbstractDungeon.player,
                AbstractDungeon.player,
                new DexterityPower(AbstractDungeon.player, 1),
                1
        ));
    }
}
