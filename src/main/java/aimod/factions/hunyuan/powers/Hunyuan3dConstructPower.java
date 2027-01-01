package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * 混元 3D 构筑物（Hunyuan3D Construct）：
 * 每回合结束时，每层自动对随机敌人造成 3 点炮台伤害并为你提供 2 点格挡。
 */
public class Hunyuan3dConstructPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("Hunyuan3dConstruct");

    public Hunyuan3dConstructPower(AbstractCreature owner, int amount) {
        super(POWER_ID, PowerType.BUFF, false, owner, amount);
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer || this.amount <= 0) {
            return;
        }
        flash();
        int dmg = this.amount * 3;
        int blk = this.amount * 2;
        addToBot(new GainBlockAction(owner, owner, blk));
        addToBot(new DamageRandomEnemyAction(
                new DamageInfo(owner, dmg, DamageInfo.DamageType.THORNS),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT
        ));
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + (this.amount * 3) + DESCRIPTIONS[1] + (this.amount * 2) + DESCRIPTIONS[2];
    }
}
