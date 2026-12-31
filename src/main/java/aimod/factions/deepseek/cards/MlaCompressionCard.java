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
 * 普通技能：MLA 压缩（Multi-Head Latent Attention）。
 * 获得 7(10) 格挡，抽 1 张牌，温度 -0.3。
 */
public class MlaCompressionCard extends BaseCard {

    public static final String ID = AIMod.makeID("MlaCompression");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/mla_compression.png");

    public MlaCompressionCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.baseBlock = 7;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        addToBot(new DrawCardAction(p, 1));
        TemperaturePower.adjustTemperature(p, -3);
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MlaCompressionCard();
    }
}
