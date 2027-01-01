package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.evacipated.cardcrawl.mod.stslib.actions.common.SelectCardsInHandAction;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通统合技能：N+1 降本增效。
 * 选择消耗手牌中 1 张牌，获得 8(11) 格挡并获得 10(15) 金币（消耗，防无限刷钱）。
 */
public class NPlusOneOptCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("NPlusOneOpt");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/n_plus_one_opt.png");

    public NPlusOneOptCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.UNIFIED);
        this.baseBlock = 8;
        this.baseMagicNumber = 10;
        this.magicNumber = this.baseMagicNumber;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String prompt = (cardStrings.EXTENDED_DESCRIPTION != null && cardStrings.EXTENDED_DESCRIPTION.length > 0)
                ? cardStrings.EXTENDED_DESCRIPTION[0]
                : "选择 1 张手牌进行 N+1 优化消耗";
        addToBot(new SelectCardsInHandAction(1, prompt, cards -> {
            for (AbstractCard c : cards) {
                addToTop(new ExhaustSpecificCardAction(c, p.hand));
                addToBot(new GainBlockAction(p, p, this.block));
                p.gainGold(this.magicNumber);
            }
        }));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(3);
            upgradeMagicNumber(5);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new NPlusOneOptCard();
    }
}
