package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.V4MillionContextPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见能力：V4 百万上下文（2026 旗舰长上下文双态引擎）。
 * 回合开始时：高温鲸鱼娘态将 1 张【灵感草稿】加入手牌并获得 2(3) 层【灵感】；低温理工男态获得 2(3) 层【<think>】。
 */
public class V4MillionContextCard extends BaseCard {

    public static final String ID = AIMod.makeID("V4MillionContext");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/power/v4_million_context.png");

    public V4MillionContextCard() {
        super(ID, IMG, 1, CardType.POWER, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new InspirationDraftCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new V4MillionContextPower(p, this.magicNumber), this.magicNumber));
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
        return new V4MillionContextCard();
    }
}
