package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import aimod.factions.deepseek.powers.ThinkChainPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见技能：<think> 深度思考（极致降温蓄力核爆）。
 * 获得 3(4) 层【<think>】，温度 -0.4，将 1 张【服务器繁忙】洗入弃牌堆。
 */
public class ThinkChainCard extends BaseCard {

    public static final String ID = AIMod.makeID("ThinkChain");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/think_chain.png");

    public ThinkChainCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseMagicNumber = 3;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new ServerBusyCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new ThinkChainPower(p, this.magicNumber), this.magicNumber));
        TemperaturePower.adjustTemperature(p, -4);
        addToBot(new MakeTempCardInDiscardAction(new ServerBusyCard(), 1));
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
        return new ThinkChainCard();
    }
}
