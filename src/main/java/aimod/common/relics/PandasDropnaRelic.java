package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;
import com.megacrit.cardcrawl.ui.campfire.TokeOption;

import java.util.ArrayList;

/**
 * 罕见遗物 U12：Pandas（df.dropna()）。
 * 营火新增「数据清洗」选项：可永久移除牌库中 1 张牌。
 */
public class PandasDropnaRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("PandasDropna");
    private static final String IMG = AIMod.commonImagePath("relics/pandas_dropna.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/pandas_dropna.png");

    public PandasDropnaRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.FLAT);
    }

    @Override
    public void addCampfireOption(ArrayList<AbstractCampfireOption> options) {
        options.add(new TokeOption(!AbstractDungeon.player.masterDeck.getPurgeableCards().isEmpty()));
    }
}
