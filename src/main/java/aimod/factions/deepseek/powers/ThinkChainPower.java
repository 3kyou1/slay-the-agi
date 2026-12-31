package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * DeepSeek 核心增伤能力：<think> 深度思考层数。
 * 每层使你的下一次攻击牌伤害额外 +4（若处于 Temp <= 0.3 低温理工男态，则每层 +6！），打出攻击牌后消耗释放。
 */
public class ThinkChainPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("ThinkChain");

    public ThinkChainPower(AbstractCreature owner, int amount) {
        super(POWER_ID, PowerType.BUFF, false, owner, amount);
    }

    private int bonusPerStack() {
        return TemperaturePower.isGeekMode(owner) ? 6 : 4;
    }

    @Override
    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage + (this.amount * bonusPerStack());
        }
        return damage;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK) {
            flash();
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + (this.amount * bonusPerStack()) + DESCRIPTIONS[1];
    }
}
