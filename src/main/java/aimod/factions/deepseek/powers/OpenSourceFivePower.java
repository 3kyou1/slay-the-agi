package aimod.factions.deepseek.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;

import java.util.HashSet;
import java.util.Set;

/**
 * 开源周五连发：每回合前 5 张不同卡名的牌打出时，获得格挡与 1 层 <think>。
 */
public class OpenSourceFivePower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("OpenSourceFive");
    private static final int MAX_TRIGGERS_PER_TURN = 5;
    private final Set<String> distinctCardIds = new HashSet<>();

    public OpenSourceFivePower(AbstractCreature owner, int blockPerCard) {
        super(POWER_ID, PowerType.BUFF, false, owner, blockPerCard);
    }

    @Override
    public void atStartOfTurn() {
        distinctCardIds.clear();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (distinctCardIds.size() >= MAX_TRIGGERS_PER_TURN) {
            return;
        }
        if (distinctCardIds.add(card.cardID)) {
            flash();
            addToBot(new GainBlockAction(owner, owner, this.amount));
            addToBot(new ApplyPowerAction(owner, owner, new ThinkChainPower(owner, 1), 1));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
