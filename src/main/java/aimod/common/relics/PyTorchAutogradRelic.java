package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 罕见遗物 U14：PyTorch（Autograd 反向传播）。
 * 每当你失去生命值时，自动反向传播使你本场获得 +1 力量。
 */
public class PyTorchAutogradRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("PyTorchAutograd");
    private static final String IMG = AIMod.commonImagePath("relics/pytorch_autograd.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/pytorch_autograd.png");

    public PyTorchAutogradRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void wasHPLost(int damageAmount) {
        if (damageAmount > 0 && AbstractDungeon.getCurrRoom().phase == com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.COMBAT) {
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
}
