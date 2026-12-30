package aimod.common.relics;

import aimod.AIMod;
import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R11：DeepSpeed ZeRO。
 * 手牌上限 +2，每场战斗开始时你牌库中的所有能力牌本场耗能 -1。
 */
public class DeepSpeedZeroRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("DeepSpeedZero");
    private static final String IMG = AIMod.commonImagePath("relics/deepspeed_zero.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/deepspeed_zero.png");

    public DeepSpeedZeroRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void onEquip() {
        BaseMod.MAX_HAND_SIZE += 2;
    }

    @Override
    public void onUnequip() {
        BaseMod.MAX_HAND_SIZE = Math.max(10, BaseMod.MAX_HAND_SIZE - 2);
    }

    @Override
    public void atBattleStartPreDraw() {
        boolean reducedAny = false;
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c.type == AbstractCard.CardType.POWER && c.cost > 0) {
                c.modifyCostForCombat(-1);
                reducedAny = true;
            }
        }
        if (reducedAny) {
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        }
    }
}
