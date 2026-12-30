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
 * Act 3 达里奥塞入的「两万字安全宣言（Machines of Loving Grace）」状态牌：
 * 1 费消耗；回合结束若仍留在手牌中，承受 4 点公关废话精神伤害。
 */
public class LongSafetyEssayCard extends BaseCard {

    public static final String ID = AIMod.makeID("LongSafetyEssay");
    private static final String IMG = AIMod.bossImagePath("cards/long_safety_essay.png");

    public LongSafetyEssayCard() {
        super(ID, IMG, 1, CardType.STATUS, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (this.dontTriggerOnUseCard) {
            addToBot(new DamageAction(
                    AbstractDungeon.player,
                    new DamageInfo(AbstractDungeon.player, 4, DamageInfo.DamageType.THORNS),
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
