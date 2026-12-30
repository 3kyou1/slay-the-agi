package aimod.common.cards;

import aimod.AIMod;
import basemod.abstracts.AbstractCardModifier;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * LLaMA-Factory 轻量化 LoRA 外挂修饰器：
 * 为目标卡牌赋予永久「保留（Retain）」效果。
 */
public class LoraRetainModifier extends AbstractCardModifier {

    public static final String ID = AIMod.makeID("LoraRetainMod");

    @Override
    public void onInitialApplication(AbstractCard card) {
        card.selfRetain = true;
    }

    @Override
    public String modifyDescription(String rawDescription, AbstractCard card) {
        return "保留 。 NL " + rawDescription;
    }

    @Override
    public String identifier(AbstractCard card) {
        return ID;
    }

    @Override
    public AbstractCardModifier makeCopy() {
        return new LoraRetainModifier();
    }
}
