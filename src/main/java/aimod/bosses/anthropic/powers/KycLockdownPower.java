package aimod.bosses.anthropic.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RemoveAllBlockAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/**
 * Claude Code 半血专属能力：KYC 强制风控拦截。
 * 倒计时 2 回合；完成 3 张 KYC 验证牌或暴力打穿其护盾即可震碎风控并挂 2 层易伤；
 * 若倒计时归零仍未通过，没收已偷走的 API 金币并转化为一次重击！
 */
public class KycLockdownPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("KycLockdown");

    private int completedSteps = 0;
    private boolean resolved = false;

    public KycLockdownPower(AbstractCreature owner, int turns) {
        super(POWER_ID, PowerType.BUFF, true, owner, turns);
    }

    public void onKycStepCompleted() {
        if (resolved) {
            return;
        }
        completedSteps += 1;
        flash();
        updateDescription();
        if (completedSteps >= 3) {
            resolved = true;
            addToBot(new TalkAction(owner, DESCRIPTIONS[3], 1.2f, 2.5f));
            addToBot(new RemoveAllBlockAction(owner, AbstractDungeon.player));
            addToBot(new ApplyPowerAction(owner, AbstractDungeon.player, new VulnerablePower(owner, 2, false), 2));
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        }
    }

    public void onShieldBrokenByForce() {
        if (resolved) {
            return;
        }
        resolved = true;
        flash();
        addToBot(new TalkAction(owner, DESCRIPTIONS[4], 1.2f, 2.5f));
        addToBot(new ApplyPowerAction(owner, AbstractDungeon.player, new VulnerablePower(owner, 2, false), 2));
        addToBot(new RemoveSpecificPowerAction(owner, owner, this));
    }

    @Override
    public void atEndOfRound() {
        if (resolved) {
            return;
        }
        this.amount -= 1;
        updateDescription();
        if (this.amount <= 0) {
            resolved = true;
            int bonusDamage = 0;
            AbstractPower billing = owner.getPower(ApiBillingPower.POWER_ID);
            if (billing instanceof ApiBillingPower) {
                int forfeited = ((ApiBillingPower) billing).forfeitStolenGold();
                bonusDamage = Math.min(24, forfeited / 3);
            }
            int totalDmg = 18 + bonusDamage;
            addToBot(new TalkAction(owner, DESCRIPTIONS[5], 1.4f, 2.8f));
            addToBot(new DamageAction(
                    AbstractDungeon.player,
                    new DamageInfo(owner, totalDmg, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.SMASH
            ));
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1] + completedSteps + DESCRIPTIONS[2];
    }
}
