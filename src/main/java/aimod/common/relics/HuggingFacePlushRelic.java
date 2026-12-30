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
 * 商店遗物 S03：HuggingFace 抱抱脸玩偶。
 * 每当你从主牌库移除 1 张牌时，回复 6 点生命并随机升级牌库 1 张牌。
 */
public class HuggingFacePlushRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("HuggingFacePlush");
    private static final String IMG = AIMod.commonImagePath("relics/huggingface_plush.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/huggingface_plush.png");

    public HuggingFacePlushRelic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.FLAT);
    }

    public void onMasterDeckCardRemoved() {
        if (AbstractDungeon.player == null) {
            return;
        }
        flash();
        AbstractDungeon.player.heal(6, true);
        List<AbstractCard> upgradable = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c.canUpgrade()) {
                upgradable.add(c);
            }
        }
        if (!upgradable.isEmpty()) {
            AbstractCard chosen = upgradable.get(AbstractDungeon.miscRng.random(upgradable.size() - 1));
            chosen.upgrade();
            AbstractDungeon.player.bottledCardUpgradeCheck(chosen);
            AbstractDungeon.topLevelEffects.add(new ShowCardBrieflyEffect(chosen.makeStatEquivalentCopy()));
            AbstractDungeon.topLevelEffects.add(new UpgradeShineEffect(Settings.WIDTH * 0.5f, Settings.HEIGHT * 0.5f));
        }
    }
}
