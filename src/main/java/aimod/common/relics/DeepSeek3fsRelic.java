package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R05：DeepSeek 3FS 极速存储。
 * 每场战斗前 3 回合，每回合开始额外多抽 1 张牌。
 */
public class DeepSeek3fsRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("DeepSeek3fs");
    private static final String IMG = AIMod.commonImagePath("relics/deepseek_3fs.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/deepseek_3fs.png");

    public DeepSeek3fsRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.SOLID);
    }

    @Override
    public void atBattleStart() {
        counter = 0;
        grayscale = false;
    }

    @Override
    public void atTurnStart() {
        if (counter < 3) {
            counter += 1;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
            if (counter >= 3) {
                grayscale = true;
            }
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
        grayscale = false;
    }
}
