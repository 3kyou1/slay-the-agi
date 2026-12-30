package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Boss 遗物 B04：DeepEP 专家总线。
 * 单回合打出至少 2 种类型牌时，下回合额外 +1 能量；打满 3 种类型时，随机 1 张手牌本回合变为 0 费。
 */
public class DeepEpBusRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("DeepEpBus");
    private static final String IMG = AIMod.commonImagePath("relics/deep_ep_bus.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/deep_ep_bus.png");

    private final EnumSet<AbstractCard.CardType> playedTypes = EnumSet.noneOf(AbstractCard.CardType.class);
    private boolean grantNextTurnEnergy = false;
    private boolean zeroCostTriggeredThisTurn = false;

    public DeepEpBusRelic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        playedTypes.clear();
        grantNextTurnEnergy = false;
        zeroCostTriggeredThisTurn = false;
        counter = 0;
    }

    @Override
    public void atTurnStart() {
        if (grantNextTurnEnergy) {
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
        }
        grantNextTurnEnergy = false;
        zeroCostTriggeredThisTurn = false;
        playedTypes.clear();
        counter = 0;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        playedTypes.add(targetCard.type);
        counter = playedTypes.size();
        if (playedTypes.size() >= 2) {
            grantNextTurnEnergy = true;
        }
        if (!zeroCostTriggeredThisTurn && playedTypes.size() >= 3) {
            zeroCostTriggeredThisTurn = true;
            List<AbstractCard> candidates = new ArrayList<>();
            for (AbstractCard c : AbstractDungeon.player.hand.group) {
                if (c != targetCard && c.costForTurn > 0) {
                    candidates.add(c);
                }
            }
            if (!candidates.isEmpty()) {
                AbstractCard chosen = candidates.get(AbstractDungeon.cardRandomRng.random(candidates.size() - 1));
                chosen.setCostForTurn(0);
                chosen.superFlash();
                flash();
                addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            }
        }
    }

    @Override
    public void onVictory() {
        playedTypes.clear();
        counter = -1;
    }
}
