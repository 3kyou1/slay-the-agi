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
 * DeepSeek 初始遗物：温控核心（Temperature Core）。
 * 每场战斗以 Temp 0.7 启动；首次切入低温理工男态（<=0.3）获得 1 能量，首次切入高温鲸鱼娘态（>=1.2）抽 2 张牌！
 */
public class TemperatureCoreRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("TemperatureCore");
    private static final String IMG = AIMod.factionImagePath("deepseek", "relics/temperature_core.png");
    private static final String OUTLINE = AIMod.factionImagePath("deepseek", "relics/outline/temperature_core.png");

    private boolean geekTriggered = false;
    private boolean whaleTriggered = false;

    public TemperatureCoreRelic() {
        super(ID, IMG, OUTLINE, RelicTier.STARTER, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        geekTriggered = false;
        whaleTriggered = false;
        addToBot(new ApplyPowerAction(
                AbstractDungeon.player,
                AbstractDungeon.player,
                new TemperaturePower(AbstractDungeon.player, 7),
                7
        ));
    }

    public void onEnterGeekMode() {
        if (!geekTriggered) {
            geekTriggered = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
        }
    }

    public void onEnterWhaleMode() {
        if (!whaleTriggered) {
            whaleTriggered = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new DrawCardAction(AbstractDungeon.player, 2));
        }
    }
}
