package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U04：Dify 三连工作流。
 * 每回合按「技能 -> 攻击 -> 技能」连出三牌，返还 1 能量并抽 1 牌（每回合限 1 次）。
 */
public class DifyWorkflowRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("DifyWorkflow");
    private static final String IMG = AIMod.commonImagePath("relics/dify_workflow.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/dify_workflow.png");

    private int step = 0; // 0: need SKILL, 1: need ATTACK, 2: need SKILL
    private boolean triggeredThisTurn = false;

    public DifyWorkflowRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.FLAT);
    }

    @Override
    public void atTurnStart() {
        step = 0;
        counter = 0;
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (triggeredThisTurn) {
            return;
        }
        if (step == 0 && targetCard.type == AbstractCard.CardType.SKILL) {
            step = 1;
        } else if (step == 1 && targetCard.type == AbstractCard.CardType.ATTACK) {
            step = 2;
        } else if (step == 2 && targetCard.type == AbstractCard.CardType.SKILL) {
            triggeredThisTurn = true;
            grayscale = true;
            step = 3;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
            addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        } else {
            step = (targetCard.type == AbstractCard.CardType.SKILL) ? 1 : 0;
        }
        counter = step;
    }

    @Override
    public void onVictory() {
        counter = -1;
        grayscale = false;
    }
}
