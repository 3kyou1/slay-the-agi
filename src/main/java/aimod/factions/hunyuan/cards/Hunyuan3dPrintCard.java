package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.Hunyuan3dConstructPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通海军技能：混元 3D 打印。
 * 获得 4(6) 格挡并打印 1(2) 层【混元 3D 构筑】；【被排挤时】原地打印 1(2) 层【混元 3D 构筑】！
 */
public class Hunyuan3dPrintCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("Hunyuan3dPrint");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/hunyuan_3d_print.png");

    public Hunyuan3dPrintCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.NAVY);
        this.baseBlock = 4;
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dConstructPower(p, this.magicNumber), this.magicNumber));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dConstructPower(p, this.magicNumber), this.magicNumber));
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
        return new Hunyuan3dPrintCard();
    }
}
