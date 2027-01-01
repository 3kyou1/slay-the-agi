package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通海军技能：Hy4.1 闪电轻骑（2026 平安夜 12B 激活极速开源模型）。
 * 0 费抽 1(2) 张牌并获得 3(5) 格挡；【被排挤时】立即获得 1 点能量！
 */
public class Hy41FlashCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("Hy41Flash");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/hy41_flash.png");

    public Hy41FlashCard() {
        super(ID, IMG, 0, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.NAVY);
        this.baseBlock = 3;
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DrawCardAction(p, this.magicNumber));
        addToBot(new GainBlockAction(p, p, this.block));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new GainEnergyAction(1));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(2);
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Hy41FlashCard();
    }
}
