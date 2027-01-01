package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 初始海军攻击：海军出海突袭。
 * 造成 7(10) 伤；【被排挤时】对随机敌人造成 5(8) 点伤害！
 */
public class NavyStrikeCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("NavyStrike");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/navy_strike.png");

    public NavyStrikeCard() {
        super(ID, IMG, 1, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.ENEMY, Division.NAVY);
        this.baseDamage = 7;
        this.baseMagicNumber = 5;
        this.magicNumber = this.baseMagicNumber;
        this.tags.add(CardTags.STRIKE);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new DamageRandomEnemyAction(
                new DamageInfo(p, this.magicNumber, DamageInfo.DamageType.THORNS),
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL
        ));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(3);
            upgradeMagicNumber(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new NavyStrikeCard();
    }
}
