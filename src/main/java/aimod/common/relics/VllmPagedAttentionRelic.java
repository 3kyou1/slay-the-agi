package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

/**
 * Boss 遗物 B02：vLLM 分页核心（PagedAttention + Prefix Caching）。
 * 每回合未用完的能量切页缓存并于下回合返还；若本回合首牌与上回合末牌同类型，额外返还 1 能量。
 */
public class VllmPagedAttentionRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("VllmPagedAttention");
    private static final String IMG = AIMod.commonImagePath("relics/vllm_paged_attention.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/vllm_paged_attention.png");

    private int savedEnergy = 0;
    private AbstractCard.CardType lastTurnFinalType = null;
    private AbstractCard.CardType currentTurnLastType = null;
    private boolean firstCardPlayedThisTurn = false;

    public VllmPagedAttentionRelic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        savedEnergy = 0;
        lastTurnFinalType = null;
        currentTurnLastType = null;
        firstCardPlayedThisTurn = false;
        counter = 0;
    }

    @Override
    public void atTurnStart() {
        firstCardPlayedThisTurn = false;
        if (savedEnergy > 0) {
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(savedEnergy));
            savedEnergy = 0;
            counter = 0;
        }
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (!firstCardPlayedThisTurn) {
            firstCardPlayedThisTurn = true;
            if (lastTurnFinalType != null && targetCard.type == lastTurnFinalType) {
                flash();
                addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
                addToBot(new GainEnergyAction(1));
            }
        }
        currentTurnLastType = targetCard.type;
    }

    @Override
    public void onPlayerEndTurn() {
        savedEnergy = Math.max(0, EnergyPanel.totalCount);
        counter = savedEnergy;
        lastTurnFinalType = currentTurnLastType;
        currentTurnLastType = null;
    }

    @Override
    public void onVictory() {
        savedEnergy = 0;
        counter = -1;
    }
}
