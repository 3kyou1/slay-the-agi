package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.InspirationPower;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通技能：鲸鱼娘写同人（二次元高温度文风启动卡）。
 * 温度 +0.6，获得 2(3) 层【灵感】，将 1 张【灵感草稿】加入手牌。
 */
public class WhaleFanficCard extends BaseCard {

    public static final String ID = AIMod.makeID("WhaleFanfic");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/whale_fanfic.png");

    public WhaleFanficCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new InspirationDraftCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        TemperaturePower.adjustTemperature(p, 6);
        addToBot(new ApplyPowerAction(p, p, new InspirationPower(p, this.magicNumber), this.magicNumber));
        addToBot(new MakeTempCardInHandAction(new InspirationDraftCard(), 1));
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
        return new WhaleFanficCard();
    }
}
