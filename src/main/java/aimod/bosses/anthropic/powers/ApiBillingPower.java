package aimod.bosses.anthropic.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Claude Code 专属能力：API 计费黑洞。
 * 记录本场战斗从玩家身上偷走的金币总额；击败 Boss 时双倍爆出归还！
 */
public class ApiBillingPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("ApiBilling");

    public ApiBillingPower(AbstractCreature owner, int initialStolen) {
        super(POWER_ID, PowerType.BUFF, false, owner, initialStolen);
    }

    public int forfeitStolenGold() {
        int total = Math.max(0, this.amount);
        this.amount = 0;
        updateDescription();
        return total;
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
