package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.StrengthPower;

/**
 * 初始海军攻击：青云计划研究员。
 * 造成 8(11) 伤；【被排挤时】对随机敌人造成 8(11) 点伤害并获得 1 点力量！
 */
public class QingyunRecruitCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("QingyunRecruit");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/qingyun_recruit.png");

    public QingyunRecruitCard() {
        super(ID, IMG, 1, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.ENEMY, Division.NAVY);
        this.baseDamage = 8;
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HEAVY));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new DamageRandomEnemyAction(
                new DamageInfo(p, this.baseDamage, DamageInfo.DamageType.THORNS),
                AbstractGameAction.AttackEffect.LIGHTNING
        ));
        addToBot(new ApplyPowerAction(p, p, new StrengthPower(p, this.magicNumber), this.magicNumber));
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
        return new QingyunRecruitCard();
    }
}
