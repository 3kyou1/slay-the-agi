package aimod.common.relics;

import aimod.AIMod;
import aimod.common.cards.Int4QuantizeModifier;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

/**
 * 商店遗物 S04：LMDeploy INT4 量化剪刀。
 * 拾取时选牌库中 1 张 2 费及以上牌，耗能永久 -1，基础数值按 80% 量化结算。
 */
public class LmdeployInt4Relic extends BaseRelic {

    public static final String ID = AIMod.makeID("LmdeployInt4");
    private static final String IMG = AIMod.commonImagePath("relics/lmdeploy_int4.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/lmdeploy_int4.png");

    private boolean cardSelected = true;

    public LmdeployInt4Relic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public void onEquip() {
        CardGroup highCost = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c.cost >= 2 && c.type != AbstractCard.CardType.CURSE && !CardModifierManager.hasModifier(c, Int4QuantizeModifier.ID)) {
                highCost.addToTop(c);
            }
        }
        if (highCost.isEmpty()) {
            return;
        }
        cardSelected = false;
        if (AbstractDungeon.isScreenUp) {
            AbstractDungeon.dynamicBanner.hide();
            AbstractDungeon.overlayMenu.cancelButton.hide();
            AbstractDungeon.previousScreen = AbstractDungeon.screen;
        }
        AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.INCOMPLETE;
        AbstractDungeon.gridSelectScreen.open(highCost, 1, DESCRIPTIONS[1], false, false, false, false);
    }

    @Override
    public void update() {
        super.update();
        if (!cardSelected && !AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            cardSelected = true;
            AbstractCard chosen = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
            CardModifierManager.addModifier(chosen, new Int4QuantizeModifier());
            AbstractDungeon.topLevelEffects.add(new ShowCardBrieflyEffect(
                    chosen.makeStatEquivalentCopy(),
                    Settings.WIDTH / 2.0f,
                    Settings.HEIGHT / 2.0f
            ));
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.COMPLETE;
        }
    }
}
