package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 商店遗物 S01：老黄的黑皮衣。
 * 开战获得 8 格挡；在老黄商店累计每消费满 150 金币，永久获得 +1 初始力量（买得越多，省得越多！）。
 */
public class JensenLeatherJacketRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("JensenLeatherJacket");
    private static final String IMG = AIMod.commonImagePath("relics/jensen_leather_jacket.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/jensen_leather_jacket.png");

    private int spentRemainder = 0;

    public JensenLeatherJacketRelic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.FLAT);
        this.counter = 0;
    }

    public void onShopGoldSpent(int amount) {
        spentRemainder += amount;
        while (spentRemainder >= 150) {
            spentRemainder -= 150;
            counter += 1;
            flash();
        }
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 8));
        if (counter > 0) {
            addToBot(new ApplyPowerAction(
                    AbstractDungeon.player,
                    AbstractDungeon.player,
                    new StrengthPower(AbstractDungeon.player, counter),
                    counter
            ));
        }
    }
}
