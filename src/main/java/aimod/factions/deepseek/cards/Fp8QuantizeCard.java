package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通技能：FP8 原生混合精度（零费轻量化护盾）。
 * 获得 4(6) 格挡；若处于低温理工男态，抽 1 张牌。
 */
public class Fp8QuantizeCard extends BaseCard {

    public static final String ID = AIMod.makeID("Fp8Quantize");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/fp8_quantize.png");

    public Fp8QuantizeCard() {
        super(ID, IMG, 0, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.baseBlock = 4;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        if (TemperaturePower.isGeekMode(p)) {
            addToBot(new DrawCardAction(p, 1));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Fp8QuantizeCard();
    }
}
