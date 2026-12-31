package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.RecursiveSelfImprovePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 稀有能力：递归自我改进（强化学习闭环迭代）。
 * 回合结束时，随机升级手牌中 1 张牌，并将温度翻转至另一极值（0.0 ⇄ 1.5）。
 */
public class RecursiveSelfImproveCard extends BaseCard {

    public static final String ID = AIMod.makeID("RecursiveSelfImprove");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/power/recursive_self_improve.png");

    public RecursiveSelfImproveCard() {
        super(ID, IMG, 2, CardType.POWER, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new RecursiveSelfImprovePower(p, this.magicNumber), this.magicNumber));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new RecursiveSelfImproveCard();
    }
}
