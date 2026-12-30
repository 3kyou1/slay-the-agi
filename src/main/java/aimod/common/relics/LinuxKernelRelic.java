package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C04：Linux Kernel。
 * 每场战斗结束回复 6 点生命。
 */
public class LinuxKernelRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("LinuxKernel");
    private static final String IMG = AIMod.commonImagePath("relics/linux_kernel.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/linux_kernel.png");

    public LinuxKernelRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.SOLID);
    }

    @Override
    public void onVictory() {
        flash();
        if (AbstractDungeon.player.currentHealth > 0) {
            AbstractDungeon.player.heal(6);
        }
    }
}
