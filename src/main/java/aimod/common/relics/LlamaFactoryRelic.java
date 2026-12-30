package aimod.common.relics;

import aimod.AIMod;
import aimod.common.cards.LoraRetainModifier;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

import java.util.ArrayList;
import java.util.List;

/**
 * 罕见遗物 U03：LLaMA-Factory 微调台。
 * 在营火升级卡牌时，自动为牌库中 1 张已升级卡牌加挂轻量 LoRA 补丁（永久保留），整局限 3 次。
 */
public class LlamaFactoryRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("LlamaFactory");
    private static final String IMG = AIMod.commonImagePath("relics/llama_factory.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/llama_factory.png");

    public LlamaFactoryRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.CLINK);
        this.counter = 3;
    }

    public void onCampfireSmithFinished() {
        if (counter <= 0 || AbstractDungeon.player == null) {
            return;
        }
        List<AbstractCard> candidates = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c.upgraded && !c.selfRetain && !CardModifierManager.hasModifier(c, LoraRetainModifier.ID)) {
                candidates.add(c);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        AbstractCard chosen = candidates.get(AbstractDungeon.miscRng.random(candidates.size() - 1));
        CardModifierManager.addModifier(chosen, new LoraRetainModifier());
        counter -= 1;
        if (counter <= 0) {
            grayscale = true;
        }
        flash();
        AbstractDungeon.topLevelEffects.add(new ShowCardBrieflyEffect(
                chosen.makeStatEquivalentCopy(),
                Settings.WIDTH * 0.5f,
                Settings.HEIGHT * 0.5f
        ));
    }
}
