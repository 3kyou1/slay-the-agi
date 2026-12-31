package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.InspirationPower;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * 普通技能：深夜 OC 扮演（鲸鱼娘护盾转化卡）。
 * 获得 8(11) 格挡，你每拥有 1 层【灵感】额外获得 1 点格挡；温度 +0.4。
 */
public class OcRoleplayCard extends BaseCard {

    public static final String ID = AIMod.makeID("OcRoleplay");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/oc_roleplay.png");

    public OcRoleplayCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.baseBlock = 8;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int bonus = 0;
        AbstractPower insp = p.getPower(InspirationPower.POWER_ID);
        if (insp != null && insp.amount > 0) {
            bonus = insp.amount;
        }
        addToBot(new GainBlockAction(p, p, this.block + bonus));
        TemperaturePower.adjustTemperature(p, 4);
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
        return new OcRoleplayCard();
    }
}
