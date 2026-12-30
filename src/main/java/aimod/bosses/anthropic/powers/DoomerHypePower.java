package aimod.bosses.anthropic.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/**
 * Act 3 达里奥专属核心被动：恐慌融资（Doomer Hype · ASL-1 ~ ASL-4）。
 * 玩家每打出稀有牌，达里奥恐慌等级 +1 并立刻融到厚重资本护盾与力量；
 * 但玩家单回合连续打出 3 张 0 费开源/低费牌时，触发达里奥双标破防挂 2 层易伤！
 */
public class DoomerHypePower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("DoomerHype");

    private int zeroCostStreakThisTurn = 0;
    private boolean triggeredOpenSourceRage = false;

    public DoomerHypePower(AbstractCreature owner, int startLevel) {
        super(POWER_ID, PowerType.BUFF, false, owner, startLevel);
    }

    @Override
    public void atStartOfTurn() {
        zeroCostStreakThisTurn = 0;
        triggeredOpenSourceRage = false;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        // 1. 稀有牌刺激恐慌融资
        if (card.rarity == AbstractCard.CardRarity.RARE) {
            flash();
            if (this.amount < 4) {
                this.amount += 1;
            }
            updateDescription();
            addToBot(new GainBlockAction(owner, owner, 10 + this.amount * 3));
            addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, 1), 1));
            addToBot(new TalkAction(owner, DESCRIPTIONS[2], 0.9f, 2.0f));
        }

        // 2. 低费/0 费开源牌连打触发双标破防彩蛋
        if (card.costForTurn == 0 && !triggeredOpenSourceRage) {
            zeroCostStreakThisTurn += 1;
            if (zeroCostStreakThisTurn >= 3) {
                triggeredOpenSourceRage = true;
                flash();
                addToBot(new TalkAction(owner, DESCRIPTIONS[3], 1.2f, 2.5f));
                addToBot(new ApplyPowerAction(owner, AbstractDungeon.player, new VulnerablePower(owner, 2, false), 2));
            }
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
