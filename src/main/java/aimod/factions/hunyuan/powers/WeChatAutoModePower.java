package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import aimod.factions.hunyuan.cards.MiniProgramCard;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * 微信十亿入口（Automatic Mode）：
 * 每回合开始时，自动将 amount 张 0 费【微信小程序】加入手牌。
 */
public class WeChatAutoModePower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("WeChatAutoMode");

    public WeChatAutoModePower(AbstractCreature owner, int cardsPerTurn) {
        super(POWER_ID, PowerType.BUFF, false, owner, cardsPerTurn);
    }

    @Override
    public void atStartOfTurn() {
        flash();
        addToBot(new MakeTempCardInHandAction(new MiniProgramCard(), this.amount));
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
