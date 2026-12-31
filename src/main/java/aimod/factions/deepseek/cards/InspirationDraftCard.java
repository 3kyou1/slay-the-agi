package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.powers.InspirationPower;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 衍生牌：灵感草稿（0 费技能，消耗）。
 * 抽 1 张牌，获得 1(2) 层【灵感】；若处于高温鲸鱼娘态，对随机敌人造成 4(6) 点伤害。
 */
public class InspirationDraftCard extends BaseCard {

    public static final String ID = AIMod.makeID("InspirationDraft");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/inspiration_draft.png");

    public InspirationDraftCard() {
        super(ID, IMG, 0, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.SELF);
        this.baseDamage = 4;
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DrawCardAction(p, 1));
        addToBot(new ApplyPowerAction(p, p, new InspirationPower(p, this.magicNumber), this.magicNumber));
        if (TemperaturePower.isWhaleMode(p)) {
            addToBot(new DamageRandomEnemyAction(
                    new DamageInfo(p, this.baseDamage, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.LIGHTNING));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(2);
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new InspirationDraftCard();
    }
}
