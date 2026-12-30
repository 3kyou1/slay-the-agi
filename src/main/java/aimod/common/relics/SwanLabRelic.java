package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.vfx.UpgradeShineEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

import java.util.ArrayList;
import java.util.List;

/**
 * 罕见遗物 U07：SwanLab 炼丹监控。
 * 每击败 1 名精英，永久 +5 最大生命并随机升级牌库 1 张牌。
 */
public class SwanLabRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("SwanLab");
    private static final String IMG = AIMod.commonImagePath("relics/swanlab.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/swanlab.png");

    public SwanLabRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.FLAT);
    }

    @Override
    public void onVictory() {
        if (AbstractDungeon.getCurrRoom() instanceof MonsterRoomElite) {
            flash();
            AbstractDungeon.player.increaseMaxHp(5, true);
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
}
