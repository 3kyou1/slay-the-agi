package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import basemod.abstracts.AbstractCardModifier;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Act 2 Claude Code 施加的「屎山 Diff 补丁」修饰器（本场战斗临时生效，绝不污染永久牌库）：
 * 费用 +1，基础伤害/格挡 -3，并附带搞笑重构注释。
 */
public class SpaghettiDiffModifier extends AbstractCardModifier {

    public static final String ID = AIMod.makeID("SpaghettiDiffMod");

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (card.cost >= 0) {
            card.modifyCostForCombat(1);
        }
    }

    @Override
    public float modifyBaseDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        return damage > 0 ? Math.max(1.0f, damage - 3.0f) : damage;
    }

    @Override
    public float modifyBaseBlock(float block, AbstractCard card) {
        return block > 0 ? Math.max(1.0f, block - 3.0f) : block;
    }

    @Override
    public String modifyDescription(String rawDescription, AbstractCard card) {
        return rawDescription + " NL #r(已被优雅重构：附带20行无用注释)";
    }

    @Override
    public String identifier(AbstractCard card) {
        return ID;
    }

    @Override
    public AbstractCardModifier makeCopy() {
        return new SpaghettiDiffModifier();
    }
}
