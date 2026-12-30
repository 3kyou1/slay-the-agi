package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.UpgradeShineEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

import java.util.ArrayList;
import java.util.List;

/**
 * 罕见遗物 U11：Unsloth 零损微调器。
 * 营火锻造升级卡牌时，额外免费随机升级牌库里 1 张普通牌。
 */
public class UnslothFinetuneRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("UnslothFinetune");
    private static final String IMG = AIMod.commonImagePath("relics/unsloth_finetune.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/unsloth_finetune.png");

    public UnslothFinetuneRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    public void onCampfireSmithFinished() {
        if (AbstractDungeon.player == null) {
            return;
        }
        List<AbstractCard> commons = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c.canUpgrade() && (c.rarity == AbstractCard.CardRarity.COMMON || c.rarity == AbstractCard.CardRarity.BASIC)) {
                commons.add(c);
            }
        }
        if (commons.isEmpty()) {
            return;
        }
        AbstractCard chosen = commons.get(AbstractDungeon.miscRng.random(commons.size() - 1));
        chosen.upgrade();
        AbstractDungeon.player.bottledCardUpgradeCheck(chosen);
        flash();
        AbstractDungeon.topLevelEffects.add(new ShowCardBrieflyEffect(
                chosen.makeStatEquivalentCopy(),
                Settings.WIDTH * 0.35f,
                Settings.HEIGHT * 0.5f
        ));
        AbstractDungeon.topLevelEffects.add(new UpgradeShineEffect(Settings.WIDTH * 0.35f, Settings.HEIGHT * 0.5f));
    }
}
