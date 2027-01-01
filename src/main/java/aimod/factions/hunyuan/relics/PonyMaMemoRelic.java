package aimod.factions.hunyuan.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 混元专属 Boss 遗物（替换陆海赛马令）：28周年司庆内部信。
 * 每回合前 2 次触发陆海排挤时，获得 4 点格挡并抽 1 张牌；第 1 次触发时额外获得 1 点能量。
 */
public class PonyMaMemoRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("PonyMaMemo");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "relics/pony_ma_memo.png");
    private static final String OUTLINE = AIMod.factionImagePath("hunyuan", "relics/outline/pony_ma_memo.png");

    public PonyMaMemoRelic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.FLAT);
    }

    @Override
    public boolean canSpawn() {
        return AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(ArmyNavyRivalryRelic.ID);
    }

    @Override
    public void obtain() {
        if (AbstractDungeon.player.hasRelic(ArmyNavyRivalryRelic.ID)) {
            for (int i = 0; i < AbstractDungeon.player.relics.size(); i++) {
                if (AbstractDungeon.player.relics.get(i).relicId.equals(ArmyNavyRivalryRelic.ID)) {
                    instantObtain(AbstractDungeon.player, i, true);
                    break;
                }
            }
        } else {
            super.obtain();
        }
    }

    @Override
    public void atTurnStart() {
        counter = 0;
        grayscale = false;
    }

    public void onCardOusted() {
        if (counter < 2) {
            counter += 1;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 4));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
            if (counter == 1) {
                addToBot(new GainEnergyAction(1));
            }
            if (counter >= 2) {
                grayscale = true;
            }
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
        grayscale = false;
    }
}
