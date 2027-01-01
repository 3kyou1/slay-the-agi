package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * 姚顺雨 · 拆墙整编（基础模型部）：
 * 陆海排挤升级为跨部门协作——不再弃掉对方手牌，但依然触发对方手牌的「被排挤时」特效，并额外获得 amount 点格挡。
 */
public class BreakWallsPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("BreakWalls");

    public BreakWallsPower(AbstractCreature owner, int blockPerSync) {
        super(POWER_ID, PowerType.BUFF, false, owner, blockPerSync);
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
