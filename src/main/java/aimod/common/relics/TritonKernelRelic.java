package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U15：Triton 算子编译器。
 * 每回合首次打出 2 费及以上卡牌时，返还 1 点能量。
 */
public class TritonKernelRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("TritonKernel");
    private static final String IMG = AIMod.commonImagePath("relics/triton_kernel.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/triton_kernel.png");

    private boolean triggeredThisTurn = false;

    public TritonKernelRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (!triggeredThisTurn && targetCard.costForTurn >= 2) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
