package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/**
 * 递归自我改进：回合结束时，随机升级手牌中 amount 张可升级卡牌，并将温度翻转至另一极值（0.0 ⇄ 1.5）。
 */
public class RecursiveSelfImprovePower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("RecursiveSelfImprove");

    public RecursiveSelfImprovePower(AbstractCreature owner, int upgradesPerTurn) {
        super(POWER_ID, PowerType.BUFF, false, owner, upgradesPerTurn);
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer || owner != AbstractDungeon.player) {
            return;
        }
        flash();
        ArrayList<AbstractCard> upgradable = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.canUpgrade()) {
                upgradable.add(c);
            }
        }
        int count = Math.min(this.amount, upgradable.size());
        for (int i = 0; i < count; i++) {
            int idx = AbstractDungeon.cardRandomRng.random(upgradable.size() - 1);
            AbstractCard chosen = upgradable.remove(idx);
            chosen.upgrade();
            chosen.superFlash();
            chosen.applyPowers();
        }
        int cur = TemperaturePower.getCurrentTemp(owner);
        if (cur >= 8) {
            TemperaturePower.setTemperature(owner, TemperaturePower.MIN_TEMP);
        } else {
            TemperaturePower.setTemperature(owner, TemperaturePower.MAX_TEMP);
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
