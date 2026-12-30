package aimod.common.powers;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RemoveAllBlockAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * Qwen-VL 弱点红框能力：
 * 下一次受到的攻击伤害 +50% 且无视格挡，触发后自动移除。
 */
public class VlmBoundingBoxPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("VlmBoundingBox");

    public VlmBoundingBoxPower(AbstractCreature owner) {
        super(POWER_ID, PowerType.DEBUFF, false, owner, -1);
    }

    @Override
    public float atDamageReceive(float damage, DamageInfo.DamageType type) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage * 1.5f;
        }
        return damage;
    }

    @Override
    public int onAttacked(DamageInfo info, int damageAmount) {
        if (info.type == DamageInfo.DamageType.NORMAL && info.owner == AbstractDungeon.player) {
            addToTop(new RemoveSpecificPowerAction(owner, owner, this));
            if (owner.currentBlock > 0) {
                addToTop(new RemoveAllBlockAction(owner, AbstractDungeon.player));
            }
        }
        return damageAmount;
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }
}
