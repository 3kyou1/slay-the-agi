package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 初始陆军技能：王者荣耀现金牛。
 * 获得 6(9) 格挡；【被排挤时】立即获得 7(10) 格挡并赚取 6 金币！
 */
public class CashCowCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("CashCow");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/cash_cow.png");

    public CashCowCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.SELF, Division.ARMY);
        this.baseBlock = 6;
        this.baseMagicNumber = 7;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new GainBlockAction(p, p, this.magicNumber));
        p.gainGold(6);
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(3);
            upgradeMagicNumber(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new CashCowCard();
    }
}
