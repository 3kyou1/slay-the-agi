package aimod.common.cards;

import aimod.AIMod;
import basemod.abstracts.AbstractCardModifier;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * LMDeploy INT4 量化修饰器：
 * 永久降低目标高费牌 1 点费用，同时使其基础伤害与格挡按 80% 量化结算。
 */
public class Int4QuantizeModifier extends AbstractCardModifier {

    public static final String ID = AIMod.makeID("Int4QuantizeMod");

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (card.cost > 0) {
            card.cost = Math.max(0, card.cost - 1);
            card.costForTurn = card.cost;
            card.isCostModified = true;
        }
    }

    @Override
    public float modifyBaseDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        return damage > 0 ? Math.max(1.0f, damage * 0.8f) : damage;
    }

    @Override
    public float modifyBaseBlock(float block, AbstractCard card) {
        return block > 0 ? Math.max(1.0f, block * 0.8f) : block;
    }

    @Override
    public String identifier(AbstractCard card) {
        return ID;
    }

    @Override
    public AbstractCardModifier makeCopy() {
        return new Int4QuantizeModifier();
    }
}
