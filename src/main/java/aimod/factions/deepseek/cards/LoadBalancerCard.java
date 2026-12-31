package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

/**
 * 普通技能：负载均衡集群（清理【服务器繁忙】并反哺防御与过牌）。
 * 消耗手牌中所有【服务器繁忙】，每消耗 1 张获得 8(11) 格挡并抽 1 张牌；若手中没有，则改为获得 6(8) 格挡并抽 1 张牌。
 */
public class LoadBalancerCard extends BaseCard {

    public static final String ID = AIMod.makeID("LoadBalancer");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/load_balancer.png");

    public LoadBalancerCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.baseBlock = 8;
        this.baseMagicNumber = 6;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new ServerBusyCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractCard> busyCards = new ArrayList<>();
        for (AbstractCard c : p.hand.group) {
            if (ServerBusyCard.ID.equals(c.cardID)) {
                busyCards.add(c);
            }
        }
        if (busyCards.isEmpty()) {
            addToBot(new GainBlockAction(p, p, this.magicNumber));
            addToBot(new DrawCardAction(p, 1));
        } else {
            for (AbstractCard c : busyCards) {
                addToBot(new ExhaustSpecificCardAction(c, p.hand));
                addToBot(new GainBlockAction(p, p, this.block));
                addToBot(new DrawCardAction(p, 1));
            }
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(3);
            upgradeMagicNumber(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new LoadBalancerCard();
    }
}
