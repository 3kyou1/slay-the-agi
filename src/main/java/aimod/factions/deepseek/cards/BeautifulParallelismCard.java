package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/**
 * 罕见攻击：双流美学并行（DualPipe 双向流水线三连击）。
 * 造成 6(8) 点伤害 3 次，温度 +0.5；若处于高温鲸鱼娘态，给予目标 2 层易伤。
 */
public class BeautifulParallelismCard extends BaseCard {

    public static final String ID = AIMod.makeID("BeautifulParallelism");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/beautiful_parallelism.png");

    public BeautifulParallelismCard() {
        super(ID, IMG, 2, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = 6;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        for (int i = 0; i < 3; i++) {
            addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
        }
        TemperaturePower.adjustTemperature(p, 5);
        if (TemperaturePower.isWhaleMode(p) && m != null) {
            addToBot(new ApplyPowerAction(m, p, new VulnerablePower(m, this.magicNumber, false), this.magicNumber));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BeautifulParallelismCard();
    }
}
