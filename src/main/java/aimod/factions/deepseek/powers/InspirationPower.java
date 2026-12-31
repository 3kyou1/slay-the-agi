package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * DeepSeek 高温鲸鱼娘核心资源：二次元灵感层数（Inspiration）。
 * 可被「深夜 OC 扮演」转化为额外护盾，或被「灵感蒸馏炉」一次性蒸馏为巨额 <think> 思考倍率！
 */
public class InspirationPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("Inspiration");

    public InspirationPower(AbstractCreature owner, int amount) {
        super(POWER_ID, PowerType.BUFF, false, owner, amount);
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
