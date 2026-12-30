package aimod.common.relics;

import aimod.AIMod;
import aimod.common.cards.WhisperCounterCard;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C14：Whisper 实时转录。
 * 每场战斗敌人首次对你施加负面状态时，塞给你 1 张 0 费「即时反制（6 格挡 + 抽 1 牌，消耗）」。
 */
public class WhisperAsrRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("WhisperAsr");
    private static final String IMG = AIMod.commonImagePath("relics/whisper_asr.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/whisper_asr.png");

    private boolean triggeredThisCombat = false;

    public WhisperAsrRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        triggeredThisCombat = false;
        grayscale = false;
    }

    public void onDebuffReceivedFromEnemy() {
        if (!triggeredThisCombat) {
            triggeredThisCombat = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new MakeTempCardInHandAction(new WhisperCounterCard(), 1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
