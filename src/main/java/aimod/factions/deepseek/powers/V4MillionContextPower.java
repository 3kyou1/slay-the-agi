package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import aimod.factions.deepseek.cards.InspirationDraftCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * V4 百万上下文：回合开始时，根据当前温度态自动产出对应核心资源。
 * - 高温鲸鱼娘态（>= 1.2）：将 1 张【灵感草稿】加入手牌，并获得 amount 层【灵感】。
 * - 低温理工男态（<= 0.3）：获得 amount 层【<think>】。
 */
public class V4MillionContextPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("V4MillionContext");

    public V4MillionContextPower(AbstractCreature owner, int amount) {
        super(POWER_ID, PowerType.BUFF, false, owner, amount);
    }

    @Override
    public void atStartOfTurn() {
        if (TemperaturePower.isWhaleMode(owner)) {
            flash();
            addToBot(new MakeTempCardInHandAction(new InspirationDraftCard(), 1));
            addToBot(new ApplyPowerAction(owner, owner, new InspirationPower(owner, this.amount), this.amount));
        } else if (TemperaturePower.isGeekMode(owner)) {
            flash();
            addToBot(new ApplyPowerAction(owner, owner, new ThinkChainPower(owner, this.amount), this.amount));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1] + this.amount + DESCRIPTIONS[2];
    }
}
