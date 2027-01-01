package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * 脉脉查论文：本回合所有「被排挤时」特效额外触发 amount 次，回合结束时清空。
 */
public class MaimaiAuditPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("MaimaiAudit");

    public MaimaiAuditPower(AbstractCreature owner, int extraTriggers) {
        super(POWER_ID, PowerType.BUFF, true, owner, extraTriggers);
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
