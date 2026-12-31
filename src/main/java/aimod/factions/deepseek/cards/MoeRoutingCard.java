package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通攻击：细粒度 MoE 路由（无辅助损失负载均衡群伤）。
 * 对所有敌人造成 7(10) 点伤害，温度 -0.2。
 */
public class MoeRoutingCard extends BaseCard {

    public static final String ID = AIMod.makeID("MoeRouting");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/moe_routing.png");

    public MoeRoutingCard() {
        super(ID, IMG, 1, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ALL_ENEMY);
        this.baseDamage = 7;
        this.isMultiDamage = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAllEnemiesAction(p, this.multiDamage, this.damageTypeForTurn,
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        TemperaturePower.adjustTemperature(p, -2);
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
        return new MoeRoutingCard();
    }
}
