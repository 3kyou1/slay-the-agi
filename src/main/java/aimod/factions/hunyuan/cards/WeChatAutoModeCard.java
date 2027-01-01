package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.WeChatAutoModePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 稀有陆军能力：微信十亿入口（Automatic Mode 国民级王牌）。
 * 每回合开始时，自动将 2 张 0 费【微信小程序】加入手牌！
 */
public class WeChatAutoModeCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("WeChatAutoMode");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/power/wechat_auto_mode.png");

    public WeChatAutoModeCard() {
        super(ID, IMG, 3, CardType.POWER, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.SELF, Division.ARMY);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new MiniProgramCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new WeChatAutoModePower(p, this.magicNumber), this.magicNumber));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new WeChatAutoModeCard();
    }
}
