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
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通攻击：DeepSeek-Coder（代码补全二连击）。
 * 造成 5(7) 点伤害 2 次；若本回合打出过技能牌，温度 -0.2。
 */
public class DeepSeekCoderCard extends BaseCard {

    public static final String ID = AIMod.makeID("DeepSeekCoder");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/deepseek_coder.png");

    public DeepSeekCoderCard() {
        super(ID, IMG, 1, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = 5;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_VERTICAL));
        boolean playedSkill = false;
        for (AbstractCard c : AbstractDungeon.actionManager.cardsPlayedThisTurn) {
            if (c.type == CardType.SKILL) {
                playedSkill = true;
                break;
            }
        }
        if (playedSkill) {
            TemperaturePower.adjustTemperature(p, -2);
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
        return new DeepSeekCoderCard();
    }
}
