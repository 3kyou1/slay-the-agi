package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 商店遗物 S06：Suno 副歌黑胶。
 * 每场战斗第 3、6、9... 回合进入「副歌高潮」：本回合获得 5 点临时力量，且每打出 1 张攻击牌获得 5 点格挡。
 */
public class SunoChorusVinylRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("SunoChorusVinyl");
    private static final String IMG = AIMod.commonImagePath("relics/suno_chorus_vinyl.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/suno_chorus_vinyl.png");

    private boolean chorusActive = false;

    public SunoChorusVinylRelic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        counter = 0;
        chorusActive = false;
    }

    @Override
    public void atTurnStart() {
        counter += 1;
        chorusActive = (counter % 3 == 0);
        if (chorusActive) {
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new StrengthPower(AbstractDungeon.player, 5), 5));
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new LoseStrengthPower(AbstractDungeon.player, 5), 5));
        }
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (chorusActive && targetCard.type == AbstractCard.CardType.ATTACK) {
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 5));
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
        chorusActive = false;
    }
}
