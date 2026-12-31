package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import aimod.factions.deepseek.relics.HighFlyerReserveRelic;
import aimod.factions.deepseek.relics.TemperatureCoreRelic;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * DeepSeek 核心机制能力：Temperature（温度值 0 ~ 15，对应真实 API 的 0.0 ~ 1.5）。
 * - 低温态（0 ~ 3，即 Temp 0.0 ~ 0.3）：极致理工男态（零随机、精密蒸馏、<think> 核爆）
 * - 高温态（12 ~ 15，即 Temp 1.2 ~ 1.5）：二次元鲸鱼娘态（脑洞同人、灵感衍生、铺场）
 */
public class TemperaturePower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("Temperature");
    public static final int MIN_TEMP = 0;
    public static final int MAX_TEMP = 15;
    public static final int GEEK_THRESHOLD = 3;
    public static final int WHALE_THRESHOLD = 12;

    public TemperaturePower(AbstractCreature owner, int initialTemp) {
        super(POWER_ID, PowerType.BUFF, false, owner, clamp(initialTemp));
        this.canGoNegative = false;
    }

    private static int clamp(int value) {
        return Math.max(MIN_TEMP, Math.min(MAX_TEMP, value));
    }

    public static int getCurrentTemp(AbstractCreature creature) {
        if (creature == null) {
            return 7;
        }
        AbstractPower p = creature.getPower(POWER_ID);
        return p != null ? p.amount : 7;
    }

    public static boolean isGeekMode(AbstractCreature creature) {
        return getCurrentTemp(creature) <= GEEK_THRESHOLD;
    }

    public static boolean isWhaleMode(AbstractCreature creature) {
        return getCurrentTemp(creature) >= WHALE_THRESHOLD;
    }

    public static void adjustTemperature(AbstractCreature owner, int delta) {
        if (owner == null) {
            return;
        }
        AbstractPower existing = owner.getPower(POWER_ID);
        if (existing instanceof TemperaturePower) {
            ((TemperaturePower) existing).shift(delta);
        } else {
            TemperaturePower created = new TemperaturePower(owner, clamp(7 + delta));
            owner.powers.add(created);
            created.onModeCheck(7, created.amount);
        }
    }

    public static void setTemperature(AbstractCreature owner, int targetTemp) {
        int current = getCurrentTemp(owner);
        adjustTemperature(owner, clamp(targetTemp) - current);
    }

    public void shift(int delta) {
        int prev = this.amount;
        this.amount = clamp(this.amount + delta);
        updateDescription();
        if (this.amount != prev) {
            flash();
            onModeCheck(prev, this.amount);
        }
    }

    private void onModeCheck(int prev, int now) {
        if (owner != AbstractDungeon.player) {
            return;
        }
        boolean enteredGeek = prev > GEEK_THRESHOLD && now <= GEEK_THRESHOLD;
        boolean enteredWhale = prev < WHALE_THRESHOLD && now >= WHALE_THRESHOLD;
        if (!enteredGeek && !enteredWhale) {
            return;
        }
        AbstractRelic core = AbstractDungeon.player.getRelic(TemperatureCoreRelic.ID);
        if (core instanceof TemperatureCoreRelic) {
            if (enteredGeek) {
                ((TemperatureCoreRelic) core).onEnterGeekMode();
            }
            if (enteredWhale) {
                ((TemperatureCoreRelic) core).onEnterWhaleMode();
            }
        }
        AbstractRelic reserve = AbstractDungeon.player.getRelic(HighFlyerReserveRelic.ID);
        if (reserve instanceof HighFlyerReserveRelic) {
            ((HighFlyerReserveRelic) reserve).onModeSwitched(enteredGeek, enteredWhale);
        }
    }

    @Override
    public void stackPower(int stackAmount) {
        shift(stackAmount);
    }

    @Override
    public void updateDescription() {
        String tempStr = String.format("%.1f", this.amount / 10.0f);
        if (this.amount <= GEEK_THRESHOLD) {
            this.description = DESCRIPTIONS[0] + tempStr + DESCRIPTIONS[1];
        } else if (this.amount >= WHALE_THRESHOLD) {
            this.description = DESCRIPTIONS[0] + tempStr + DESCRIPTIONS[2];
        } else {
            this.description = DESCRIPTIONS[0] + tempStr + DESCRIPTIONS[3];
        }
    }
}
