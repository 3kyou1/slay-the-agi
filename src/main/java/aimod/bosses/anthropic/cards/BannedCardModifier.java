package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import basemod.abstracts.AbstractCardModifier;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Act 1 秒封审核机施加的「账号已封禁」红章修饰器：
 * 使被盖章的无辜卡牌本回合无法打出，回合结束自动解除。
 */
public class BannedCardModifier extends AbstractCardModifier {

    public static final String ID = AIMod.makeID("BannedCardMod");

    @Override
    public boolean canPlayCard(AbstractCard card) {
        return false;
    }

    @Override
    public String modifyDescription(String rawDescription, AbstractCard card) {
        return "#r[已封禁] 本回合无法打出。 NL " + rawDescription;
    }

    @Override
    public boolean removeAtEndOfTurn(AbstractCard card) {
        return true;
    }

    @Override
    public String identifier(AbstractCard card) {
        return ID;
    }

    @Override
    public AbstractCardModifier makeCopy() {
        return new BannedCardModifier();
    }
}
