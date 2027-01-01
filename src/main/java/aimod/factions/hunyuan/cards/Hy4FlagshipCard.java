package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.ArmyNavySystemPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 稀有海军攻击：Hy4 百万上下文旗舰（2026.11 全能终结技）。
 * 造成 16(22) 点伤害，本场战斗每触发过 1 次排挤或消耗 1 张牌，伤害额外 +4(5)！
 */
public class Hy4FlagshipCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("Hy4Flagship");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/hy4_flagship.png");

    public Hy4FlagshipCard() {
        super(ID, IMG, 2, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.ENEMY, Division.NAVY);
        this.baseDamage = 16;
        this.baseMagicNumber = 4;
        this.magicNumber = this.baseMagicNumber;
    }

    private int getTotalEvents() {
        int exhausted = (AbstractDungeon.player != null) ? AbstractDungeon.player.exhaustPile.size() : 0;
        return ArmyNavySystemPower.oustedCountThisCombat + exhausted;
    }

    @Override
    public void applyPowers() {
        int realBase = this.baseDamage;
        this.baseDamage += getTotalEvents() * this.magicNumber;
        super.applyPowers();
        this.baseDamage = realBase;
        this.isDamageModified = (this.damage != this.baseDamage);
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        int realBase = this.baseDamage;
        this.baseDamage += getTotalEvents() * this.magicNumber;
        super.calculateCardDamage(mo);
        this.baseDamage = realBase;
        this.isDamageModified = (this.damage != this.baseDamage);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.LIGHTNING));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(6);
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Hy4FlagshipCard();
    }
}
