package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通陆军技能：微信护城河。
 * 获得 8(11) 格挡；【被排挤时】立即抽 2 张牌！
 */
public class WeChatMoatCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("WeChatMoat");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/wechat_moat.png");

    public WeChatMoatCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.ARMY);
        this.baseBlock = 8;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new DrawCardAction(p, this.magicNumber));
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
        return new WeChatMoatCard();
    }
}
