package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DiscardSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;
import java.util.List;

/**
 * 稀有遗物 R03：KTransformers 异构卸载。
 * 每回合 1 次，当能量耗尽且手牌中仍有 >=2 费卡牌（且其余手牌 >=2）时，
 * 自动随机弃置 2 张其余手牌，将费用最高的牌本回合耗能卸载降至 0 费！
 */
public class KTransformersRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("KTransformers");
    private static final String IMG = AIMod.commonImagePath("relics/ktransformers.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/ktransformers.png");

    private boolean triggeredThisTurn = false;

    public KTransformersRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.CLINK);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (triggeredThisTurn || EnergyPanel.totalCount > 0) {
            return;
        }
        AbstractCard highest = null;
        List<AbstractCard> others = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c == targetCard) {
                continue;
            }
            if (c.costForTurn >= 2 && (highest == null || c.costForTurn > highest.costForTurn)) {
                highest = c;
            }
        }
        if (highest == null) {
            return;
        }
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c != targetCard && c != highest) {
                others.add(c);
            }
        }
        if (others.size() < 2) {
            return;
        }
        triggeredThisTurn = true;
        grayscale = true;
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        for (int i = 0; i < 2; i++) {
            AbstractCard toDiscard = others.remove(AbstractDungeon.cardRandomRng.random(others.size() - 1));
            addToBot(new DiscardSpecificCardAction(toDiscard));
        }
        highest.setCostForTurn(0);
        highest.superFlash();
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
