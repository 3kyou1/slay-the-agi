package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.Hunyuan3dConstructPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见海军技能：TokenHub 涅槃（Hy3 底层重构觉醒）。
 * 抽 2(3) 张牌并获得 1 层【混元 3D 构筑】；【被排挤时】获得 1 点能量与 1 层【混元 3D 构筑】！
 */
public class TokenHubRebirthCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("TokenHubRebirth");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/tokenhub_rebirth.png");

    public TokenHubRebirthCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF, Division.NAVY);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DrawCardAction(p, this.magicNumber));
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dConstructPower(p, 1), 1));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new GainEnergyAction(1));
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dConstructPower(p, 1), 1));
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
        return new TokenHubRebirthCard();
    }
}
