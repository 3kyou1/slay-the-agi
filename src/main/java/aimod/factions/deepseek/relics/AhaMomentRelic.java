package aimod.factions.deepseek.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import aimod.factions.deepseek.powers.ThinkChainPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * DeepSeek 专属稀有遗物：R1 顿悟火花（Aha Moment）。
 * 每当你打出 1 张 0 费牌时，获得 1 层 <think> 思考（每回合最多 3 次）。
 */
public class AhaMomentRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("AhaMoment");
    private static final String IMG = AIMod.factionImagePath("deepseek", "relics/aha_moment.png");
    private static final String OUTLINE = AIMod.factionImagePath("deepseek", "relics/outline/aha_moment.png");

    public AhaMomentRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void atTurnStart() {
        counter = 0;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (targetCard.costForTurn == 0 && counter < 3) {
            counter += 1;
            flash();
            addToBot(new ApplyPowerAction(
                    AbstractDungeon.player,
                    AbstractDungeon.player,
                    new ThinkChainPower(AbstractDungeon.player, 1),
                    1
            ));
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
    }
}
