package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import aimod.factions.deepseek.powers.ThinkChainPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * 稀有攻击：DeepSeek-R1：顿悟核爆（低温态终结技）。
 * 造成 18(24) 点伤害；若处于低温理工男态，本次攻击的【<think>】增伤翻倍！将 2 张【服务器繁忙】洗入弃牌堆。
 */
public class R1AhaMomentCard extends BaseCard {

    public static final String ID = AIMod.makeID("R1AhaMoment");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/r1_aha_moment.png");

    public R1AhaMomentCard() {
        super(ID, IMG, 2, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.ENEMY);
        this.baseDamage = 18;
        this.cardsToPreview = new ServerBusyCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int finalDamage = this.damage;
        if (TemperaturePower.isGeekMode(p)) {
            AbstractPower think = p.getPower(ThinkChainPower.POWER_ID);
            if (think != null && think.amount > 0) {
                // ThinkChainPower 已在 calculateCardDamage 中加过一次 amount*6，此处再叠加一次实现翻倍核爆
                finalDamage += think.amount * 6;
            }
        }
        addToBot(new DamageAction(m, new DamageInfo(p, finalDamage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.LIGHTNING));
        addToBot(new MakeTempCardInDiscardAction(new ServerBusyCard(), 2));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(6);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new R1AhaMomentCard();
    }
}
