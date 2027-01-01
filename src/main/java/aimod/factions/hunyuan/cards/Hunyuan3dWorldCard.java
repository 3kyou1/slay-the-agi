package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.Hunyuan3dConstructPower;
import aimod.factions.hunyuan.powers.Hunyuan3dWorldPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见海军能力：混元 3D 世界（HunyuanWorld-1.0）。
 * 立即获得 1(2) 层【混元 3D 构筑】，此后每回合开始自动再打印 1 层【混元 3D 构筑】！
 */
public class Hunyuan3dWorldCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("Hunyuan3dWorld");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/power/hunyuan_3d_world.png");

    public Hunyuan3dWorldCard() {
        super(ID, IMG, 2, CardType.POWER, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF, Division.NAVY);
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dConstructPower(p, this.magicNumber), this.magicNumber));
        addToBot(new ApplyPowerAction(p, p, new Hunyuan3dWorldPower(p, 1), 1));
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
        return new Hunyuan3dWorldCard();
    }
}
