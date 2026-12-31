package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import aimod.factions.deepseek.powers.ThinkChainPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 初始攻击牌：调低温度（理工男上线）。
 * 造成 7(10) 点伤害，温度 -0.5；若处于低温理工男态，获得 2 层【<think>】。
 */
public class TempDownGeekCard extends BaseCard {

    public static final String ID = AIMod.makeID("TempDownGeek");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/temp_down_geek.png");

    public TempDownGeekCard() {
        super(ID, IMG, 1, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.ENEMY);
        this.baseDamage = 7;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        TemperaturePower.adjustTemperature(p, -5);
        if (TemperaturePower.isGeekMode(p)) {
            addToBot(new ApplyPowerAction(p, p, new ThinkChainPower(p, this.magicNumber), this.magicNumber));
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
        return new TempDownGeekCard();
    }
}
