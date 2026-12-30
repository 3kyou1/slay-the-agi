package aimod.bosses.anthropic.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import aimod.common.relics.AscendCloudMatrixRelic;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.unique.LoseEnergyAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Act 3 达里奥施加给玩家的「芯片出口管制」负面状态：
 * 回合开始损失 1 点能量（若持有华为昇腾 CloudMatrix 384 超节点，则直接完全免疫！）。
 */
public class ExportSanctionPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("ExportSanction");

    public ExportSanctionPower(AbstractCreature owner, int turns) {
        super(POWER_ID, PowerType.DEBUFF, true, owner, turns);
    }

    @Override
    public void atStartOfTurn() {
        if (AscendCloudMatrixRelic.hasChipSanctionImmunity()) {
            AbstractRelic ascend = AbstractDungeon.player.getRelic(AscendCloudMatrixRelic.ID);
            if (ascend != null) {
                ascend.flash();
            }
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
            return;
        }
        flash();
        addToBot(new LoseEnergyAction(1));
        this.amount -= 1;
        if (this.amount <= 0) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        } else {
            updateDescription();
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
