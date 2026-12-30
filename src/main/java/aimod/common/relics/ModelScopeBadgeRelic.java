package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/**
 * 普通遗物 C10：魔搭社区徽章（ModelScope）。
 * 拾取时从 3 张随机开源无色牌中选 1 张并升级加入牌库。
 */
public class ModelScopeBadgeRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("ModelScopeBadge");
    private static final String IMG = AIMod.commonImagePath("relics/modelscope_badge.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/modelscope_badge.png");

    private boolean cardSelected = true;

    public ModelScopeBadgeRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public void onEquip() {
        CardGroup group = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (int i = 0; i < 3; i++) {
            AbstractCard c = AbstractDungeon.returnTrulyRandomColorlessCardFromAvailable(
                    AbstractDungeon.returnTrulyRandomColorlessCard(AbstractDungeon.cardRandomRng).cardID,
                    AbstractDungeon.cardRandomRng
            ).makeCopy();
            if (c.canUpgrade()) {
                c.upgrade();
            }
            group.addToTop(c);
        }
        cardSelected = false;
        if (AbstractDungeon.isScreenUp) {
            AbstractDungeon.dynamicBanner.hide();
            AbstractDungeon.overlayMenu.cancelButton.hide();
            AbstractDungeon.previousScreen = AbstractDungeon.screen;
        }
        AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.INCOMPLETE;
        AbstractDungeon.gridSelectScreen.open(group, 1, DESCRIPTIONS[1], false, false, false, false);
    }

    @Override
    public void update() {
        super.update();
        if (!cardSelected && !AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            cardSelected = true;
            AbstractCard chosen = AbstractDungeon.gridSelectScreen.selectedCards.get(0).makeStatEquivalentCopy();
            AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(chosen, Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.COMPLETE;
        }
    }
}
