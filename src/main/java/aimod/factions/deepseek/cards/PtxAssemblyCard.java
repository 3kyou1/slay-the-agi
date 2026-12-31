package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通攻击：PTX 汇编手写（绕过 CUDA 直接压榨硬件）。
 * 造成 8(11) 点伤害；若处于低温理工男态，先击碎目标一半格挡并额外造成 4 点伤害。
 */
public class PtxAssemblyCard extends BaseCard {

    public static final String ID = AIMod.makeID("PtxAssembly");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/ptx_assembly.png");

    public PtxAssemblyCard() {
        super(ID, IMG, 1, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = 8;
        this.baseMagicNumber = 4;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int finalDamage = this.damage;
        if (TemperaturePower.isGeekMode(p)) {
            if (m != null && m.currentBlock > 0) {
                int strip = (m.currentBlock + 1) / 2;
                addToBot(new AbstractGameAction() {
                    @Override
                    public void update() {
                        m.loseBlock(strip);
                        this.isDone = true;
                    }
                });
            }
            finalDamage += this.magicNumber;
        }
        addToBot(new DamageAction(m, new DamageInfo(p, finalDamage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HEAVY));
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
        return new PtxAssemblyCard();
    }
}
