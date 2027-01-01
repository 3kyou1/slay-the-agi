package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/**
 * 普通海军攻击：自己不会 Debug 吗？（2026.01 元宝暴躁怼程序员爆笑出圈梗）。
 * 0 费造成 5(8) 点伤害，并给予目标 2 层易伤。
 */
public class AngryYuanbaoCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("AngryYuanbao");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/angry_yuanbao.png");

    public AngryYuanbaoCard() {
        super(ID, IMG, 0, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ENEMY, Division.NAVY);
        this.baseDamage = 5;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT));
        if (m != null) {
            addToBot(new ApplyPowerAction(m, p, new VulnerablePower(m, this.magicNumber, false), this.magicNumber));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new AngryYuanbaoCard();
    }
}
