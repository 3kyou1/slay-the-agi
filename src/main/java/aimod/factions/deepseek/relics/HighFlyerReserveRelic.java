package aimod.factions.deepseek.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * DeepSeek 专属 Boss 遗物（替换温控核心）：幻方万卡储备。
 * 每回合首次切入低温理工男态获得 1 能量，每回合首次切入高温鲸鱼娘态抽 1 张牌！
 */
public class HighFlyerReserveRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("HighFlyerReserve");
    private static final String IMG = AIMod.factionImagePath("deepseek", "relics/highflyer_reserve.png");
    private static final String OUTLINE = AIMod.factionImagePath("deepseek", "relics/outline/highflyer_reserve.png");

    private boolean geekThisTurn = false;
    private boolean whaleThisTurn = false;

    public HighFlyerReserveRelic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public boolean canSpawn() {
        return AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(TemperatureCoreRelic.ID);
    }

    @Override
    public void obtain() {
        if (AbstractDungeon.player.hasRelic(TemperatureCoreRelic.ID)) {
            for (int i = 0; i < AbstractDungeon.player.relics.size(); i++) {
                if (AbstractDungeon.player.relics.get(i).relicId.equals(TemperatureCoreRelic.ID)) {
                    instantObtain(AbstractDungeon.player, i, true);
                    break;
                }
            }
        } else {
            super.obtain();
        }
    }

    @Override
    public void atBattleStart() {
        addToBot(new ApplyPowerAction(
                AbstractDungeon.player,
                AbstractDungeon.player,
                new TemperaturePower(AbstractDungeon.player, 7),
                7
        ));
    }

    @Override
    public void atTurnStart() {
        geekThisTurn = false;
        whaleThisTurn = false;
    }

    public void onModeSwitched(boolean enteredGeek, boolean enteredWhale) {
        if (enteredGeek && !geekThisTurn) {
            geekThisTurn = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
        }
        if (enteredWhale && !whaleThisTurn) {
            whaleThisTurn = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }
}
