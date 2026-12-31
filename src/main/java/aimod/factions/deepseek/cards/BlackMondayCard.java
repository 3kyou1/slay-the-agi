package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 稀有攻击：黑色星期一（2025.01.27 纳斯达克单日蒸发 5890 亿美元！）。
 * 造成 24(32) 点伤害，并额外造成等同于目标当前格挡 + 目标正力量×4 的毁灭伤害；将 1 张【服务器繁忙】洗入弃牌堆。
 */
public class BlackMondayCard extends BaseCard {

    public static final String ID = AIMod.makeID("BlackMonday");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/black_monday.png");

    public BlackMondayCard() {
        super(ID, IMG, 3, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.ENEMY);
        this.baseDamage = 24;
        this.cardsToPreview = new ServerBusyCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int bonus = 0;
        if (m != null) {
            bonus += Math.max(0, m.currentBlock);
            AbstractPower str = m.getPower(StrengthPower.POWER_ID);
            if (str != null && str.amount > 0) {
                bonus += str.amount * 4;
            }
        }
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage + bonus, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SMASH));
        addToBot(new MakeTempCardInDiscardAction(new ServerBusyCard(), 1));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(8);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BlackMondayCard();
    }
}
