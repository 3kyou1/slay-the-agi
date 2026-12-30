package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Act 1 秒封审核机塞入的「安全说教」状态牌：
 * 1 费消耗；若回合结束留在手中，承受 3 点爹味说教精神伤害。
 */
public class PreachyLectureCard extends BaseCard {

    public static final String ID = AIMod.makeID("PreachyLecture");
    private static final String IMG = AIMod.bossImagePath("cards/preachy_lecture.png");

    public PreachyLectureCard() {
        super(ID, IMG, 1, CardType.STATUS, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (this.dontTriggerOnUseCard) {
            addToBot(new DamageAction(
                    AbstractDungeon.player,
                    new DamageInfo(AbstractDungeon.player, 3, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.BLUNT_LIGHT
            ));
        }
    }

    @Override
    public void triggerOnEndOfTurnForPlayingCard() {
        this.dontTriggerOnUseCard = true;
        AbstractDungeon.actionManager.cardQueue.add(new CardQueueItem(this, true));
    }

    @Override
    public void upgrade() {
    }
}
