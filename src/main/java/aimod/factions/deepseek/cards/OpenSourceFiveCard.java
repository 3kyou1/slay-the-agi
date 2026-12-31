package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.OpenSourceFivePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见能力：开源周五连发（Open Source Week 五日连爆）。
 * 每回合前 5 张不同卡名的牌打出时，获得 2(3) 点格挡并获得 1 层【<think>】。
 */
public class OpenSourceFiveCard extends BaseCard {

    public static final String ID = AIMod.makeID("OpenSourceFive");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/power/open_source_five.png");

    public OpenSourceFiveCard() {
        super(ID, IMG, 2, CardType.POWER, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new OpenSourceFivePower(p, this.magicNumber), this.magicNumber));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new OpenSourceFiveCard();
    }
}
