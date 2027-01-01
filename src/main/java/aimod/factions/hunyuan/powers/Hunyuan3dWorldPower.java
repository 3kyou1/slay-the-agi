package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * 混元 3D 世界（HunyuanWorld-1.0）：每回合开始自动打印 amount 层【混元 3D 构筑】。
 */
public class Hunyuan3dWorldPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("Hunyuan3dWorld");

    public Hunyuan3dWorldPower(AbstractCreature owner, int stacksPerTurn) {
        super(POWER_ID, PowerType.BUFF, false, owner, stacksPerTurn);
    }

    @Override
    public void atStartOfTurn() {
        flash();
        addToBot(new ApplyPowerAction(owner, owner, new Hunyuan3dConstructPower(owner, this.amount), this.amount));
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
